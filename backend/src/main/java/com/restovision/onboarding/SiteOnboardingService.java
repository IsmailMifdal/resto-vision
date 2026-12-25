package com.restovision.onboarding;

import com.restovision.api.Dtos.LoginRequest;
import com.restovision.domain.AlertRule;
import com.restovision.domain.AlertType;
import com.restovision.domain.AppUser;
import com.restovision.domain.Restaurant;
import com.restovision.domain.Role;
import com.restovision.pilot.ServiceModeService;
import com.restovision.repo.AlertRuleRepository;
import com.restovision.repo.AppUserRepository;
import com.restovision.repo.RestaurantRepository;
import jakarta.validation.Validator;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Mise en service d'un vrai restaurant : le site, ses comptes, ses seuils de départ et sa mesure. Réservé à
 * l'éditeur, par la commande {@link SiteCommand} : rien de tout cela n'est accessible depuis l'API.
 * Un refus lève IllegalArgumentException avec un message lisible, et rien n'est créé.
 */
@Service
public class SiteOnboardingService {
    /** Seuils de départ d'un pilote (docs/INSTALLATION.md) ; le gérant les change ensuite dans Réglages. */
    static final int UNSERVED_SECONDS = 300;
    static final int TO_CLEAR_SECONDS = 180;
    static final int QUEUE_PERSONS = 5;

    /** Le code part dans les sujets MQTT et les adresses des écrans : ni « / », ni « + », ni « # ». */
    private static final Pattern CODE = Pattern.compile("[a-z0-9]+(-[a-z0-9]+)*");
    private static final int MAX_CODE = 40;
    private static final int MAX_NAME = 120;
    /** Sans 0/o, 1/l/i : le mot de passe provisoire se dicte au téléphone. */
    private static final String LETTERS = "abcdefghjkmnpqrstuvwxyz23456789";

    private final RestaurantRepository restaurants;
    private final AppUserRepository users;
    private final AlertRuleRepository rules;
    private final PasswordEncoder passwordEncoder;
    private final Validator validator;
    private final SecureRandom random = new SecureRandom();

    public SiteOnboardingService(RestaurantRepository restaurants, AppUserRepository users, AlertRuleRepository rules,
                                 PasswordEncoder passwordEncoder, Validator validator) {
        this.restaurants = restaurants;
        this.users = users;
        this.rules = rules;
        this.passwordEncoder = passwordEncoder;
        this.validator = validator;
    }

    /**
     * Le site à créer. Facultatifs (nuls) : `teamEmail`, le compte partagé de la salle ; `groupCode` avec
     * `groupManagerEmail`, pour un client qui a plusieurs restaurants ; `serviceHours` et `measureDays`.
     */
    public record NewSite(String code, String name, String managerEmail, String teamEmail, String groupCode,
                          String groupManagerEmail, String serviceHours, Integer measureDays) {}

    /** Un compte créé. Le mot de passe provisoire n'existe en clair qu'ici : la base ne garde que son empreinte. */
    public record Account(String email, Role role, String temporaryPassword) {
        @Override
        public String toString() {   // jamais dans un journal par accident
            return "Account[" + email + ", " + role + "]";
        }
    }

    /** `created` faux : le site existait, rien n'a changé. `groupSites` : noms des sites du groupe, celui-ci compris. */
    public record Result(boolean created, String code, String name, int measureDays, List<Account> accounts,
                         String groupCode, List<String> groupSites) {}

    @Transactional
    public Result create(NewSite site) {
        String code = code(site.code(), "code du site");
        Restaurant existing = restaurants.findByCode(code).orElse(null);
        if (existing != null) {
            return result(false, existing, List.of());
        }
        Restaurant restaurant = new Restaurant(code, name(site.name()));
        if (site.serviceHours() != null) {
            restaurant.setServiceHours(site.serviceHours());
        }
        restaurant.awaitMeasure(measureDays(site.measureDays()));

        String manager = email(site.managerEmail(), "gérant");
        String team = site.teamEmail() == null ? null : email(site.teamEmail(), "équipe");
        if ((site.groupCode() == null) != (site.groupManagerEmail() == null)) {
            throw new IllegalArgumentException("Un groupe se donne avec son responsable : --groupe et --responsable.");
        }
        String groupManager = null;   // seulement s'il faut créer son compte
        if (site.groupCode() != null) {
            String group = code(site.groupCode(), "code du groupe");
            String email = email(site.groupManagerEmail(), "responsable de groupe");
            if (restaurants.findByGroupCodeOrderByNameAsc(group).isEmpty()) {
                groupManager = email;
            } else if (!managesGroup(email, group)) {
                // Une faute de frappe ne doit pas montrer les chiffres d'un client à un autre.
                throw new IllegalArgumentException("Le groupe « " + group + " » existe déjà et " + email
                        + " n'en est pas le responsable.");
            }
            restaurant.setGroupCode(group);
        }
        restaurants.save(restaurant);

        List<Account> accounts = new ArrayList<>();
        if (!manager.equals(groupManager)) {   // un patron qui gère lui-même son site n'a qu'un compte
            accounts.add(account(manager, Role.MANAGER, restaurant));
        }
        if (groupManager != null) {
            accounts.add(account(groupManager, Role.ADMIN, restaurant));
        }
        if (team != null) {
            accounts.add(account(team, Role.STAFF, restaurant));
        }
        rules.save(new AlertRule(restaurant, AlertType.UNSERVED, UNSERVED_SECONDS));
        rules.save(new AlertRule(restaurant, AlertType.TO_CLEAR, TO_CLEAR_SECONDS));
        rules.save(new AlertRule(restaurant, AlertType.QUEUE_LENGTH, QUEUE_PERSONS));
        return result(true, restaurant, accounts);
    }

    /** Un mot de passe perdu : en donne un nouveau, provisoire. L'ancien ne marche plus. */
    @Transactional
    public Account resetPassword(String email) {
        String address = email(email, "compte");
        AppUser user = users.findByEmail(address)
                .orElseThrow(() -> new IllegalArgumentException("Aucun compte pour " + address + "."));
        String password = temporaryPassword();
        user.setTemporaryPassword(passwordEncoder.encode(password));
        return new Account(address, user.getRole(), password);
    }

    private Result result(boolean created, Restaurant restaurant, List<Account> accounts) {
        List<String> sites = restaurant.getGroupCode() == null ? List.of()
                : restaurants.findByGroupCodeOrderByNameAsc(restaurant.getGroupCode()).stream()
                        .map(Restaurant::getName).toList();
        return new Result(created, restaurant.getCode(), restaurant.getName(), restaurant.getMeasureDays(), accounts,
                restaurant.getGroupCode(), sites);
    }

    private boolean managesGroup(String email, String group) {
        return users.findByEmail(email)
                .filter(user -> user.getRole() == Role.ADMIN && group.equals(user.getRestaurant().getGroupCode()))
                .isPresent();
    }

    private Account account(String email, Role role, Restaurant restaurant) {
        users.findByEmail(email).ifPresent(user -> {
            throw new IllegalArgumentException("Le compte " + email + " existe déjà, pour « "
                    + user.getRestaurant().getName() + " ». Un compte ne sert qu'un site : donnez une autre adresse.");
        });
        String password = temporaryPassword();
        AppUser user = new AppUser(email, "", role, restaurant);
        user.setTemporaryPassword(passwordEncoder.encode(password));
        users.save(user);
        return new Account(email, role, password);
    }

    private static String code(String value, String what) {
        if (value == null || value.length() > MAX_CODE || !CODE.matcher(value).matches()) {
            throw new IllegalArgumentException("Le " + what + " s'écrit en minuscules sans accent, chiffres et tirets, "
                    + "par exemple bistrot-du-midi (" + MAX_CODE + " caractères au plus).");
        }
        return value;
    }

    private static String name(String value) {
        String name = value == null ? "" : value.strip();
        if (name.isEmpty() || name.length() > MAX_NAME) {
            throw new IllegalArgumentException("Donnez le nom du restaurant (" + MAX_NAME + " caractères au plus).");
        }
        if (name.indexOf('\uFFFD') >= 0) {
            throw new IllegalArgumentException("Les accents du nom sont illisibles : lancez la commande dans un "
                    + "terminal en UTF-8 (LC_ALL=C.UTF-8).");
        }
        return name;
    }

    private static int measureDays(Integer days) {
        if (days == null) {
            return Restaurant.DEFAULT_MEASURE_DAYS;
        }
        if (days < 1 || days > ServiceModeService.MAX_MEASURE_DAYS) {
            throw new IllegalArgumentException("La mesure dure de 1 à " + ServiceModeService.MAX_MEASURE_DAYS + " jours.");
        }
        return days;
    }

    /** Même règle que la page de connexion : une adresse acceptée ici doit pouvoir se connecter. */
    private String email(String value, String who) {
        String email = value == null ? "" : value.strip().toLowerCase(Locale.ROOT);
        if (!validator.validateValue(LoginRequest.class, "email", email).isEmpty()) {
            throw new IllegalArgumentException("Adresse e-mail invalide (" + who + ") : « " + email + " ».");
        }
        return email;
    }

    /** Seize caractères tirés au sort, par quatre : « k7mp-x2dq-9fhr-tw4c ». */
    private String temporaryPassword() {
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            if (i > 0 && i % 4 == 0) {
                password.append('-');
            }
            password.append(LETTERS.charAt(random.nextInt(LETTERS.length())));
        }
        return password.toString();
    }
}

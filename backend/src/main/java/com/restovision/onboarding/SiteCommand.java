package com.restovision.onboarding;

import com.restovision.RestoVisionApplication;
import com.restovision.domain.Role;
import com.restovision.onboarding.SiteOnboardingService.Account;
import com.restovision.onboarding.SiteOnboardingService.NewSite;
import com.restovision.onboarding.SiteOnboardingService.Result;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.boot.Banner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.NestedExceptionUtils;

/**
 * Commandes de l'éditeur, lancées à côté du serveur avec les mêmes variables (DB_URL…) :
 * <pre>java -jar app.jar nouveau-site --code=… --nom=… --email=…</pre>
 * Elles n'ouvrent aucun port et n'écoutent pas le broker. Codes de sortie : 0 fait (ou déjà fait),
 * 1 base injoignable ou panne, 2 refusé.
 */
public final class SiteCommand {
    static final String NEW_SITE = "nouveau-site";
    static final String NEW_PASSWORD = "nouveau-mot-de-passe";

    private static final Map<String, Set<String>> OPTIONS = Map.of(
            NEW_SITE, Set.of("code", "nom", "email", "equipe", "groupe", "responsable", "heures", "mesure"),
            NEW_PASSWORD, Set.of("email"));

    private static final String USAGE = """
            Créer un site :
              nouveau-site --code=bistrot-du-midi --nom="Bistrot du Midi" --email=gerant@exemple.fr
                facultatif :
                --equipe=salle@exemple.fr        compte partagé de la tablette de salle
                --groupe=code --responsable=…    client avec plusieurs restaurants (à donner dès le premier)
                --heures=11:30-14:30,19:00-22:30 heures de service
                --mesure=7                       jours de mesure sans alertes

            Mot de passe perdu :
              nouveau-mot-de-passe --email=gerant@exemple.fr
            """;

    private SiteCommand() {}

    public static boolean handles(String[] args) {
        return args.length > 0 && OPTIONS.containsKey(args[0]);
    }

    public static int main(String[] args) {
        // En UTF-8 quel que soit le terminal du serveur.
        PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        List<String> spring = new ArrayList<>(List.of("--restovision.demo.enabled=false",
                "--restovision.mqtt.enabled=false", "--logging.level.root=off"));
        Map<String, String> options;
        try {
            options = parse(args, spring);
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage() + "\n\n" + USAGE);
            return 2;
        }
        // Sans serveur web et en démarrage paresseux : seuls la base et les comptes sont chargés.
        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(RestoVisionApplication.class)
                .web(WebApplicationType.NONE).lazyInitialization(true).bannerMode(Banner.Mode.OFF)
                .logStartupInfo(false).run(spring.toArray(String[]::new))) {
            return run(args[0], options, context.getBean(SiteOnboardingService.class), out);
        } catch (RuntimeException e) {
            out.println("La commande n'a pas pu se terminer, rien n'a été changé : "
                    + NestedExceptionUtils.getMostSpecificCause(e).getMessage());
            out.println("Vérifiez que DB_URL, DB_USER et DB_PASSWORD sont ceux du serveur.");
            return 1;
        }
    }

    static int run(String command, Map<String, String> options, SiteOnboardingService service, PrintStream out) {
        try {
            if (NEW_PASSWORD.equals(command)) {
                Account account = service.resetPassword(options.get("email"));
                out.println("Nouveau mot de passe provisoire.\n");
                print(account, out);
                out.println("\nL'ancien ne marche plus. Les écrans déjà connectés le restent, 12 heures au plus.");
                return 0;
            }
            Result result = service.create(new NewSite(options.get("code"), options.get("nom"), options.get("email"),
                    options.get("equipe"), options.get("groupe"), options.get("responsable"), options.get("heures"),
                    number(options.get("mesure"))));
            print(result, out);
            return 0;
        } catch (IllegalArgumentException e) {
            out.println("Refusé, rien n'a été changé. " + e.getMessage());
            return 2;
        }
    }

    /** Lit « --nom=valeur ». Une option inconnue est refusée : une faute de frappe ne doit pas passer sous silence. */
    static Map<String, String> parse(String[] args, List<String> spring) {
        Map<String, String> options = new LinkedHashMap<>();
        for (int i = 1; i < args.length; i++) {
            String arg = args[i];
            if (arg.startsWith("--spring.")) {
                spring.add(arg);
                continue;
            }
            int equal = arg.indexOf('=');
            String name = arg.startsWith("--") && equal > 2 ? arg.substring(2, equal) : null;
            if (name == null || !OPTIONS.get(args[0]).contains(name)) {
                throw new IllegalArgumentException("Option inconnue : « " + arg + " ». Elles s'écrivent --nom=valeur.");
            }
            String value = arg.substring(equal + 1).strip();
            if (value.isEmpty() || options.put(name, value) != null) {
                throw new IllegalArgumentException("L'option --" + name + " est vide ou donnée deux fois.");
            }
        }
        return options;
    }

    private static Integer number(String value) {
        try {
            return value == null ? null : Integer.valueOf(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("« " + value + " » n'est pas un nombre de jours.");
        }
    }

    private static void print(Result site, PrintStream out) {
        if (!site.created()) {
            out.println("Le site « " + site.name() + " » (" + site.code() + ") existe déjà. Rien n'a été changé.");
            out.println("Mot de passe perdu ? " + NEW_PASSWORD + " --email=…");
            return;
        }
        out.println("Site créé : " + site.name() + " (" + site.code() + ")\n");
        site.accounts().forEach(account -> print(account, out));
        out.println("\nCes mots de passe provisoires ne seront plus affichés. Chacun choisit le sien à la première connexion.");
        if (site.groupCode() != null) {
            out.println("Groupe " + site.groupCode() + " : " + String.join(", ", site.groupSites()) + ".");
        }
        out.println("Alertes de départ : client non servi 5 min, table à débarrasser 3 min, 5 personnes dans la file.");
        out.println("Mesure sans alertes : " + site.measureDays() + " jours, à partir du premier signal du boîtier.");
        String box = "boitier-" + site.code();
        out.println("""

                1. Sur le boîtier, dans config/edge.json (garder le reste du fichier) :

                  "restaurantId": "%1$s",
                  "mqtt": { "host": "<adresse du serveur>", "port": 8883, "tls": true,
                            "username": "%2$s", "topicPrefix": "restovision" }

                2. Sur le broker, le compte du boîtier :

                  mosquitto_passwd /mosquitto/config/passwords %2$s

                   et ses droits, dans le fichier acl :

                  user %2$s
                  topic write restovision/%1$s/events
                  topic write restovision/%1$s/layout
                  topic read restovision/updates
                """.formatted(site.code(), box));
    }

    private static void print(Account account, PrintStream out) {
        out.printf("  %-22s %s%n  %-22s %s%n", label(account.role()), account.email(), "  mot de passe",
                account.temporaryPassword());
    }

    private static String label(Role role) {
        return switch (role) {
            case MANAGER -> "Gérant";
            case ADMIN -> "Responsable de groupe";
            case STAFF -> "Équipe";
        };
    }
}

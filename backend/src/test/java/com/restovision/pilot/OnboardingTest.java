package com.restovision.pilot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.restovision.domain.AlertRule;
import com.restovision.domain.AlertType;
import com.restovision.domain.Restaurant;
import com.restovision.domain.Role;
import com.restovision.domain.ServiceMode;
import com.restovision.edge.EdgeEvent;
import com.restovision.edge.EdgeEventService;
import com.restovision.onboarding.SiteOnboardingService;
import com.restovision.onboarding.SiteOnboardingService.Account;
import com.restovision.onboarding.SiteOnboardingService.NewSite;
import com.restovision.onboarding.SiteOnboardingService.Result;
import com.restovision.repo.AlertRuleRepository;
import com.restovision.repo.AppUserRepository;
import com.restovision.repo.RestaurantRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/** Mise en service d'un vrai restaurant : base vide, sans données de démonstration, comme en production. */
@SpringBootTest(properties = {"restovision.demo.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:onboarding;DB_CLOSE_DELAY=-1"})
@AutoConfigureMockMvc
class OnboardingTest {
    private static final String CHOSEN = "un-mot-de-passe-choisi";

    @Autowired SiteOnboardingService onboarding;
    @Autowired RestaurantRepository restaurants;
    @Autowired AlertRuleRepository rules;
    @Autowired AppUserRepository users;
    @Autowired EdgeEventService edge;
    @Autowired MockMvc http;
    @Autowired ObjectMapper json;

    private static NewSite site(String code) {
        return new NewSite(code, "Site " + code, "gerant@" + code + ".fr", null, null, null, null, null);
    }

    private static NewSite inGroup(String code, String group, String groupManager) {
        return new NewSite(code, "Site " + code, "gerant@" + code + ".fr", null, group, groupManager, null, null);
    }

    private MockHttpServletResponse post(String path, Map<String, String> body) throws Exception {
        return http.perform(MockMvcRequestBuilders.post(path).contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(body))).andReturn().getResponse();
    }

    private MockHttpServletResponse get(String path, String token) throws Exception {
        return http.perform(MockMvcRequestBuilders.get(path).header("Authorization", "Bearer " + token))
                .andReturn().getResponse();
    }

    /** Première connexion : remplace le mot de passe provisoire et renvoie le jeton. */
    private String firstLogin(Account account) throws Exception {
        MockHttpServletResponse changed = post("/api/auth/password", Map.of("email", account.email(),
                "currentPassword", account.temporaryPassword(), "newPassword", CHOSEN));
        assertThat(changed.getStatus()).isEqualTo(200);
        return json.readTree(changed.getContentAsString()).get("token").asText();
    }

    @Test
    void aNewSiteGetsItsManagerItsRulesAndStartsMeasuring() throws Exception {
        assertThat(restaurants.findByCode("demo")).isEmpty();
        Result other = onboarding.create(site("voisin"));
        Result created = onboarding.create(new NewSite("bistrot-midi", "Bistrot du Midi", " Gerant@Midi.fr ",
                "salle@midi.fr", null, null, "12:00-15:00", null));

        assertThat(created.created()).isTrue();
        assertThat(created.accounts()).extracting(Account::email, Account::role)
                .containsExactly(tuple("gerant@midi.fr", Role.MANAGER), tuple("salle@midi.fr", Role.STAFF));
        Restaurant restaurant = restaurants.findByCode("bistrot-midi").orElseThrow();
        assertThat(rules.findByRestaurantOrderByTypeAsc(restaurant))
                .extracting(AlertRule::getType, AlertRule::getThreshold, AlertRule::isEnabled)
                .containsExactlyInAnyOrder(tuple(AlertType.UNSERVED, 300, true), tuple(AlertType.TO_CLEAR, 180, true),
                        tuple(AlertType.QUEUE_LENGTH, 5, true));
        assertThat(restaurant.getServiceHours()).isEqualTo("12:00-15:00");
        assertThat(restaurant.isMeasuring(Instant.now())).isTrue();

        // Le gérant se connecte et ne voit que son site.
        edge.handle(new EdgeEvent("TABLE_STATE", "voisin", "V1", Instant.now(), "WAITING", "EMPTY", 2, 0, null));
        edge.handle(new EdgeEvent("TABLE_STATE", "bistrot-midi", "M1", Instant.now(), "WAITING", "EMPTY", 2, 0, null));
        String token = firstLogin(created.accounts().get(0));
        JsonNode zones = json.readTree(get("/api/zones", token).getContentAsString());
        assertThat(zones).hasSize(1);
        assertThat(zones.get(0).get("code").asText()).isEqualTo("M1");
        JsonNode settings = json.readTree(get("/api/restaurant", token).getContentAsString());
        assertThat(settings.get("mode").asText()).isEqualTo("MESURE");
        assertThat(get("/api/group", token).getStatus()).isEqualTo(403);
        assertThat(other.accounts()).hasSize(1);
    }

    /** Le boîtier est posé des jours après la création du site : la mesure ne doit pas s'écouler sans lui. */
    @Test
    void theMeasureWaitsForTheFirstSignalOfTheBox() {
        onboarding.create(site("attente"));
        Restaurant created = restaurants.findByCode("attente").orElseThrow();
        assertThat(created.isAwaitingMeasure()).isTrue();
        assertThat(created.isMeasuring(Instant.now().plus(Duration.ofDays(30)))).isTrue();   // toujours sans alertes
        assertThat(created.getMeasureStartedAt()).isNull();

        Instant before = Instant.now();
        // Une horloge de boîtier très en retard ne doit pas terminer la mesure d'avance.
        edge.handle(new EdgeEvent("TABLE_STATE", "attente", "T1", Instant.parse("2020-01-01T00:00:00Z"), "WAITING",
                "EMPTY", 2, 0, null));
        Restaurant measuring = restaurants.findByCode("attente").orElseThrow();
        assertThat(measuring.getMode()).isEqualTo(ServiceMode.MESURE);
        assertThat(measuring.getMeasureStartedAt()).isBetween(before.minusSeconds(1), Instant.now());
        assertThat(measuring.measureEndsAt()).isEqualTo(measuring.getMeasureStartedAt().plus(Duration.ofDays(7)));

        // Le signal suivant ne relance pas la mesure.
        edge.handle(new EdgeEvent("TABLE_STATE", "attente", "T1", Instant.now(), "SERVED", "WAITING", 2, 1, null));
        assertThat(restaurants.findByCode("attente").orElseThrow().getMeasureStartedAt())
                .isEqualTo(measuring.getMeasureStartedAt());
    }

    @Test
    void aGroupManagerComparesOnlyTheSitesOfItsGroup() throws Exception {
        Result first = onboarding.create(inGroup("chaine-nord", "chaine", "siege@chaine.fr"));
        Result second = onboarding.create(inGroup("chaine-sud", "chaine", "siege@chaine.fr"));
        onboarding.create(inGroup("autre-un", "autre", "siege@autre.fr"));
        onboarding.create(site("sans-groupe"));

        assertThat(second.accounts()).extracting(Account::role).containsExactly(Role.MANAGER);   // pas de second siège
        assertThat(second.groupSites()).containsExactly("Site chaine-nord", "Site chaine-sud");
        Account head = first.accounts().stream().filter(a -> a.role() == Role.ADMIN).findFirst().orElseThrow();
        JsonNode group = json.readTree(get("/api/group", firstLogin(head)).getContentAsString());
        assertThat(group.get("sites").findValuesAsText("code")).containsExactly("chaine-nord", "chaine-sud");
    }

    @Test
    void aSiteDoesNotJoinTheGroupOfAnotherClientByMistake() {
        onboarding.create(inGroup("client-a", "groupe-a", "siege@client-a.fr"));
        onboarding.create(inGroup("client-b", "groupe-b", "siege@client-b.fr"));

        for (String stranger : List.of("siege@client-b.fr", "gerant@client-a.fr", "inconnu@ailleurs.fr")) {
            assertThatThrownBy(() -> onboarding.create(inGroup("client-c", "groupe-a", stranger)))
                    .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("groupe-a");
        }
        assertThatThrownBy(() -> onboarding.create(inGroup("client-c", "groupe-a", null)))
                .hasMessageContaining("--responsable");
        assertThat(restaurants.findByCode("client-c")).isEmpty();
    }

    @Test
    void runningAgainOnAnExistingSiteChangesNothing() {
        Result first = onboarding.create(site("deja-la"));
        String hash = users.findByEmail("gerant@deja-la.fr").orElseThrow().getPasswordHash();

        Result again = onboarding.create(new NewSite("deja-la", "Autre nom", "autre@deja-la.fr", null, null, null, null, 3));
        assertThat(first.created()).isTrue();
        assertThat(again.created()).isFalse();
        assertThat(again.name()).isEqualTo("Site deja-la");
        assertThat(again.accounts()).isEmpty();
        assertThat(users.findByEmail("autre@deja-la.fr")).isEmpty();
        assertThat(users.findByEmail("gerant@deja-la.fr").orElseThrow().getPasswordHash()).isEqualTo(hash);
        assertThat(rules.findByRestaurantOrderByTypeAsc(restaurants.findByCode("deja-la").orElseThrow())).hasSize(3);
        assertThat(restaurants.findByCode("deja-la").orElseThrow().getMeasureDays()).isEqualTo(7);
    }

    @Test
    void aRefusedSiteLeavesNothingBehind() {
        onboarding.create(site("premier"));
        // L'adresse de l'équipe est déjà prise : ni le site, ni le compte du gérant créé juste avant, ne restent.
        assertThatThrownBy(() -> onboarding.create(new NewSite("second", "Second", "gerant@second.fr",
                "gerant@premier.fr", null, null, null, null))).hasMessageContaining("existe déjà");
        assertThat(restaurants.findByCode("second")).isEmpty();
        assertThat(users.findByEmail("gerant@second.fr")).isEmpty();

        // Un code qui sortirait de son sujet MQTT, ou une adresse que la page de connexion refuserait.
        for (String code : List.of("a/b", "+", "#", "Midi", "café", "a b", "-a", "")) {
            assertThatThrownBy(() -> onboarding.create(site(code))).isInstanceOf(IllegalArgumentException.class);
        }
        assertThatThrownBy(() -> onboarding.create(new NewSite("sans-arobase", "X", "gerant", null, null, null, null, null)))
                .hasMessageContaining("e-mail");
        assertThatThrownBy(() -> onboarding.create(new NewSite("trop-long", "X", "a@b.fr", null, null, null, null, 61)))
                .hasMessageContaining("60 jours");
    }

    @Test
    void aTemporaryPasswordOpensNothingUntilItIsReplaced() throws Exception {
        Account manager = onboarding.create(site("provisoire")).accounts().get(0);
        Map<String, String> login = Map.of("email", manager.email(), "password", manager.temporaryPassword());

        JsonNode answer = json.readTree(post("/api/auth/login", login).getContentAsString());
        assertThat(answer.get("mustChangePassword").asBoolean()).isTrue();
        assertThat(answer.get("token").isNull()).isTrue();

        // Trop court, identique, ou mauvais mot de passe actuel : refusé.
        assertThat(change(manager.email(), manager.temporaryPassword(), "court")).isEqualTo(400);
        assertThat(change(manager.email(), manager.temporaryPassword(), manager.temporaryPassword())).isEqualTo(400);
        assertThat(change(manager.email(), manager.temporaryPassword(), "é".repeat(40))).isEqualTo(400);   // 80 octets
        assertThat(change(manager.email(), "mauvais", CHOSEN)).isEqualTo(401);

        assertThat(get("/api/zones", firstLogin(manager)).getStatus()).isEqualTo(200);
        assertThat(post("/api/auth/login", login).getStatus()).isEqualTo(401);   // le provisoire ne marche plus
        JsonNode chosen = json.readTree(post("/api/auth/login",
                Map.of("email", manager.email(), "password", CHOSEN)).getContentAsString());
        assertThat(chosen.get("mustChangePassword").asBoolean()).isFalse();
        assertThat(get("/api/zones", chosen.get("token").asText()).getStatus()).isEqualTo(200);
    }

    private int change(String email, String current, String next) throws Exception {
        return post("/api/auth/password", Map.of("email", email, "currentPassword", current, "newPassword", next))
                .getStatus();
    }

    @Test
    void aLostPasswordIsReplacedByANewTemporaryOne() throws Exception {
        Account manager = onboarding.create(site("perdu")).accounts().get(0);
        firstLogin(manager);

        Account reset = onboarding.resetPassword("GERANT@perdu.fr");
        assertThat(post("/api/auth/login", Map.of("email", manager.email(), "password", CHOSEN)).getStatus()).isEqualTo(401);
        JsonNode answer = json.readTree(post("/api/auth/login",
                Map.of("email", manager.email(), "password", reset.temporaryPassword())).getContentAsString());
        assertThat(answer.get("mustChangePassword").asBoolean()).isTrue();
        assertThatThrownBy(() -> onboarding.resetPassword("personne@perdu.fr")).hasMessageContaining("Aucun compte");
    }

    @Test
    void theLoginPageOffersTheDemoAccountOnlyWhereItExists() throws Exception {
        JsonNode options = json.readTree(http.perform(MockMvcRequestBuilders.get("/api/auth/options"))
                .andReturn().getResponse().getContentAsString());
        assertThat(options.get("demo").asBoolean()).isFalse();
    }
}

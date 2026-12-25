package com.restovision.onboarding;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.config.ScheduledTaskHolder;

/** La commande de l'éditeur : ce qu'elle lit et ce qu'elle affiche. */
@SpringBootTest(properties = {"restovision.demo.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:commande;DB_CLOSE_DELAY=-1"})
class SiteCommandTest {
    @Autowired SiteOnboardingService service;
    @Autowired ScheduledTaskHolder tasks;

    private int exit;

    private String run(String... args) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        exit = SiteCommand.run(args[0], SiteCommand.parse(args, new ArrayList<>()), service,
                new PrintStream(bytes, true, StandardCharsets.UTF_8));
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void theCommandPrintsThePasswordOnceAndTheSettingsOfTheBox() {
        String[] args = {"nouveau-site", "--code=commande", "--nom=Café Été", "--email=gerant@commande.fr"};
        String first = run(args);
        assertThat(exit).isZero();
        assertThat(first).contains("Café Été", "gerant@commande.fr", "\"restaurantId\": \"commande\"",
                "\"username\": \"boitier-commande\"", "topic write restovision/commande/events")
                .containsPattern("mot de passe\\s+[a-z2-9]{4}(-[a-z2-9]{4}){3}");

        String again = run(args);
        assertThat(exit).isZero();
        assertThat(again).contains("existe déjà", "Rien n'a été changé").doesNotContainPattern("[a-z2-9]{4}(-[a-z2-9]{4}){3}");
    }

    /** Le vrai point d'entrée : démarrage sans serveur web, sur une base à part, puis lecture par une autre connexion. */
    @Test
    void theRealEntryPointCreatesTheSiteWithoutStartingTheServer() throws Exception {
        String url = "jdbc:h2:mem:entree;DB_CLOSE_DELAY=-1";
        assertThat(SiteCommand.main(new String[] {"nouveau-site", "--code=entree", "--nom=Entrée",
                "--email=gerant@entree.fr", "--spring.datasource.url=" + url,
                "--spring.jpa.hibernate.ddl-auto=update"})).isZero();   // sinon la base de test s'efface en sortant
        try (var connection = DriverManager.getConnection(url, "sa", "");
             var rows = connection.createStatement().executeQuery("select code from rv_restaurant")) {
            assertThat(rows.next()).isTrue();
            assertThat(rows.getString(1)).isEqualTo("entree");
            assertThat(rows.next()).isFalse();   // aucune donnée de démonstration
        }
        assertThat(SiteCommand.main(new String[] {"nouveau-site", "--code"})).isEqualTo(2);
    }

    /** Les alertes, les rapports et la purge ne tournent pas pendant une commande, mais toujours sur le serveur. */
    @Test
    void theServerStillRunsItsScheduledTasks() {
        assertThat(tasks.getScheduledTasks()).extracting(Object::toString)
                .anyMatch(task -> task.contains("AlertService")).anyMatch(task -> task.contains("BoxOutageNotifier"));
    }

    @Test
    void aRefusalSaysWhyAndExitsWithAnError() {
        assertThat(run("nouveau-site", "--code=sans-gerant", "--nom=X")).contains("Refusé", "gérant");
        assertThat(exit).isEqualTo(2);
        assertThat(run("nouveau-mot-de-passe", "--email=personne@commande.fr")).contains("Aucun compte");
        assertThat(exit).isEqualTo(2);
    }

    @Test
    void aMistypedOptionIsRefusedInsteadOfIgnored() {
        List<String> spring = new ArrayList<>();
        assertThatThrownBy(() -> SiteCommand.parse(new String[] {"nouveau-site", "--group=x"}, spring))
                .hasMessageContaining("--group=x");
        assertThatThrownBy(() -> SiteCommand.parse(new String[] {"nouveau-mot-de-passe", "--code=x"}, spring))
                .hasMessageContaining("--code=x");
        assertThatThrownBy(() -> SiteCommand.parse(new String[] {"nouveau-site", "--code=a", "--code=b"}, spring))
                .hasMessageContaining("deux fois");
        assertThat(SiteCommand.parse(new String[] {"nouveau-site", "--spring.profiles.active=prod"}, spring)).isEmpty();
        assertThat(spring).containsExactly("--spring.profiles.active=prod");
        assertThat(SiteCommand.handles(new String[] {"--spring.profiles.active=prod"})).isFalse();
    }
}

package com.restovision.edge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.restovision.domain.Restaurant;
import com.restovision.domain.ServiceHours;
import com.restovision.ops.OpsChannel;
import com.restovision.repo.RestaurantRepository;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Alerte « boîtier hors ligne » au fondateur, avec une horloge simulée : un mardi de janvier, déjeuner de
 * 11 h 30 à 14 h 30. Une notification à la coupure, une au retour, rien en dehors du service.
 */
@SpringBootTest
class BoxOutageTest {
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");

    /** Garde les notifications au lieu de les envoyer. */
    static class RecordingChannel implements OpsChannel {
        final List<String> sent = new ArrayList<>();

        @Override public boolean isConfigured() { return true; }
        @Override public void send(String subject, String text) { sent.add(subject + " | " + text); }
    }

    @TestConfiguration
    static class Channels {
        @Bean RecordingChannel recordingChannel() { return new RecordingChannel(); }
    }

    @Autowired RestaurantRepository restaurants;
    @Autowired BoxService boxes;
    @Autowired BoxOutageNotifier outages;
    @Autowired RecordingChannel channel;

    /** Un instant du mardi 12 janvier 2027, heure de Paris. */
    private static Instant at(int hour, int minute) {
        return LocalDateTime.of(2027, 1, 12, hour, minute).atZone(PARIS).toInstant();
    }

    private void heartbeat(String restaurant, String box, Instant when) {
        boxes.heartbeat(EdgeEvent.heartbeat(restaurant, box, "caméra", 5, 60), when);
    }

    /** Passe le temps jusqu'à `when` : les boîtiers muets passent hors ligne, puis le fondateur est prévenu si besoin. */
    private void clock(Instant when) {
        boxes.checkSilentBoxes(when);
        outages.check(when);
    }

    @BeforeEach
    void clear() {
        channel.sent.clear();
    }

    @Test
    void anOutageDuringServiceIsReportedOnceThenItsReturn() {
        restaurants.save(new Restaurant("panne-midi", "Brasserie du midi"));
        heartbeat("panne-midi", "salle", at(12, 0));

        clock(at(12, 3));
        assertThat(channel.sent).isEmpty();   // hors ligne depuis 3 min : on attend encore
        clock(at(12, 6));
        assertThat(channel.sent).singleElement().satisfies(message -> {
            assertThat(message).startsWith("Boîtier hors ligne : Brasserie du midi");
            assertThat(message).contains("salle", "depuis 12:00");
        });
        clock(at(12, 10));
        clock(at(12, 40));
        assertThat(channel.sent).hasSize(1);   // pas de relance

        heartbeat("panne-midi", "salle", at(12, 50));
        assertThat(channel.sent).hasSize(2);
        assertThat(channel.sent.get(1)).startsWith("Boîtier de nouveau en ligne").contains("après 50 min de coupure");

        heartbeat("panne-midi", "salle", at(12, 51));
        assertThat(channel.sent).hasSize(2);   // le signal suivant ne redit rien
    }

    @Test
    void anOutageOutsideServiceHoursIsNotReported() {
        restaurants.save(new Restaurant("panne-apres-midi", "Café de l'après-midi"));
        heartbeat("panne-apres-midi", "salle", at(15, 0));

        clock(at(15, 10));
        clock(at(16, 30));
        assertThat(channel.sent).isEmpty();

        heartbeat("panne-apres-midi", "salle", at(17, 0));
        assertThat(channel.sent).isEmpty();   // aucune coupure signalée, donc aucun retour à signaler
    }

    @Test
    void anOutageThatStartedBeforeTheServiceIsReportedWhenTheServiceStarts() {
        restaurants.save(new Restaurant("panne-matin", "Bistrot du matin"));
        heartbeat("panne-matin", "salle", at(10, 0));

        clock(at(11, 0));
        assertThat(channel.sent).isEmpty();
        clock(at(11, 31));
        assertThat(channel.sent).singleElement().asString().contains("depuis 10:00");
    }

    @Test
    void serviceHoursAreReadAndChecked() {
        ServiceHours hours = ServiceHours.parse(ServiceHours.DEFAULT);
        assertThat(hours.contains(LocalTime.of(12, 0))).isTrue();
        assertThat(hours.contains(LocalTime.of(14, 30))).isFalse();
        assertThat(hours.contains(LocalTime.of(16, 0))).isFalse();
        assertThat(hours.contains(LocalTime.of(22, 0))).isTrue();
        assertThat(ServiceHours.parse("9:00-11:00 ; 19:00-01:00").text()).isEqualTo("09:00-11:00,19:00-01:00");
        assertThat(ServiceHours.parse("19:00-01:00").contains(LocalTime.of(0, 30))).isTrue();
        assertThatThrownBy(() -> ServiceHours.parse("midi")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ServiceHours.parse("12:00-12:00")).isInstanceOf(IllegalArgumentException.class);
    }
}

package com.restovision.ops;

import static org.assertj.core.api.Assertions.assertThat;

import com.restovision.domain.Alert;
import com.restovision.domain.AlertType;
import com.restovision.domain.AppUser;
import com.restovision.domain.FalseAlarmReason;
import com.restovision.domain.Restaurant;
import com.restovision.domain.Role;
import com.restovision.domain.TableState;
import com.restovision.domain.Zone;
import com.restovision.domain.ZoneEvent;
import com.restovision.domain.ZoneType;
import com.restovision.repo.AlertRepository;
import com.restovision.repo.AppUserRepository;
import com.restovision.repo.RestaurantRepository;
import com.restovision.repo.ZoneEventRepository;
import com.restovision.repo.ZoneRepository;
import com.restovision.waste.PlateReturn;
import com.restovision.waste.PlateReturnRepository;
import jakarta.persistence.EntityManager;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/** Durées de conservation de docs/CONFORMITE.md : 400 jours pour l'historique, 90 jours pour le compte d'un signalement. */
@SpringBootTest
@Transactional
class RetentionTest {
    @Autowired RestaurantRepository restaurants;
    @Autowired ZoneRepository zones;
    @Autowired ZoneEventRepository events;
    @Autowired AlertRepository alerts;
    @Autowired PlateReturnRepository plates;
    @Autowired AppUserRepository users;
    @Autowired RetentionService retention;
    @Autowired EntityManager entities;

    private static Instant daysAgo(Instant now, int days) {
        return now.minus(Duration.ofDays(days));
    }

    @Test
    void oldHistoryIsErasedAndReportersAreDetachedAfterNinetyDays() {
        Instant now = Instant.parse("2027-06-01T10:00:00Z");
        Restaurant restaurant = restaurants.save(new Restaurant("conservation", "Conservation"));
        Zone table = zones.save(new Zone(restaurant, "T1", ZoneType.TABLE));
        AppUser waiter = users.save(new AppUser("equipe@conservation.test", "x", Role.STAFF, restaurant));

        ZoneEvent old = events.save(new ZoneEvent(table, TableState.WAITING, TableState.EMPTY, 2, 0, daysAgo(now, 401)));
        ZoneEvent recent = events.save(new ZoneEvent(table, TableState.WAITING, TableState.EMPTY, 2, 0, daysAgo(now, 10)));
        plates.save(new PlateReturn(table, daysAgo(now, 450), 2, 1));
        Alert oldAlert = alerts.save(new Alert(table, AlertType.UNSERVED, "ancienne", daysAgo(now, 420)));
        Alert reported = new Alert(table, AlertType.UNSERVED, "signalée il y a 100 jours", daysAgo(now, 100));
        reported.markFalseAlarm(daysAgo(now, 100), FalseAlarmReason.EMPTY_TABLE, waiter);
        reported = alerts.save(reported);
        Alert fresh = new Alert(table, AlertType.UNSERVED, "signalée hier", daysAgo(now, 1));
        fresh.markFalseAlarm(daysAgo(now, 1), FalseAlarmReason.WRONG_ZONE, waiter);
        fresh = alerts.save(fresh);

        assertThat(retention.purge(now)).isEqualTo(4);   // 1 événement, 1 retour, 1 alerte, 1 compte détaché
        entities.clear();   // relire la base, pas les objets gardés en mémoire

        assertThat(events.findById(old.getId())).isEmpty();
        assertThat(events.findById(recent.getId())).isPresent();
        assertThat(plates.findBetween(restaurant, daysAgo(now, 1000), now)).isEmpty();
        assertThat(alerts.findById(oldAlert.getId())).isEmpty();
        Alert kept = alerts.findById(reported.getId()).orElseThrow();
        assertThat(kept.getFalseAlarmBy()).isNull();                              // plus personne derrière
        assertThat(kept.getFalseAlarmReason()).isEqualTo(FalseAlarmReason.EMPTY_TABLE);   // le motif reste
        assertThat(alerts.findById(fresh.getId()).orElseThrow().getFalseAlarmBy()).isNotNull();
    }
}

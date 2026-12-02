package com.restovision.alert;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.restovision.api.Dtos.AlertDto;
import com.restovision.api.Dtos.JournalDto;
import com.restovision.api.RestaurantQueryService;
import com.restovision.domain.AlertRule;
import com.restovision.domain.AlertType;
import com.restovision.domain.AppUser;
import com.restovision.domain.FalseAlarmReason;
import com.restovision.domain.Restaurant;
import com.restovision.domain.Role;
import com.restovision.edge.EdgeEvent;
import com.restovision.edge.EdgeEventService;
import com.restovision.repo.AlertRuleRepository;
import com.restovision.repo.AppUserRepository;
import com.restovision.repo.RestaurantRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

/** Fausses alertes signalées par l'équipe, journal du site et taux de fausses alertes. */
@SpringBootTest
class AlertJournalTest {
    private static final LocalDate TODAY = LocalDate.now(ZoneId.of("Europe/Paris"));

    @Autowired RestaurantRepository restaurants;
    @Autowired AlertRuleRepository rules;
    @Autowired AppUserRepository users;
    @Autowired EdgeEventService edge;
    @Autowired RestaurantQueryService queries;
    @Autowired AlertJournalService journal;

    @Test
    void theRateIsFalseAlarmsOverAllAlerts() {
        assertThat(AlertJournalService.falseAlarmRate(10, 1)).isEqualTo(0.1);
        assertThat(AlertJournalService.falseAlarmRate(4, 4)).isEqualTo(1.0);
        assertThat(AlertJournalService.falseAlarmRate(3, 0)).isEqualTo(0.0);
    }

    @Test
    void withoutAnyAlertThereIsNoRateRatherThanZero() {
        assertThat(AlertJournalService.falseAlarmRate(0, 0)).isNull();
    }

    @Test
    void aReportedFalseAlarmIsKeptInTheJournalAndCountsInTheRate() {
        Restaurant restaurant = restaurants.save(new Restaurant("journal", "Journal"));
        rules.save(new AlertRule(restaurant, AlertType.UNSERVED, 300));
        users.save(new AppUser("serveur@journal.test", "x", Role.STAFF, restaurant));
        Instant tenMinutesAgo = Instant.now().minusSeconds(600);
        edge.handle(new EdgeEvent("TABLE_STATE", "journal", "T1", tenMinutesAgo, "WAITING", "EMPTY", 2, 0, null));
        edge.handle(new EdgeEvent("TABLE_STATE", "journal", "T2", tenMinutesAgo, "WAITING", "EMPTY", 3, 0, null));
        AlertDto t1 = queries.openAlerts("journal").stream().filter(a -> a.zoneCode().equals("T1")).findFirst().orElseThrow();

        AlertDto reported = journal.markFalseAlarm("journal", t1.id(), FalseAlarmReason.EMPTY_TABLE,
                "serveur@journal.test", Instant.now());
        assertThat(reported.falseAlarmAt()).isNotNull();
        assertThat(reported.falseAlarmReason()).isEqualTo(FalseAlarmReason.EMPTY_TABLE);
        assertThat(reported.acknowledgedAt()).isNotNull();   // plus annoncée à l'équipe

        JournalDto forManager = journal.journal("journal", TODAY.minusDays(6), TODAY, true);
        assertThat(forManager.total()).isEqualTo(2);
        assertThat(forManager.falseAlarms()).isEqualTo(1);
        assertThat(forManager.falseAlarmRate()).isEqualTo(0.5);
        assertThat(forManager.entries()).anySatisfy(e -> {
            assertThat(e.zoneCode()).isEqualTo("T1");
            assertThat(e.falseAlarmReason()).isEqualTo(FalseAlarmReason.EMPTY_TABLE);
            assertThat(e.reportedBy()).isEqualTo("serveur@journal.test");
        });

        JournalDto forStaff = journal.journal("journal", TODAY.minusDays(6), TODAY, false);
        assertThat(forStaff.entries()).allSatisfy(e -> assertThat(e.reportedBy()).isNull());

        JournalDto yesterdayOnly = journal.journal("journal", TODAY.minusDays(1), TODAY.minusDays(1), true);
        assertThat(yesterdayOnly.total()).isZero();
        assertThat(yesterdayOnly.falseAlarmRate()).isNull();
    }

    @Test
    void aReasonIsOptionalAndAnotherRestaurantsAlertCannotBeReported() {
        Restaurant restaurant = restaurants.save(new Restaurant("journal-b", "Journal B"));
        rules.save(new AlertRule(restaurant, AlertType.UNSERVED, 300));
        edge.handle(new EdgeEvent("TABLE_STATE", "journal-b", "T1", Instant.now().minusSeconds(600), "WAITING",
                "EMPTY", 2, 0, null));
        AlertDto alert = queries.openAlerts("journal-b").get(0);

        assertThatThrownBy(() -> journal.markFalseAlarm("demo", alert.id(), null, null, Instant.now()))
                .isInstanceOf(ResponseStatusException.class);
        AlertDto reported = journal.markFalseAlarm("journal-b", alert.id(), null, null, Instant.now());
        assertThat(reported.falseAlarmAt()).isNotNull();
        assertThat(reported.falseAlarmReason()).isNull();
    }
}

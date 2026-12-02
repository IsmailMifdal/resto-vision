package com.restovision.pilot;

import static org.assertj.core.api.Assertions.assertThat;

import com.restovision.alert.AlertService;
import com.restovision.api.Dtos.ModeUpdate;
import com.restovision.api.Dtos.RestaurantDto;
import com.restovision.api.RestaurantQueryService;
import com.restovision.domain.AlertRule;
import com.restovision.domain.AlertType;
import com.restovision.domain.Restaurant;
import com.restovision.domain.ServiceMode;
import com.restovision.domain.TableState;
import com.restovision.edge.EdgeEvent;
import com.restovision.edge.EdgeEventService;
import com.restovision.repo.AlertRuleRepository;
import com.restovision.repo.RestaurantRepository;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Mode mesure d'un pilote : les tables sont suivies, mais aucune alerte n'est créée avant le passage en mode actif. */
@SpringBootTest
class ServiceModeTest {
    @Autowired RestaurantRepository restaurants;
    @Autowired AlertRuleRepository rules;
    @Autowired EdgeEventService edge;
    @Autowired AlertService alerts;
    @Autowired ServiceModeService modes;
    @Autowired RestaurantQueryService queries;

    /** Un restaurant de pilote, en mesure depuis `measureStart`, avec une alerte « non servi » à 5 minutes. */
    private Restaurant pilot(String code, Instant measureStart) {
        Restaurant restaurant = new Restaurant(code, "Pilote " + code);
        restaurant.startMeasure(measureStart, 7);
        restaurant = restaurants.save(restaurant);
        rules.save(new AlertRule(restaurant, AlertType.UNSERVED, 300));
        return restaurant;
    }

    private void waitingSince(String restaurant, String table, Instant since) {
        edge.handle(new EdgeEvent("TABLE_STATE", restaurant, table, since, "WAITING", "EMPTY", 2, 0, null));
    }

    @Test
    void noAlertDuringTheMeasureButTheTableIsStillTracked() {
        pilot("pilote-mesure", Instant.now().minus(Duration.ofDays(1)));
        waitingSince("pilote-mesure", "T1", Instant.now().minusSeconds(600));
        alerts.evaluateAll(Instant.now());

        assertThat(queries.openAlerts("pilote-mesure")).isEmpty();
        assertThat(queries.zones("pilote-mesure"))
                .anyMatch(z -> z.code().equals("T1") && z.state() == TableState.WAITING);
        assertThat(queries.restaurantSettings("pilote-mesure").mode()).isEqualTo(ServiceMode.MESURE);
    }

    @Test
    void afterSevenDaysTheRestaurantTurnsActiveByItselfAndAlertsAreCreated() {
        Instant start = Instant.now().minus(Duration.ofDays(8)).truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        pilot("pilote-auto", start);
        waitingSince("pilote-auto", "T1", Instant.now().minusSeconds(600));
        // Huit jours après le début : la mesure de sept jours est finie, même avant le passage de la tâche planifiée.
        assertThat(queries.openAlerts("pilote-auto")).anyMatch(a -> a.type() == AlertType.UNSERVED);

        modes.activateDue(Instant.now());
        RestaurantDto settings = queries.restaurantSettings("pilote-auto");
        assertThat(settings.mode()).isEqualTo(ServiceMode.ACTIF);
        assertThat(settings.measureStartedAt()).isEqualTo(start);
        assertThat(settings.measureEndedAt()).isEqualTo(start.plus(Duration.ofDays(7)));   // la période « avant » du bilan
        assertThat(settings.measureEndsAt()).isNull();
    }

    @Test
    void theManagerCanSwitchToActiveBeforeTheEnd() {
        pilot("pilote-manuel", Instant.now().minus(Duration.ofDays(2)));
        waitingSince("pilote-manuel", "T2", Instant.now().minusSeconds(600));
        alerts.evaluateAll(Instant.now());
        assertThat(queries.openAlerts("pilote-manuel")).isEmpty();

        RestaurantDto active = queries.updateMode("pilote-manuel", new ModeUpdate(ServiceMode.ACTIF, null));
        assertThat(active.mode()).isEqualTo(ServiceMode.ACTIF);
        assertThat(active.measureEndedAt()).isNotNull();

        alerts.evaluateAll(Instant.now());
        assertThat(queries.openAlerts("pilote-manuel"))
                .anyMatch(a -> a.zoneCode().equals("T2") && a.type() == AlertType.UNSERVED);
    }

    @Test
    void startingANewMeasureStopsTheAlertsAgain() {
        Restaurant restaurant = restaurants.save(new Restaurant("pilote-relance", "Pilote relancé"));
        rules.save(new AlertRule(restaurant, AlertType.UNSERVED, 300));
        assertThat(queries.restaurantSettings("pilote-relance").mode()).isEqualTo(ServiceMode.ACTIF);

        RestaurantDto measuring = queries.updateMode("pilote-relance", new ModeUpdate(ServiceMode.MESURE, 3));
        assertThat(measuring.measureDays()).isEqualTo(3);
        assertThat(Duration.between(measuring.modeSince(), measuring.measureEndsAt())).isEqualTo(Duration.ofDays(3));

        waitingSince("pilote-relance", "T3", Instant.now().minusSeconds(600));
        assertThat(queries.openAlerts("pilote-relance")).isEmpty();
    }

    @Test
    void theMeasureEndsExactlyAfterItsDuration() {
        Restaurant restaurant = new Restaurant("x", "X");
        Instant start = Instant.parse("2027-01-12T10:00:00Z");
        restaurant.startMeasure(start, 7);
        assertThat(restaurant.isMeasuring(start.plus(Duration.ofDays(7)).minusSeconds(1))).isTrue();
        assertThat(restaurant.isMeasuring(start.plus(Duration.ofDays(7)))).isFalse();

        restaurant.activate(start.plus(Duration.ofDays(3)));
        assertThat(restaurant.isMeasuring(start.plus(Duration.ofDays(4)))).isFalse();
        assertThat(restaurant.getMeasureEndedAt()).isEqualTo(start.plus(Duration.ofDays(3)));
    }
}

package com.restovision.pilot;

import static org.assertj.core.api.Assertions.assertThat;

import com.restovision.api.Dtos.PilotPeriodDto;
import com.restovision.api.Dtos.PilotReportDto;
import com.restovision.demo.DemoDataSeeder;
import com.restovision.domain.Alert;
import com.restovision.domain.AlertRule;
import com.restovision.domain.AlertType;
import com.restovision.domain.FalseAlarmReason;
import com.restovision.domain.Restaurant;
import com.restovision.domain.Zone;
import com.restovision.domain.ZoneEvent;
import com.restovision.domain.ZoneType;
import com.restovision.repo.AlertRepository;
import com.restovision.repo.AlertRuleRepository;
import com.restovision.repo.RestaurantRepository;
import com.restovision.repo.ZoneEventRepository;
import com.restovision.repo.ZoneRepository;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Bilan avant/après sur les services fictifs du compte démo (ceux du simulateur de l'historique) : sept jours de
 * mesure où l'équipe sert plus lentement, puis sept jours avec les alertes actives.
 */
@SpringBootTest
class PilotReportTest {
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");
    private static final int TABLES = 8;

    @Autowired RestaurantRepository restaurants;
    @Autowired ZoneRepository zones;
    @Autowired ZoneEventRepository events;
    @Autowired AlertRuleRepository rules;
    @Autowired AlertRepository alerts;
    @Autowired PilotReportService reports;

    @Test
    void theDemoServicesGiveACoherentBeforeAndAfterReport() {
        LocalDate today = LocalDate.now(PARIS);
        Instant measureStart = today.minusDays(14).atStartOfDay(PARIS).toInstant();
        Instant measureEnd = today.minusDays(7).atStartOfDay(PARIS).toInstant();
        Instant now = today.atStartOfDay(PARIS).toInstant();   // bilan arrêté à minuit : 7 jours pleins après

        Restaurant restaurant = new Restaurant("bilan", "Bistrot du bilan");
        restaurant.startMeasure(measureStart, 7);
        restaurant.activate(measureEnd);
        restaurant = restaurants.save(restaurant);
        rules.save(new AlertRule(restaurant, AlertType.UNSERVED, 300));
        List<ZoneEvent> history = new ArrayList<>();
        Zone firstTable = null;
        for (int number = 1; number <= TABLES; number++) {
            Zone table = zones.save(new Zone(restaurant, "T" + number, ZoneType.TABLE));
            firstTable = firstTable == null ? table : firstTable;
            for (int back = 14; back >= 1; back--) {
                // Pendant la mesure, chaque client attend 2 minutes de plus ; ensuite, le rythme normal de la démo.
                history.addAll(DemoDataSeeder.serviceDay(table, number, today.minusDays(back), PARIS, now,
                        back > 7 ? 120 : 0));
            }
        }
        events.saveAll(history);
        // Pendant les alertes : 20 alertes, dont 2 signalées fausses par l'équipe.
        for (int i = 0; i < 20; i++) {
            Alert alert = new Alert(firstTable, AlertType.UNSERVED, "Table T1 : clients non servis",
                    measureEnd.plusSeconds(3600L * 24 * (i % 7) + 13 * 3600));
            if (i < 2) {
                alert.markFalseAlarm(alert.getCreatedAt().plusSeconds(30), FalseAlarmReason.EMPTY_TABLE, null);
            }
            alerts.save(alert);
        }

        PilotReportDto report = reports.report(restaurants.findByCode("bilan").orElseThrow(), now);
        PilotPeriodDto before = report.before();
        PilotPeriodDto after = report.after();

        assertThat(before.from()).isEqualTo(measureStart);
        assertThat(before.to()).isEqualTo(measureEnd);
        assertThat(after.from()).isEqualTo(measureEnd);
        assertThat(before.days()).isEqualTo(7.0);
        assertThat(after.days()).isEqualTo(7.0);
        for (PilotPeriodDto period : List.of(before, after)) {
            assertThat(period.waits()).isPositive();
            assertThat(period.waitsOverThreshold()).isBetween(0, period.waits());
            assertThat(period.medianWaitSeconds()).isPositive();
            assertThat(period.averageToClearSeconds()).isPositive();
            // Deux services par jour (déjeuner et dîner) sur 7 jours, avec 8 tables qui tournent plusieurs fois.
            assertThat(period.services()).isEqualTo(14);
            assertThat(period.seatings()).isGreaterThan(period.services() * TABLES);
            assertThat(period.seatingsPerService()).isGreaterThan(TABLES);
        }
        // Chaque client attendait 120 s de plus pendant la mesure.
        assertThat(before.averageWaitSeconds() - after.averageWaitSeconds()).isBetween(90, 150);
        assertThat(before.waitsOverThreshold()).isGreaterThan(after.waitsOverThreshold());
        assertThat(report.waitChange()).isNegative();

        assertThat(before.alerts()).isZero();
        assertThat(before.falseAlarmRate()).isNull();   // aucune alerte pendant la mesure
        assertThat(after.alerts()).isEqualTo(20);
        assertThat(after.falseAlarms()).isEqualTo(2);
        assertThat(after.falseAlarmRate()).isEqualTo(0.1);
        assertThat(report.thresholdSeconds()).isEqualTo(300);

        byte[] pdf = PilotReportPdf.render(report, PARIS);
        assertThat(new String(pdf, 0, 5, StandardCharsets.ISO_8859_1)).isEqualTo("%PDF-");
        assertThat(PilotReportPdf.headline(report)).startsWith("L'attente moyenne a baissé de");
    }

    @Test
    void withoutMeasureThereIsNothingToCompare() {
        Restaurant restaurant = restaurants.save(new Restaurant("sans-mesure", "Sans mesure"));
        PilotReportDto report = reports.report(restaurant, Instant.now());
        assertThat(report.before()).isNull();
        assertThat(report.after()).isNull();
        assertThat(report.waitChange()).isNull();
        assertThat(PilotReportPdf.headline(report)).contains("pas encore commencé");
        assertThat(PilotReportPdf.render(report, PARIS)).isNotEmpty();
    }

    @Test
    void medianAndAverage() {
        assertThat(PilotReportService.median(List.of(300L, 100L, 200L))).isEqualTo(200);
        assertThat(PilotReportService.median(List.of(100L, 200L, 300L, 400L))).isEqualTo(250);
        assertThat(PilotReportService.median(List.of())).isNull();
        assertThat(PilotReportService.average(List.of(100L, 201L))).isEqualTo(151);
    }

    @Test
    void figuresAreWrittenTheSameWayInTheTableAndTheConclusion() {
        assertThat(PilotReportPdf.duration(300)).isEqualTo("5 min");
        assertThat(PilotReportPdf.duration(431)).isEqualTo("7 min 11 s");
        assertThat(PilotReportPdf.duration(45)).isEqualTo("45 s");
        // -22,5 % : même arrondi dans le tableau (« -23 % ») et dans la phrase (« 23 % »).
        assertThat(PilotReportPdf.signed(-0.225)).isEqualTo("-23 %");
        assertThat(PilotReportPdf.percent(-0.225)).isEqualTo("23 %");
        assertThat(PilotReportPdf.signed(0.05)).isEqualTo("+5 %");
    }
}

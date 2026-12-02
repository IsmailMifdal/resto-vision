package com.restovision.pilot;

import com.restovision.alert.AlertJournalService;
import com.restovision.api.Dtos.DayDto;
import com.restovision.api.Dtos.PilotPeriodDto;
import com.restovision.api.Dtos.PilotReportDto;
import com.restovision.api.Dtos.SegmentDto;
import com.restovision.api.Dtos.TableTimelineDto;
import com.restovision.domain.Alert;
import com.restovision.domain.AlertRule;
import com.restovision.domain.AlertType;
import com.restovision.domain.Restaurant;
import com.restovision.domain.TableState;
import com.restovision.repo.AlertRepository;
import com.restovision.repo.AlertRuleRepository;
import com.restovision.stats.HistoryService;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Bilan d'un pilote : la période de mesure (« avant », sans alertes) comparée à la période en mode actif
 * (« après »). Les chiffres viennent de l'historique des tables (HistoryService) et du journal des alertes ;
 * ils sont par site et par table, jamais par salarié.
 */
@Service
public class PilotReportService {
    /** Seuil « client non servi » quand le restaurant n'a pas de règle : 5 minutes, le réglage de départ d'un pilote. */
    static final int DEFAULT_THRESHOLD_SECONDS = 300;
    /** Un service qui commence avant 16 h est un déjeuner, après un dîner. */
    static final int EVENING_FROM_HOUR = 16;

    private final HistoryService history;
    private final AlertRepository alerts;
    private final AlertRuleRepository rules;
    private final ZoneId timezone;

    public PilotReportService(HistoryService history, AlertRepository alerts, AlertRuleRepository rules,
                              @Value("${restovision.timezone:Europe/Paris}") String timezone) {
        this.history = history;
        this.alerts = alerts;
        this.rules = rules;
        this.timezone = ZoneId.of(timezone);
    }

    @Transactional(readOnly = true)
    public PilotReportDto report(Restaurant restaurant, Instant now) {
        int threshold = rules.findByRestaurantOrderByTypeAsc(restaurant).stream()
                .filter(rule -> rule.getType() == AlertType.UNSERVED).map(AlertRule::getThreshold)
                .findFirst().orElse(DEFAULT_THRESHOLD_SECONDS);
        PilotPeriodDto before = null;
        PilotPeriodDto after = null;
        Instant measureStart = restaurant.getMeasureStartedAt();
        Instant measureEnd = restaurant.getMeasureEndedAt();
        if (measureStart != null && measureStart.isBefore(now)) {
            Instant end = measureEnd != null ? measureEnd : earliest(now, restaurant.measureEndsAt());
            before = period(restaurant, measureStart, end, threshold);
            if (measureEnd != null && measureEnd.isBefore(now)) {
                after = period(restaurant, measureEnd, now, threshold);
            } else if (measureEnd == null && !restaurant.isMeasuring(now)) {
                after = period(restaurant, end, now, threshold);   // durée écoulée, pas encore basculé
            }
        }
        return new PilotReportDto(restaurant.getCode(), restaurant.getName(), restaurant.getMode(), threshold, now,
                before, after, change(before, after));
    }

    private static Instant earliest(Instant a, Instant b) {
        return b == null || a.isBefore(b) ? a : b;
    }

    private PilotPeriodDto period(Restaurant restaurant, Instant from, Instant to, int threshold) {
        List<DayDto> days = new ArrayList<>();
        LocalDate last = to.minusNanos(1).atZone(timezone).toLocalDate();
        for (LocalDate day = from.atZone(timezone).toLocalDate(); !day.isAfter(last); day = day.plusDays(1)) {
            days.add(history.day(restaurant, day));
        }
        return period(from, to, days, threshold, alerts.findCreatedBetween(restaurant, from, to), timezone);
    }

    /** Les indicateurs d'une période, à partir des journées de l'historique qui la couvrent. */
    static PilotPeriodDto period(Instant from, Instant to, List<DayDto> days, int threshold, List<Alert> periodAlerts,
                                 ZoneId timezone) {
        List<Long> waits = new ArrayList<>();
        List<Long> clears = new ArrayList<>();
        int seatings = 0;
        Set<String> services = new HashSet<>();
        for (DayDto day : days) {
            for (TableTimelineDto table : day.tables()) {
                List<SegmentDto> segments = table.segments();
                for (int i = 0; i < segments.size(); i++) {
                    SegmentDto segment = segments.get(i);
                    if (segment.start().isBefore(from) || !segment.start().isBefore(to)) {
                        continue;
                    }
                    SegmentDto previous = i > 0 ? segments.get(i - 1) : null;
                    SegmentDto next = i + 1 < segments.size() ? segments.get(i + 1) : null;
                    boolean continues = previous != null && busy(previous) && previous.end().equals(segment.start());
                    // Une arrivée de clients ; une table déjà occupée à minuit n'en est pas une.
                    if (busy(segment) && !continues && !segment.start().equals(day.from())) {
                        seatings++;
                        services.add(serviceOf(segment.start(), timezone));
                    }
                    long seconds = Duration.between(segment.start(), segment.end()).getSeconds();
                    if (segment.state() == TableState.WAITING && next != null && next.state() == TableState.SERVED
                            && next.start().equals(segment.end())) {
                        waits.add(seconds);
                    } else if (segment.state() == TableState.TO_CLEAR && segment.end().isBefore(day.to())) {
                        clears.add(seconds);
                    }
                }
            }
        }
        int falseAlarms = (int) periodAlerts.stream().filter(Alert::isFalseAlarm).count();
        return new PilotPeriodDto(from, to, Math.round(Duration.between(from, to).toMinutes() / 144.0) / 10.0,
                waits.size(), average(waits), median(waits),
                (int) waits.stream().filter(seconds -> seconds >= threshold).count(), average(clears),
                seatings, services.size(),
                services.isEmpty() ? null : Math.round(seatings * 10.0 / services.size()) / 10.0,
                periodAlerts.size(), falseAlarms, AlertJournalService.falseAlarmRate(periodAlerts.size(), falseAlarms));
    }

    private static boolean busy(SegmentDto segment) {
        return segment.state() == TableState.WAITING || segment.state() == TableState.SERVED;
    }

    /** « 2027-01-12 midi » ou « 2027-01-12 soir ». */
    private static String serviceOf(Instant at, ZoneId timezone) {
        var local = at.atZone(timezone);
        return local.toLocalDate() + (local.getHour() < EVENING_FROM_HOUR ? " midi" : " soir");
    }

    static Integer average(List<Long> seconds) {
        return seconds.isEmpty() ? null
                : (int) Math.round(seconds.stream().mapToLong(Long::longValue).average().orElse(0));
    }

    static Integer median(List<Long> seconds) {
        if (seconds.isEmpty()) {
            return null;
        }
        List<Long> sorted = seconds.stream().sorted().toList();
        int middle = sorted.size() / 2;
        return sorted.size() % 2 == 1 ? sorted.get(middle).intValue()
                : (int) Math.round((sorted.get(middle - 1) + sorted.get(middle)) / 2.0);
    }

    /** Évolution de l'attente moyenne entre avant et après : −0,25 pour 25 % de moins. */
    static Double change(PilotPeriodDto before, PilotPeriodDto after) {
        if (before == null || after == null || before.averageWaitSeconds() == null
                || after.averageWaitSeconds() == null || before.averageWaitSeconds() == 0) {
            return null;
        }
        return Math.round((after.averageWaitSeconds() - before.averageWaitSeconds()) * 1000.0
                / before.averageWaitSeconds()) / 1000.0;
    }
}

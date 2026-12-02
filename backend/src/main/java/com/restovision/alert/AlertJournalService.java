package com.restovision.alert;

import com.restovision.api.Dtos.AlertDto;
import com.restovision.api.Dtos.JournalDto;
import com.restovision.api.Dtos.JournalEntryDto;
import com.restovision.domain.Alert;
import com.restovision.domain.AppUser;
import com.restovision.domain.FalseAlarmReason;
import com.restovision.domain.Restaurant;
import com.restovision.live.LiveNotifier;
import com.restovision.repo.AlertRepository;
import com.restovision.repo.AppUserRepository;
import com.restovision.repo.RestaurantRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Fausses alertes signalées par l'équipe et journal des alertes d'un site. */
@Service
public class AlertJournalService {
    /** Au plus trois mois d'un coup : le journal se lit par période. */
    static final int MAX_DAYS = 92;

    private final RestaurantRepository restaurants;
    private final AlertRepository alerts;
    private final AppUserRepository users;
    private final LiveNotifier notifier;
    private final ZoneId zoneId;

    public AlertJournalService(RestaurantRepository restaurants, AlertRepository alerts, AppUserRepository users,
                               LiveNotifier notifier, @Value("${restovision.timezone:Europe/Paris}") String timezone) {
        this.restaurants = restaurants;
        this.alerts = alerts;
        this.users = users;
        this.notifier = notifier;
        this.zoneId = ZoneId.of(timezone);
    }

    /** Taux de fausses alertes : fausses / total, entre 0 et 1 ; null quand il n'y a aucune alerte. */
    public static Double falseAlarmRate(int total, int falseAlarms) {
        if (total <= 0) {
            return null;
        }
        return Math.min(1.0, Math.max(0, falseAlarms) / (double) total);
    }

    /** Le taux sur une liste d'alertes. */
    public static Double falseAlarmRate(List<Alert> list) {
        return falseAlarmRate(list.size(), (int) list.stream().filter(Alert::isFalseAlarm).count());
    }

    /** Signale une fausse alerte du restaurant, depuis le compte `email`. */
    @Transactional
    public AlertDto markFalseAlarm(String restaurantCode, UUID alertId, FalseAlarmReason reason, String email,
                                  Instant now) {
        Alert alert = alerts.findById(alertId)
                .filter(a -> a.getZone().getRestaurant().getCode().equals(restaurantCode))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alerte introuvable"));
        AppUser user = email == null ? null : users.findByEmail(email).orElse(null);
        alert.markFalseAlarm(now, reason, user);
        AlertDto dto = AlertDto.of(alert);
        notifier.alert(restaurantCode, dto);
        return dto;
    }

    /**
     * Journal du jour `from` au jour `to` inclus, en heure du restaurant. `withReporter` : montrer le compte qui a
     * signalé chaque fausse alerte (gérant seulement).
     */
    @Transactional(readOnly = true)
    public JournalDto journal(String restaurantCode, LocalDate from, LocalDate to, boolean withReporter) {
        Restaurant restaurant = restaurants.findByCode(restaurantCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurant introuvable"));
        if (to.isBefore(from)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fin de la période est avant son début.");
        }
        if (from.plusDays(MAX_DAYS).isBefore(to)) {
            from = to.minusDays(MAX_DAYS);
        }
        List<Alert> list = alerts.findCreatedBetween(restaurant, from.atStartOfDay(zoneId).toInstant(),
                to.plusDays(1).atStartOfDay(zoneId).toInstant());
        List<JournalEntryDto> entries = list.stream().map(a -> new JournalEntryDto(a.getId(), a.getType(),
                a.getZone().getCode(), a.getMessage(), a.getCreatedAt(), a.getAcknowledgedAt(), a.getResolvedAt(),
                a.getFalseAlarmAt(), a.getFalseAlarmReason(),
                withReporter && a.getFalseAlarmBy() != null ? a.getFalseAlarmBy().getEmail() : null)).toList();
        int falseAlarms = (int) list.stream().filter(Alert::isFalseAlarm).count();
        return new JournalDto(from, to, list.size(), falseAlarms, falseAlarmRate(list.size(), falseAlarms), entries);
    }
}

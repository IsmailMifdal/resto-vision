package com.restovision.api;

import com.restovision.edge.EdgeBox;
import com.restovision.report.DailyReport;
import java.time.LocalDate;
import java.util.List;
import com.restovision.domain.Alert;
import com.restovision.domain.AlertRule;
import com.restovision.domain.AlertType;
import com.restovision.domain.FalseAlarmReason;
import com.restovision.domain.Restaurant;
import com.restovision.domain.ServiceMode;
import com.restovision.domain.TableState;
import com.restovision.domain.Zone;
import com.restovision.domain.ZoneType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

/** Objets échangés avec l'application web. Les entités JPA ne sortent jamais de l'API. */
public final class Dtos {
    private Dtos() {}

    public record ZoneDto(String code, ZoneType type, TableState state, Instant stateSince,
                          int persons, int dishes, Integer estimatedWaitSeconds, List<List<Double>> polygon,
                          Boolean blocked, Integer obstacles) {
        public static ZoneDto of(Zone z) {
            return new ZoneDto(z.getCode(), z.getType(), z.getState(), z.getStateSince(),
                    z.getPersons(), z.getDishes(), z.getEstimatedWaitSeconds(), z.getPolygon(),
                    z.getType() == ZoneType.EXIT ? z.isBlocked() : null, z.getObstacles());
        }
    }

    public record AlertDto(UUID id, AlertType type, String zoneCode, String message,
                           Instant createdAt, Instant acknowledgedAt, Instant resolvedAt,
                           Instant falseAlarmAt, FalseAlarmReason falseAlarmReason) {
        public static AlertDto of(Alert a) {
            return new AlertDto(a.getId(), a.getType(), a.getZone().getCode(), a.getMessage(),
                    a.getCreatedAt(), a.getAcknowledgedAt(), a.getResolvedAt(),
                    a.getFalseAlarmAt(), a.getFalseAlarmReason());
        }
    }

    /** Signalement d'une fausse alerte ; le motif est facultatif. */
    public record FalseAlarmRequest(FalseAlarmReason reason) {}

    /**
     * Une alerte du journal du site. `reportedBy` : compte qui a signalé la fausse alerte, seulement pour le gérant
     * (null pour l'équipe), et jamais repris dans un rapport ou un export.
     */
    public record JournalEntryDto(UUID id, AlertType type, String zoneCode, String message, Instant createdAt,
                                  Instant acknowledgedAt, Instant resolvedAt, Instant falseAlarmAt,
                                  FalseAlarmReason falseAlarmReason, String reportedBy) {}

    /**
     * Journal des alertes d'un site, du jour `from` au jour `to` inclus. `falseAlarmRate` : fausses / total,
     * entre 0 et 1, null sans alerte sur la période.
     */
    public record JournalDto(LocalDate from, LocalDate to, int total, int falseAlarms, Double falseAlarmRate,
                             List<JournalEntryDto> entries) {}

    public record AlertRuleDto(UUID id, AlertType type, int threshold, boolean enabled) {
        public static AlertRuleDto of(AlertRule r) {
            return new AlertRuleDto(r.getId(), r.getType(), r.getThreshold(), r.isEnabled());
        }
    }

    public record AlertRuleUpdate(@Min(1) int threshold, boolean enabled) {}

    public record StatsDto(int tablesTotal, int tablesOccupied, int tablesToClear, double occupancyRate,
                           Integer averageWaitSeconds, int seatingsToday, int queuePersons, int queueWaitSeconds) {}

    /** Un état tenu par une table, de `start` à `end`. Les périodes « libre » ne sont pas listées. */
    public record SegmentDto(TableState state, Instant start, Instant end) {}

    public record TableTimelineDto(String code, List<SegmentDto> segments) {}

    /** Une heure de service. `hour` est l'heure locale du restaurant (12 = de 12 h à 13 h). */
    public record HourDto(int hour, double occupancyRate, Integer averageWaitSeconds, int seatings) {}

    /** Une journée de service. `from` est minuit, heure du restaurant ; `to` s'arrête à maintenant pour aujourd'hui. */
    public record DayDto(LocalDate date, Instant from, Instant to, int tablesTotal, List<TableTimelineDto> tables,
                         List<HourDto> hours, Integer averageWaitSeconds, Integer longestWaitSeconds,
                         String longestWaitTable, Instant longestWaitAt, int seatings,
                         Integer averageToClearSeconds, double peakOccupancyRate) {}

    public record DaySummaryDto(LocalDate date, Integer averageWaitSeconds, Integer longestWaitSeconds, int seatings,
                                double peakOccupancyRate, Integer averageToClearSeconds) {}

    /** Le rapport d'une journée. `partial` : journée en cours. `aiAvailable` : une clé d'API est configurée. */
    public record ReportDto(LocalDate date, String text, DailyReport.Source source, Instant generatedAt,
                            boolean partial, boolean aiAvailable) {}

    /** Le rapport et ce qu'on peut en faire depuis l'écran. */
    public record ReportViewDto(ReportDto report, boolean mailAvailable) {}

    public record ForecastHourDto(int hour, double expectedSeatings, double expectedOccupancyRate) {}

    /** Affluence attendue un jour à venir. `basedOnDays` : jours d'historique utilisés, dont `sameWeekdayDays` du même jour de la semaine. */
    public record ForecastDto(LocalDate date, int basedOnDays, int sameWeekdayDays, List<ForecastHourDto> hours,
                              Integer peakHour, int expectedSeatings, WeatherDto weather, int similarWeatherDays) {}

    /** Météo attendue le jour visé ; null quand la position du restaurant n'est pas connue ou la météo indisponible. */
    public record WeatherDto(double maxTemperature, double precipitation, boolean rainy) {
        public static WeatherDto of(com.restovision.forecast.DayWeather weather) {
            return weather == null ? null
                    : new WeatherDto(weather.maxTemperature(), weather.precipitation(), weather.rainy());
        }
    }

    /**
     * Réglages du restaurant visibles par l'application. `mode` : MESURE pendant la période sans alertes d'un
     * pilote ; `measureEndsAt` : passage prévu en mode actif (nul hors mesure) ; `measureStartedAt` et
     * `measureEndedAt` : la dernière période de mesure.
     */
    public record RestaurantDto(String code, String name, Double latitude, Double longitude, ServiceMode mode,
                                Instant modeSince, int measureDays, Instant measureEndsAt,
                                Instant measureStartedAt, Instant measureEndedAt, String serviceHours) {
        public static RestaurantDto of(Restaurant r) {
            return new RestaurantDto(r.getCode(), r.getName(), r.getLatitude(), r.getLongitude(), r.getMode(),
                    r.getModeSince(), r.getMeasureDays(), r.measureEndsAt(), r.getMeasureStartedAt(),
                    r.getMeasureEndedAt(), r.getServiceHours());
        }
    }

    /** Heures de service : « 11:30-14:30,19:00-22:30 ». */
    public record ServiceHoursUpdate(@NotBlank @jakarta.validation.constraints.Size(max = 100) String serviceHours) {}

    /**
     * Indicateurs d'une période du pilote, du `from` au `to`. Durées en secondes, null quand rien n'a été mesuré.
     * `waits` : attentes « client non servi » terminées ; `waitsOverThreshold` : celles qui ont atteint le seuil
     * d'alerte ; `seatingsPerService` : tables tournées par service (déjeuner ou dîner où des clients sont venus) ;
     * `falseAlarmRate` : fausses / total, entre 0 et 1, null sans alerte (toujours le cas pendant la mesure).
     */
    public record PilotPeriodDto(Instant from, Instant to, double days, int waits, Integer averageWaitSeconds,
                                 Integer medianWaitSeconds, int waitsOverThreshold, Integer averageToClearSeconds,
                                 int seatings, int services, Double seatingsPerService, int alerts, int falseAlarms,
                                 Double falseAlarmRate) {}

    /**
     * Bilan avant/après d'un pilote : `before` est la période de mesure (sans alertes), `after` la période en mode
     * actif ; l'une ou l'autre est nulle tant qu'elle n'a pas commencé. `waitChange` : évolution de l'attente
     * moyenne (−0,25 = 25 % de moins), null sans les deux mesures. Aucun nom de salarié, aucune image.
     */
    public record PilotReportDto(String restaurantCode, String restaurantName, ServiceMode mode,
                                 int thresholdSeconds, Instant generatedAt, PilotPeriodDto before,
                                 PilotPeriodDto after, Double waitChange) {}

    /** Changement de mode. `measureDays` : durée d'une nouvelle mesure, 7 jours si absent. */
    public record ModeUpdate(@NotNull ServiceMode mode, @Min(1) @Max(60) Integer measureDays) {}

    public record LocationUpdate(@jakarta.validation.constraints.DecimalMin("-90") @jakarta.validation.constraints.DecimalMax("90") Double latitude,
                                 @jakarta.validation.constraints.DecimalMin("-180") @jakarta.validation.constraints.DecimalMax("180") Double longitude) {}

    /** État d'un boîtier. `fps` : images analysées par seconde sur la dernière demi-minute. */
    /** `latestVersion` : dernière version publiée pour les boîtiers ; `updateError` : dernier échec de mise à jour. */
    public record BoxDto(String boxId, String source, String version, Double fps, int buffered, long uptimeSeconds,
                         Instant lastSeen, boolean online, String latestVersion, String updateError) {
        public static BoxDto of(EdgeBox box, String latestVersion) {
            return new BoxDto(box.getBoxId(), box.getSource(), box.getVersion(), box.getFps(), box.getBuffered(),
                    box.getUptimeSeconds(), box.getLastSeen(), box.isOnline(), latestVersion, box.getUpdateError());
        }
    }

    /** Une table quittée avec de la nourriture encore visible. */
    public record PlateReturnDto(String table, Instant at, int servedFood, int leftFood) {}

    /**
     * Retours en cuisine d'une journée. `meals` : repas observés (tables quittées après service) ;
     * `leftoverShare` : part de ces repas qui ont laissé de la nourriture, en pour cent, null sans repas observé.
     */
    public record WasteDayDto(LocalDate date, Instant from, int meals, int withLeftovers, Integer leftoverShare,
                              Integer previousWeekShare, List<PlateReturnDto> leftovers) {}

    /** Un restaurant du groupe sur la période. Durées en secondes ; null quand rien n'a été mesuré. */
    public record SiteDto(String code, String name, boolean mine, int seatings, Integer averageWaitSeconds,
                          Integer longestWaitSeconds, Integer averageToClearSeconds, double peakOccupancyRate,
                          Integer leftoverShare, int boxesOnline, int boxesTotal) {}

    /** Comparaison des restaurants d'un groupe, du jour `from` au jour `to` inclus (journées terminées). */
    public record GroupDto(String groupCode, int days, LocalDate from, LocalDate to, List<SiteDto> sites) {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}

    /** `mustChangePassword` : le mot de passe est provisoire ; `token` est alors nul tant qu'il n'est pas remplacé. */
    public record LoginResponse(String token, String restaurantCode, String restaurantName, String role,
                                boolean mustChangePassword) {}

    /** Remplace le mot de passe d'un compte, en prouvant qu'on connaît l'actuel. */
    public record PasswordChange(@NotBlank @Email String email, @NotBlank String currentPassword,
                                 @NotBlank String newPassword) {}
}

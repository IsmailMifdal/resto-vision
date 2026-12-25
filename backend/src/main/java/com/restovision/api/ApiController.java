package com.restovision.api;

import com.restovision.api.Dtos.GroupDto;
import com.restovision.multisite.GroupComparisonService;
import com.restovision.report.ReportMailer;
import java.util.Map;
import com.restovision.FeatureFlags;
import com.restovision.alert.AlertJournalService;
import com.restovision.api.Dtos.PilotReportDto;
import com.restovision.pilot.PilotReportPdf;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import com.restovision.api.Dtos.FalseAlarmRequest;
import com.restovision.api.Dtos.JournalDto;
import java.time.Instant;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import com.restovision.api.Dtos.LocationUpdate;
import com.restovision.api.Dtos.ModeUpdate;
import com.restovision.api.Dtos.ServiceHoursUpdate;
import com.restovision.api.Dtos.RestaurantDto;
import com.restovision.api.Dtos.WasteDayDto;
import com.restovision.waste.WasteService;
import com.restovision.api.Dtos.BoxDto;
import com.restovision.edge.BoxService;
import com.restovision.api.Dtos.ForecastDto;
import com.restovision.api.Dtos.ReportDto;
import com.restovision.api.Dtos.DayDto;
import com.restovision.api.Dtos.DaySummaryDto;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;
import com.restovision.api.Dtos.AlertDto;
import com.restovision.api.Dtos.AlertRuleDto;
import com.restovision.api.Dtos.AlertRuleUpdate;
import com.restovision.api.Dtos.LoginRequest;
import com.restovision.api.Dtos.LoginResponse;
import com.restovision.api.Dtos.PasswordChange;
import com.restovision.api.Dtos.StatsDto;
import com.restovision.api.Dtos.ZoneDto;
import com.restovision.security.AuthService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API de la V1. Le restaurant vient toujours du jeton, jamais de l'URL. */
@RestController
@RequestMapping("/api")
public class ApiController {
    private final AuthService auth;
    private final RestaurantQueryService queries;
    private final BoxService boxes;
    private final WasteService waste;
    private final ReportMailer mailer;
    private final GroupComparisonService group;
    private final AlertJournalService journal;
    private final FeatureFlags features;
    private final ZoneId journalZone;
    private final boolean demo;

    public ApiController(AuthService auth, RestaurantQueryService queries, BoxService boxes, WasteService waste,
                         ReportMailer mailer, GroupComparisonService group, AlertJournalService journal,
                         FeatureFlags features,
                         @Value("${restovision.timezone:Europe/Paris}") String timezone,
                         @Value("${restovision.demo.enabled:false}") boolean demo) {
        this.demo = demo;
        this.journal = journal;
        this.features = features;
        this.journalZone = ZoneId.of(timezone);
        this.mailer = mailer;
        this.group = group;
        this.boxes = boxes;
        this.waste = waste;
        this.auth = auth;
        this.queries = queries;
    }

    private static String restaurantOf(Jwt jwt) {
        return jwt.getClaimAsString("restaurant");
    }

    @PostMapping("/auth/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return auth.login(request.email(), request.password());
    }

    /** Remplace un mot de passe, provisoire ou non, et ouvre la session. */
    @PostMapping("/auth/password")
    public LoginResponse changePassword(@Valid @RequestBody PasswordChange request) {
        return auth.changePassword(request.email(), request.currentPassword(), request.newPassword());
    }

    /** Pour la page de connexion : le compte de démonstration n'est proposé que s'il existe. */
    @GetMapping("/auth/options")
    public Map<String, Boolean> loginOptions() {
        return Map.of("demo", demo);
    }

    /** Les fonctions activées, pour masquer les écrans hors offre pilote. */
    @GetMapping("/features")
    public Map<String, Boolean> features() {
        return features.asMap();
    }

    @GetMapping("/zones")
    public List<ZoneDto> zones(@AuthenticationPrincipal Jwt jwt) {
        return queries.zones(restaurantOf(jwt));
    }

    @GetMapping("/alerts")
    public List<AlertDto> alerts(@AuthenticationPrincipal Jwt jwt) {
        return queries.openAlerts(restaurantOf(jwt));
    }

    @PostMapping("/alerts/{id}/ack")
    public AlertDto acknowledge(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return queries.acknowledge(restaurantOf(jwt), id);
    }

    /** Signale une fausse alerte, avec un motif facultatif. Ouvert à toute l'équipe. */
    @PostMapping("/alerts/{id}/false-alarm")
    public AlertDto falseAlarm(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                               @RequestBody(required = false) FalseAlarmRequest request) {
        return journal.markFalseAlarm(restaurantOf(jwt), id, request == null ? null : request.reason(),
                jwt.getSubject(), Instant.now());
    }

    /** Journal des alertes du site sur une période (7 derniers jours par défaut). */
    @GetMapping("/alerts/journal")
    public JournalDto alertJournal(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate end = to == null ? LocalDate.now(journalZone) : to;
        boolean manager = !"STAFF".equals(jwt.getClaimAsString("role"));
        return journal.journal(restaurantOf(jwt), from == null ? end.minusDays(6) : from, end, manager);
    }

    @GetMapping("/alert-rules")
    public List<AlertRuleDto> rules(@AuthenticationPrincipal Jwt jwt) {
        return queries.rules(restaurantOf(jwt));
    }

    @PutMapping("/alert-rules/{id}")
    public AlertRuleDto updateRule(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                   @Valid @RequestBody AlertRuleUpdate update) {
        return queries.updateRule(restaurantOf(jwt), id, update);
    }

    /** Une journée de service table par table. Sans date : aujourd'hui. */
    @GetMapping("/stats/day")
    public DayDto day(@AuthenticationPrincipal Jwt jwt,
                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return queries.day(restaurantOf(jwt), date);
    }

    /** Résumé des derniers jours, du plus ancien au plus récent. */
    @GetMapping("/stats/days")
    public List<DaySummaryDto> days(@AuthenticationPrincipal Jwt jwt, @RequestParam(defaultValue = "7") int count) {
        return queries.lastDays(restaurantOf(jwt), count);
    }

    /** Le rapport du jour en phrases. Sans date : aujourd'hui. */
    @GetMapping("/reports/daily")
    public ReportDto dailyReport(@AuthenticationPrincipal Jwt jwt,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return queries.dailyReport(restaurantOf(jwt), date, false);
    }

    /** Faire rédiger à nouveau le rapport d'un jour. Réservé au gérant. */
    @PostMapping("/reports/daily")
    public ReportDto rewriteDailyReport(@AuthenticationPrincipal Jwt jwt,
                                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return queries.dailyReport(restaurantOf(jwt), date, true);
    }

    @GetMapping("/restaurant")
    public RestaurantDto restaurant(@AuthenticationPrincipal Jwt jwt) {
        return queries.restaurantSettings(restaurantOf(jwt));
    }

    /** Position du restaurant, pour la météo de la prévision. Réservé au gérant. */
    @PutMapping("/restaurant/location")
    public RestaurantDto updateLocation(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody LocationUpdate update) {
        return queries.updateLocation(restaurantOf(jwt), update);
    }

    /** Mode du pilote : MESURE (aucune alerte envoyée) ou ACTIF. Réservé au gérant. */
    @PutMapping("/restaurant/mode")
    public RestaurantDto updateMode(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ModeUpdate update) {
        return queries.updateMode(restaurantOf(jwt), update);
    }

    /** Heures de service du restaurant (« 11:30-14:30,19:00-22:30 »). Réservé au gérant. */
    @PutMapping("/restaurant/service-hours")
    public RestaurantDto updateServiceHours(@AuthenticationPrincipal Jwt jwt,
                                            @Valid @RequestBody ServiceHoursUpdate update) {
        return queries.updateServiceHours(restaurantOf(jwt), update);
    }

    /** Bilan avant/après du pilote : la période de mesure comparée à la période en mode actif. Réservé au gérant. */
    @GetMapping("/pilot/report")
    public PilotReportDto pilotReport(@AuthenticationPrincipal Jwt jwt) {
        return queries.pilotReport(restaurantOf(jwt));
    }

    /** Le même bilan sur une page PDF, à remettre au client. */
    @GetMapping(value = "/pilot/report.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pilotReportPdf(@AuthenticationPrincipal Jwt jwt) {
        PilotReportDto report = queries.pilotReport(restaurantOf(jwt));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("bilan-pilote-" + report.restaurantCode() + ".pdf").build().toString())
                .body(PilotReportPdf.render(report, journalZone));
    }

    /** Affluence attendue heure par heure. Sans date : demain. */
    @GetMapping("/forecast")
    public ForecastDto forecast(@AuthenticationPrincipal Jwt jwt,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return queries.forecast(restaurantOf(jwt), date);
    }

    /** Ce qui est revenu en cuisine un jour donné. Sans date : aujourd'hui. */
    @GetMapping("/waste")
    public WasteDayDto waste(@AuthenticationPrincipal Jwt jwt,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (!features.waste()) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,
                    "Restes non inclus dans l'offre");
        }
        return waste.day(restaurantOf(jwt), date);
    }

    /** Les boîtiers du restaurant et leur dernier signal de vie. */
    @GetMapping("/boxes")
    public List<BoxDto> boxes(@AuthenticationPrincipal Jwt jwt) {
        return boxes.list(restaurantOf(jwt));
    }

    /** Les restaurants du groupe côte à côte. Réservé au responsable de groupe (ADMIN). */
    @GetMapping("/group")
    public GroupDto group(@AuthenticationPrincipal Jwt jwt, @RequestParam(defaultValue = "7") int days) {
        return group.compare(restaurantOf(jwt), days);
    }

    /** Les envois possibles depuis l'application. */
    @GetMapping("/mail")
    public Map<String, Boolean> mail() {
        return Map.of("available", mailer.isConfigured());
    }

    /** Envoie par e-mail le rapport d'un jour terminé aux gérants. Réservé au gérant. */
    @PostMapping("/reports/daily/send")
    public Map<String, List<String>> sendDailyReport(@AuthenticationPrincipal Jwt jwt,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Map.of("sentTo", mailer.send(restaurantOf(jwt), date));
    }

    @GetMapping("/stats/today")
    public StatsDto stats(@AuthenticationPrincipal Jwt jwt) {
        return queries.statsToday(restaurantOf(jwt));
    }
}

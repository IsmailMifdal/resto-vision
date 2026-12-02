package com.restovision.ops;

import jakarta.persistence.EntityManager;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Durées de conservation (docs/CONFORMITE.md, section 3). Chaque nuit :
 * - l'historique des tables, de la file, des retours en cuisine, les alertes et les rapports du jour de plus de
 *   `retention.days` jours (13 mois par défaut, de quoi comparer une saison à l'année précédente) sont effacés ;
 * - le compte qui a signalé une fausse alerte est détaché de l'alerte au bout de `retention.reporter-days` jours
 *   (90 par défaut) : l'alerte et son motif restent dans le journal, sans plus personne derrière.
 */
@Service
public class RetentionService {
    private static final Logger log = LoggerFactory.getLogger(RetentionService.class);

    private final EntityManager entities;
    private final int days;
    private final int reporterDays;
    private final ZoneId timezone;

    public RetentionService(EntityManager entities, @Value("${restovision.retention.days:400}") int days,
                            @Value("${restovision.retention.reporter-days:90}") int reporterDays,
                            @Value("${restovision.timezone:Europe/Paris}") String timezone) {
        this.entities = entities;
        this.days = Math.max(30, days);
        this.reporterDays = Math.max(1, reporterDays);
        this.timezone = ZoneId.of(timezone);
    }

    public int days() { return days; }
    public int reporterDays() { return reporterDays; }

    @Scheduled(cron = "${restovision.retention.cron:0 30 3 * * *}", zone = "${restovision.timezone:Europe/Paris}")
    @Transactional
    public void purge() {
        purge(Instant.now());
    }

    /** Efface ce qui a dépassé sa durée de conservation à `now`. Renvoie le nombre de lignes effacées ou détachées. */
    @Transactional
    public int purge(Instant now) {
        Instant cutoff = now.minus(Duration.ofDays(days));
        LocalDate cutoffDay = cutoff.atZone(timezone).toLocalDate();
        int reporters = entities.createQuery("update Alert a set a.falseAlarmBy = null "
                        + "where a.falseAlarmBy is not null and a.falseAlarmAt < :before")
                .setParameter("before", now.minus(Duration.ofDays(reporterDays))).executeUpdate();
        int alerts = entities.createQuery("delete from Alert a where a.createdAt < :before")
                .setParameter("before", cutoff).executeUpdate();
        int events = entities.createQuery("delete from ZoneEvent e where e.occurredAt < :before")
                .setParameter("before", cutoff).executeUpdate();
        int plates = entities.createQuery("delete from PlateReturn p where p.occurredAt < :before")
                .setParameter("before", cutoff).executeUpdate();
        int reports = entities.createQuery("delete from DailyReport r where r.reportDate < :before")
                .setParameter("before", cutoffDay).executeUpdate();
        int total = reporters + alerts + events + plates + reports;
        if (total > 0) {
            log.info("Conservation : {} événements, {} alertes, {} retours, {} rapports effacés ; "
                    + "{} signalements détachés de leur compte", events, alerts, plates, reports, reporters);
        }
        return total;
    }
}

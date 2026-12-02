package com.restovision.edge;

import com.restovision.domain.Restaurant;
import com.restovision.ops.OpsChannel;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Alerte « boîtier hors ligne » envoyée à l'éditeur (routine D de founder/ops.md). Un boîtier hors ligne depuis
 * plus de 5 minutes pendant les heures de service du restaurant déclenche une notification ; son retour en
 * déclenche une seconde. Rien d'autre : pas de relance, et rien en dehors des heures de service.
 */
@Service
public class BoxOutageNotifier {
    private static final Logger log = LoggerFactory.getLogger(BoxOutageNotifier.class);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final EdgeBoxRepository boxes;
    private final List<OpsChannel> channels;
    private final long noticeAfterSeconds;
    private final ZoneId timezone;

    public BoxOutageNotifier(EdgeBoxRepository boxes, List<OpsChannel> channels,
                             @Value("${restovision.ops.offline-notice-after-seconds:300}") long noticeAfterSeconds,
                             @Value("${restovision.timezone:Europe/Paris}") String timezone) {
        this.boxes = boxes;
        this.channels = channels;
        this.noticeAfterSeconds = noticeAfterSeconds;
        this.timezone = ZoneId.of(timezone);
    }

    @Scheduled(fixedDelayString = "${restovision.ops.check-interval-ms:60000}")
    @Transactional
    public void check() {
        check(Instant.now());
    }

    /** Signale les coupures de plus de 5 minutes en cours pendant le service, une seule fois chacune. */
    @Transactional
    public void check(Instant now) {
        for (EdgeBox box : boxes.findByOnlineFalseAndOfflineNoticeAtIsNullAndLastSeenBefore(
                now.minusSeconds(noticeAfterSeconds))) {
            Restaurant restaurant = box.getRestaurant();
            if (!restaurant.inService(now.atZone(timezone).toLocalTime())) {
                continue;   // salle fermée : on le dira s'il est encore coupé au début du service
            }
            box.setOfflineNoticeAt(now);
            send("Boîtier hors ligne : " + restaurant.getName(),
                    "Le boîtier " + box.getBoxId() + " de " + restaurant.getName() + " (" + restaurant.getCode()
                            + ") n'envoie plus de signal depuis " + TIME.format(box.getLastSeen().atZone(timezone))
                            + ", pendant le service.\nÀ faire : appeler le site (prise, réseau, redémarrage), "
                            + "puis remplacer le boîtier sous 48 h s'il ne repart pas.");
        }
    }

    /** Appelé quand un boîtier redonne signe de vie : si sa coupure avait été signalée, on signale son retour. */
    void backOnline(EdgeBox box, Instant lastSeenBefore, Instant now) {
        if (box.getOfflineNoticeAt() == null) {
            return;
        }
        box.setOfflineNoticeAt(null);
        Restaurant restaurant = box.getRestaurant();
        long minutes = Duration.between(lastSeenBefore, now).toMinutes();
        send("Boîtier de nouveau en ligne : " + restaurant.getName(),
                "Le boîtier " + box.getBoxId() + " de " + restaurant.getName() + " (" + restaurant.getCode()
                        + ") envoie de nouveau son signal depuis " + TIME.format(now.atZone(timezone))
                        + ", après " + minutes + " min de coupure.");
    }

    private void send(String subject, String text) {
        log.warn("{} — {}", subject, text);
        for (OpsChannel channel : channels) {
            if (!channel.isConfigured()) {
                continue;
            }
            try {
                channel.send(subject, text);
            } catch (RuntimeException e) {
                log.warn("Notification « {} » non envoyée par {} : {}", subject, channel.getClass().getSimpleName(),
                        e.getMessage());
            }
        }
    }
}

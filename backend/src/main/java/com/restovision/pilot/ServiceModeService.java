package com.restovision.pilot;

import com.restovision.api.Dtos.RestaurantDto;
import com.restovision.domain.Restaurant;
import com.restovision.domain.ServiceMode;
import com.restovision.live.LiveNotifier;
import com.restovision.repo.RestaurantRepository;
import java.time.Instant;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Mode « mesure » d'un pilote. Pendant la mesure, les tables et la file sont enregistrées normalement mais
 * l'équipe ne reçoit aucune alerte : c'est la période « avant » du bilan. Le passage en mode actif se fait
 * à la main dans les Réglages, ou tout seul à la fin de la durée prévue.
 */
@Service
public class ServiceModeService {
    public static final int MAX_MEASURE_DAYS = 60;

    private final RestaurantRepository restaurants;
    private final LiveNotifier notifier;

    public ServiceModeService(RestaurantRepository restaurants, LiveNotifier notifier) {
        this.restaurants = restaurants;
        this.notifier = notifier;
    }

    /** Change le mode d'un restaurant. MESURE commence une nouvelle mesure de `measureDays` jours. */
    @Transactional
    public RestaurantDto change(Restaurant restaurant, ServiceMode mode, Integer measureDays, Instant now) {
        if (mode == ServiceMode.MESURE) {
            int days = measureDays == null ? Restaurant.DEFAULT_MEASURE_DAYS : measureDays;
            restaurant.startMeasure(now, Math.max(1, Math.min(MAX_MEASURE_DAYS, days)));
        } else if (restaurant.getMode() != ServiceMode.ACTIF) {
            restaurant.activate(now);
        }
        RestaurantDto dto = RestaurantDto.of(restaurant);
        notifier.restaurant(restaurant.getCode(), dto);
        return dto;
    }

    /** Toutes les minutes : les mesures arrivées à leur terme passent en mode actif, à la date prévue. */
    @Scheduled(fixedDelayString = "${restovision.mode.check-interval-ms:60000}")
    @Transactional
    public void activateDue() {
        activateDue(Instant.now());
    }

    @Transactional
    public void activateDue(Instant now) {
        for (Restaurant restaurant : restaurants.findByMode(ServiceMode.MESURE)) {
            if (!restaurant.isMeasuring(now)) {
                restaurant.activate(restaurant.measureEndsAt());
                notifier.restaurant(restaurant.getCode(), RestaurantDto.of(restaurant));
            }
        }
    }
}

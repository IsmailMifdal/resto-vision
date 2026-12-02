package com.restovision.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rv_restaurant")
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Identifiant court envoyé par le boîtier (restaurantId). */
    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    /** V3 multi-sites : les restaurants d'une même chaîne partagent ce code. */
    private String groupCode;

    /** Position du restaurant, pour la météo. Nulle tant que le gérant ne l'a pas saisie. */
    private Double latitude;
    private Double longitude;

    /** Pilote : en mode MESURE, les tables sont suivies mais l'équipe ne reçoit pas d'alertes. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ServiceMode mode = ServiceMode.ACTIF;

    /** Début du mode en cours ; nul pour un restaurant créé directement en mode actif. */
    private Instant modeSince;

    /** Durée de la mesure : passé ce nombre de jours, le restaurant passe seul en mode actif. */
    @Column(nullable = false)
    private int measureDays = DEFAULT_MEASURE_DAYS;

    /** Dernière période de mesure, la période « avant » du bilan. La fin est nulle tant que la mesure dure. */
    private Instant measureStartedAt;
    private Instant measureEndedAt;

    public static final int DEFAULT_MEASURE_DAYS = 7;

    protected Restaurant() {}

    public Restaurant(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getGroupCode() { return groupCode; }
    public void setGroupCode(String groupCode) { this.groupCode = groupCode; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }

    public void setLocation(Double latitude, Double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public boolean hasLocation() {
        return latitude != null && longitude != null;
    }

    public ServiceMode getMode() { return mode; }
    public Instant getModeSince() { return modeSince; }
    public int getMeasureDays() { return measureDays; }
    public Instant getMeasureStartedAt() { return measureStartedAt; }
    public Instant getMeasureEndedAt() { return measureEndedAt; }

    /** Commence une nouvelle mesure de `days` jours : plus aucune alerte n'est envoyée jusqu'à sa fin. */
    public void startMeasure(Instant now, int days) {
        mode = ServiceMode.MESURE;
        modeSince = now;
        measureDays = days;
        measureStartedAt = now;
        measureEndedAt = null;
    }

    /** Passe en mode actif ; si une mesure était en cours, elle se termine à `at`. */
    public void activate(Instant at) {
        if (mode == ServiceMode.MESURE) {
            measureEndedAt = at;
        }
        mode = ServiceMode.ACTIF;
        modeSince = at;
    }

    /** Fin prévue de la mesure en cours ; nulle hors mesure. */
    public Instant measureEndsAt() {
        return mode == ServiceMode.MESURE && modeSince != null ? modeSince.plus(Duration.ofDays(measureDays)) : null;
    }

    /** Le restaurant mesure-t-il encore à cet instant ? Faux dès que la durée de la mesure est écoulée. */
    public boolean isMeasuring(Instant now) {
        Instant end = measureEndsAt();
        return mode == ServiceMode.MESURE && (end == null || now.isBefore(end));
    }
}

package com.restovision.domain;

/** Mode du restaurant pendant un pilote. */
public enum ServiceMode {
    /** Les tables et la file sont mesurées, mais aucune alerte n'est envoyée à l'équipe : c'est la période « avant ». */
    MESURE,
    /** Fonctionnement normal : les alertes sont envoyées. */
    ACTIF
}

package com.restovision.domain;

/** Pourquoi une alerte était fausse, d'après l'équipe. Pas de texte libre : rien qui puisse nommer quelqu'un. */
public enum FalseAlarmReason {
    /** Personne à la table : le boîtier a vu des clients qui n'étaient pas là. */
    EMPTY_TABLE,
    /** L'alerte vise la mauvaise table ou la mauvaise zone. */
    WRONG_ZONE,
    /** Les clients étaient déjà servis. */
    ALREADY_SERVED,
    OTHER
}

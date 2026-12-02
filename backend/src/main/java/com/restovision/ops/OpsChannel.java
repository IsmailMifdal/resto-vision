package com.restovision.ops;

/**
 * Un moyen de prévenir l'éditeur (le fondateur) d'un incident d'exploitation : e-mail, webhook...
 * Les messages ne parlent que de boîtiers et de sites, jamais de personnes.
 */
public interface OpsChannel {
    /** Vrai si ce canal est réglé et peut envoyer. */
    boolean isConfigured();

    void send(String subject, String text);
}

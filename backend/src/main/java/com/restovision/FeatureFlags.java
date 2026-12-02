package com.restovision;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Fonctions hors de l'offre pilote « Zéro table oubliée » (restovision.features.*). Toutes sont coupées par défaut,
 * en démo comme chez les pilotes : la démo montre une seule promesse. Rien n'est supprimé, elles se rallument ici.
 * - exit : sortie de secours encombrée, pas vendue tant qu'un juriste ne l'a pas validée ;
 * - roadmap : la page « À venir » ;
 * - stock, waste (restes dans les assiettes), forecast (prévision d'affluence), hygiene.
 * On garde toujours : plan de salle, tables, file, alertes, réglages, zones, multi-sites.
 */
@Component
public class FeatureFlags {
    private final boolean exit;
    private final boolean roadmap;
    private final boolean stock;
    private final boolean waste;
    private final boolean forecast;
    private final boolean hygiene;

    public FeatureFlags(@Value("${restovision.features.exit:false}") boolean exit,
                        @Value("${restovision.features.roadmap:false}") boolean roadmap,
                        @Value("${restovision.features.stock:false}") boolean stock,
                        @Value("${restovision.features.waste:false}") boolean waste,
                        @Value("${restovision.features.forecast:false}") boolean forecast,
                        @Value("${restovision.features.hygiene:false}") boolean hygiene) {
        this.exit = exit;
        this.roadmap = roadmap;
        this.stock = stock;
        this.waste = waste;
        this.forecast = forecast;
        this.hygiene = hygiene;
    }

    public boolean exit() { return exit; }
    public boolean roadmap() { return roadmap; }
    public boolean stock() { return stock; }
    public boolean waste() { return waste; }
    public boolean forecast() { return forecast; }
    public boolean hygiene() { return hygiene; }

    /** Pour l'application web, qui masque les écrans coupés. */
    public Map<String, Boolean> asMap() {
        Map<String, Boolean> map = new LinkedHashMap<>();
        map.put("exit", exit);
        map.put("roadmap", roadmap);
        map.put("stock", stock);
        map.put("waste", waste);
        map.put("forecast", forecast);
        map.put("hygiene", hygiene);
        return map;
    }
}

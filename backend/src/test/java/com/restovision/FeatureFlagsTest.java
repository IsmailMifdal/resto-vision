package com.restovision;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.restovision.api.ApiController;
import com.restovision.api.ComingSoonController;
import com.restovision.api.RestaurantQueryService;
import com.restovision.api.StockController;
import com.restovision.domain.AlertType;
import com.restovision.domain.ZoneType;
import com.restovision.edge.EdgeEvent;
import com.restovision.edge.EdgeEventService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.web.server.ResponseStatusException;

/**
 * Le compte démo, réglages par défaut : la démo ne montre que « Zéro table oubliée ». Sortie de secours, « À venir »,
 * stock, restes, prévision et hygiène sont coupés (le fichier de test les active pour les autres tests).
 */
@SpringBootTest(properties = {"restovision.features.exit=false", "restovision.features.roadmap=false",
        "restovision.features.stock=false", "restovision.features.waste=false",
        "restovision.features.forecast=false", "restovision.features.hygiene=false"})
class FeatureFlagsTest {
    @Autowired ApplicationContext context;
    @Autowired ApiController api;
    @Autowired RestaurantQueryService queries;
    @Autowired EdgeEventService edge;

    @Test
    void everyFeatureOutsideThePilotOfferIsOffByDefault() {
        assertThat(api.features()).containsOnlyKeys("exit", "roadmap", "stock", "waste", "forecast", "hygiene")
                .allSatisfy((name, on) -> assertThat(on).as(name).isFalse());
    }

    @Test
    void theHiddenScreensHaveNoApi() {
        assertThat(context.getBeanNamesForType(StockController.class)).isEmpty();
        assertThat(context.getBeanNamesForType(ComingSoonController.class)).isEmpty();
        assertThatThrownBy(() -> queries.forecast("demo", null)).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> api.waste(null, null)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void theEmergencyExitIsNeitherShownNorAlerted() {
        assertThat(queries.rules("demo")).noneMatch(rule -> rule.type() == AlertType.EXIT_BLOCKED);
        edge.handle(EdgeEvent.layout("demo", List.of(new EdgeEvent.ZoneLayout("S9", "EXIT",
                List.of(List.of(0.0, 0.0), List.of(10.0, 0.0), List.of(10.0, 10.0))))));
        edge.handle(new EdgeEvent("EXIT", "demo", "S8", Instant.now().minusSeconds(600), null, null, 0, null, null));
        assertThat(queries.zones("demo")).noneMatch(zone -> zone.type() == ZoneType.EXIT);
        assertThat(queries.openAlerts("demo")).noneMatch(alert -> alert.type() == AlertType.EXIT_BLOCKED);
    }

    @Test
    void whatIsKeptStillWorks() {
        edge.handle(new EdgeEvent("TABLE_STATE", "demo", "T42", Instant.now().minusSeconds(600), "WAITING", "EMPTY",
                2, 0, null));
        assertThat(queries.zones("demo")).anyMatch(zone -> zone.code().equals("T42"));
        assertThat(queries.openAlerts("demo")).anyMatch(alert -> alert.zoneCode().equals("T42"));
        assertThat(queries.rules("demo")).anyMatch(rule -> rule.type() == AlertType.UNSERVED);
    }
}

package com.restovision;

import com.restovision.onboarding.SiteCommand;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
// Les dépôts du stock sont regroupés dans une même classe (StockRepositories).
@EnableJpaRepositories(considerNestedRepositories = true)
public class RestoVisionApplication {
    /** Les tâches planifiées (alertes, rapports, purge) sont celles du serveur, jamais d'une commande de l'éditeur. */
    @Configuration
    @ConditionalOnWebApplication
    @EnableScheduling
    static class ServerTasks {}

    public static void main(String[] args) {
        if (SiteCommand.handles(args)) {   // « java -jar app.jar nouveau-site … » : une commande, pas le serveur
            System.exit(SiteCommand.main(args));
        }
        SpringApplication.run(RestoVisionApplication.class, args);
    }
}

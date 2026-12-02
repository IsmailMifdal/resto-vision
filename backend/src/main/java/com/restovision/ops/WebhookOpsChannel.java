package com.restovision.ops;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Prévient l'éditeur par un webhook (OPS_WEBHOOK_URL) : un POST JSON {"text": ...}, le format que
 * comprennent Slack, Mattermost, Discord (avec /slack) ou un service de SMS. Rien d'autre n'est envoyé.
 */
@Component
public class WebhookOpsChannel implements OpsChannel {
    private final String url;
    private final ObjectMapper mapper;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    public WebhookOpsChannel(@Value("${restovision.ops.webhook-url:}") String url, ObjectMapper mapper) {
        this.url = url;
        this.mapper = mapper;
    }

    @Override
    public boolean isConfigured() {
        return url.startsWith("https://") || url.startsWith("http://");
    }

    @Override
    public void send(String subject, String text) {
        try {
            String body = mapper.writeValueAsString(Map.of("text", subject + "\n" + text));
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<Void> response = http.send(request, HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() >= 300) {
                throw new IllegalStateException("le webhook a répondu " + response.statusCode());
            }
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        } catch (IOException e) {
            throw new IllegalStateException("webhook injoignable : " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("envoi interrompu", e);
        }
    }
}

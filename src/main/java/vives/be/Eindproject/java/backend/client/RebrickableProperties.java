package vives.be.Eindproject.java.backend.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("rebrickable")
public record RebrickableProperties(String baseUrl, String apiKey) {
}

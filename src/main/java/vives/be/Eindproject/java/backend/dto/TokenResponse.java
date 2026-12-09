package vives.be.Eindproject.java.backend.dto;

import java.time.Instant;

public record TokenResponse(String token, String tokenType, Instant expiresAt) {
}

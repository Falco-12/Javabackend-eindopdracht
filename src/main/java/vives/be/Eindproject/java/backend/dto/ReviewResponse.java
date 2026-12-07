package vives.be.Eindproject.java.backend.dto;

import java.time.LocalDateTime;

public record ReviewResponse(
		Long id,
		Long userId,
		String brickLinkSetId,
		Integer rating,
		String comment,
		LocalDateTime createdAt) {
}

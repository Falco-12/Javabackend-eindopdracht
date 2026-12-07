package vives.be.Eindproject.java.backend.dto;

import java.time.LocalDateTime;

public record CollectionResponse(
		Long id,
		String name,
		String description,
		Long userId,
		LocalDateTime createdAt) {
}

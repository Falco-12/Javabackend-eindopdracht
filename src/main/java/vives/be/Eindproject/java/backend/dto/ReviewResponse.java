package vives.be.Eindproject.java.backend.dto;

import java.time.LocalDateTime;

public record ReviewResponse(
		Long id,
		String username,
		LegoSetResponse set,
		Integer rating,
		String comment,
		LocalDateTime createdAt) {
}

package be.vives.ti.dto;

import java.time.LocalDateTime;

public record ReviewResponse(
		Long id,
		String username,
		LegoSetResponse set,
		Integer rating,
		String comment,
		LocalDateTime createdAt) {
}

package vives.be.Eindproject.java.backend.dto;

import java.time.LocalDateTime;

public record WishlistResponse(
		Long id,
		Long userId,
		String brickLinkSetId,
		Integer priority,
		LocalDateTime addedAt) {
}

package vives.be.Eindproject.java.backend.dto;

import java.time.LocalDateTime;

public record WishlistResponse(Long id, LegoSetResponse set, Integer priority, LocalDateTime addedAt) {
}

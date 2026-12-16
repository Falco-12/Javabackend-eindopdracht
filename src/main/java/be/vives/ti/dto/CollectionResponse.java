package be.vives.ti.dto;

import java.time.LocalDateTime;

public record CollectionResponse(Long id, String name, String description, boolean main, LocalDateTime createdAt) {
}

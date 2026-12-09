package vives.be.Eindproject.java.backend.client;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RebrickableSetPart(
		RebrickablePart part,
		RebrickableColor color,
		Integer quantity,
		@JsonProperty("is_spare") Boolean spare) {

	public boolean isUsable() {
		return part != null && part.name() != null && !part.name().isBlank()
				&& color != null && color.name() != null
				&& quantity != null && quantity > 0;
	}

	public boolean isSpare() {
		return Boolean.TRUE.equals(spare);
	}
}

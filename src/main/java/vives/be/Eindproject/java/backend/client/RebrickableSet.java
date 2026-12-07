package vives.be.Eindproject.java.backend.client;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RebrickableSet(
		@JsonProperty("set_num") String setNumber,
		String name,
		Integer year,
		@JsonProperty("num_parts") Integer numParts,
		@JsonProperty("set_img_url") String imageUrl) {

	public boolean isUsable() {
		return setNumber != null && !setNumber.isBlank() && name != null && !name.isBlank();
	}
}

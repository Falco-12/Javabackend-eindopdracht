package vives.be.Eindproject.java.backend.client;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RebrickablePart(
		@JsonProperty("part_num") String partNum,
		String name,
		@JsonProperty("part_img_url") String imageUrl) {
}

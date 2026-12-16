package be.vives.ti.client;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RebrickableTheme(Integer id, @JsonProperty("parent_id") Integer parentId, String name) {

	public boolean isUsable() {
		return id != null && name != null && !name.isBlank();
	}
}

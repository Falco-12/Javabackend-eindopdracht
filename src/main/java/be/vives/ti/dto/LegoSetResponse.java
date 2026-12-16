package be.vives.ti.dto;

import be.vives.ti.model.LegoSet;

public record LegoSetResponse(String setNumber, String name, Integer year, Integer numParts, String imageUrl) {

	public static LegoSetResponse from(LegoSet set) {
		return new LegoSetResponse(
				set.getSetNumber(), set.getName(), set.getReleaseYear(), set.getNumParts(), set.getImageUrl());
	}
}

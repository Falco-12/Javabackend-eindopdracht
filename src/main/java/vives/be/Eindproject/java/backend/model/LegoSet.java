package vives.be.Eindproject.java.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A LEGO set imported from Rebrickable. */
@Entity
@Table(name = "lego_sets")
public class LegoSet {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 40)
	private String setNumber;

	@Column(nullable = false)
	private String name;

	private Integer releaseYear;

	private Integer numParts;

	@Column(length = 500)
	private String imageUrl;

	protected LegoSet() {
	}

	public LegoSet(String setNumber, String name, Integer releaseYear, Integer numParts, String imageUrl) {
		this.setNumber = setNumber;
		this.name = name;
		this.releaseYear = releaseYear;
		this.numParts = numParts;
		this.imageUrl = imageUrl;
	}

	public Long getId() {
		return id;
	}

	public String getSetNumber() {
		return setNumber;
	}

	public String getName() {
		return name;
	}

	public Integer getReleaseYear() {
		return releaseYear;
	}

	public Integer getNumParts() {
		return numParts;
	}

	public String getImageUrl() {
		return imageUrl;
	}
}

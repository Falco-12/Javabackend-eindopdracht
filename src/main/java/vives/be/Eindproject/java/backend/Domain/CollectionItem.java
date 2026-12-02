package vives.be.Eindproject.java.backend.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "collection_items")
public class CollectionItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "collection_id", nullable = false)
	private Long collectionId;

	@Column(nullable = false)
	private String brickLinkSetId;

	@Column(precision = 10, scale = 2)
	private BigDecimal purchasePrice;

	private LocalDate purchaseDate;

	private String condition;

	@Column(length = 2000)
	private String notes;

	public CollectionItem() {
	}

	public CollectionItem(Long collectionId, String brickLinkSetId, BigDecimal purchasePrice,
			LocalDate purchaseDate, String condition, String notes) {
		this.collectionId = collectionId;
		this.brickLinkSetId = brickLinkSetId;
		this.purchasePrice = purchasePrice;
		this.purchaseDate = purchaseDate;
		this.condition = condition;
		this.notes = notes;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getCollectionId() {
		return collectionId;
	}

	public void setCollectionId(Long collectionId) {
		this.collectionId = collectionId;
	}

	public String getBrickLinkSetId() {
		return brickLinkSetId;
	}

	public void setBrickLinkSetId(String brickLinkSetId) {
		this.brickLinkSetId = brickLinkSetId;
	}

	public BigDecimal getPurchasePrice() {
		return purchasePrice;
	}

	public void setPurchasePrice(BigDecimal purchasePrice) {
		this.purchasePrice = purchasePrice;
	}

	public LocalDate getPurchaseDate() {
		return purchaseDate;
	}

	public void setPurchaseDate(LocalDate purchaseDate) {
		this.purchaseDate = purchaseDate;
	}

	public String getCondition() {
		return condition;
	}

	public void setCondition(String condition) {
		this.condition = condition;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}
}

package vives.be.Eindproject.java.backend.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "collection_items")
public class CollectionItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "collection_id", nullable = false)
	private Collection collection;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "lego_set_id", nullable = false)
	private LegoSet legoSet;

	@Column(precision = 10, scale = 2)
	private BigDecimal purchasePrice;

	private LocalDate purchaseDate;

	@Column(name = "item_condition", length = 100)
	private String condition;

	@Column(length = 2000)
	private String notes;

	protected CollectionItem() {
	}

	public CollectionItem(LegoSet legoSet, BigDecimal purchasePrice, LocalDate purchaseDate,
			String condition, String notes) {
		this.legoSet = legoSet;
		this.purchasePrice = purchasePrice;
		this.purchaseDate = purchaseDate;
		this.condition = condition;
		this.notes = notes;
	}

	public Long getId() {
		return id;
	}

	public Collection getCollection() {
		return collection;
	}

	void setCollection(Collection collection) {
		this.collection = collection;
	}

	public LegoSet getLegoSet() {
		return legoSet;
	}

	public void setLegoSet(LegoSet legoSet) {
		this.legoSet = legoSet;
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

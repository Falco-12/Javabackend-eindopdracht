package vives.be.Eindproject.java.backend.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "wishlists")
public class Wishlist {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(nullable = false)
	private String brickLinkSetId;

	@Column(nullable = false)
	private Integer priority;

	@Column(nullable = false, updatable = false)
	private LocalDateTime addedAt;

	public Wishlist() {
	}

	public Wishlist(Long userId, String brickLinkSetId, Integer priority) {
		this.userId = userId;
		this.brickLinkSetId = brickLinkSetId;
		this.priority = priority;
	}

	@PrePersist
	void setAddedAtIfMissing() {
		if (addedAt == null) {
			addedAt = LocalDateTime.now();
		}
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getBrickLinkSetId() {
		return brickLinkSetId;
	}

	public void setBrickLinkSetId(String brickLinkSetId) {
		this.brickLinkSetId = brickLinkSetId;
	}

	public Integer getPriority() {
		return priority;
	}

	public void setPriority(Integer priority) {
		this.priority = priority;
	}

	public LocalDateTime getAddedAt() {
		return addedAt;
	}

	public void setAddedAt(LocalDateTime addedAt) {
		this.addedAt = addedAt;
	}
}

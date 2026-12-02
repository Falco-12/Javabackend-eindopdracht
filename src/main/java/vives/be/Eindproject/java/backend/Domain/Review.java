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
@Table(name = "reviews")
public class Review {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(nullable = false)
	private String brickLinkSetId;

	@Column(nullable = false)
	private Integer rating;

	@Column(length = 2000)
	private String comment;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	public Review() {
	}

	public Review(Long userId, String brickLinkSetId, Integer rating, String comment) {
		this.userId = userId;
		this.brickLinkSetId = brickLinkSetId;
		this.rating = rating;
		this.comment = comment;
	}

	@PrePersist
	void setCreatedAtIfMissing() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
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

	public Integer getRating() {
		return rating;
	}

	public void setRating(Integer rating) {
		this.rating = rating;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}

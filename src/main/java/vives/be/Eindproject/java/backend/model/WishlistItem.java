package vives.be.Eindproject.java.backend.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "wishlist_items", uniqueConstraints = @UniqueConstraint(columnNames = { "user_id", "lego_set_id" }))
public class WishlistItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "lego_set_id", nullable = false)
	private LegoSet legoSet;

	@Column(nullable = false)
	private Integer priority;

	@Column(nullable = false, updatable = false)
	private LocalDateTime addedAt;

	protected WishlistItem() {
	}

	public WishlistItem(User user, LegoSet legoSet, Integer priority) {
		this.user = user;
		this.legoSet = legoSet;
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

	public User getUser() {
		return user;
	}

	public LegoSet getLegoSet() {
		return legoSet;
	}

	public void setLegoSet(LegoSet legoSet) {
		this.legoSet = legoSet;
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
}

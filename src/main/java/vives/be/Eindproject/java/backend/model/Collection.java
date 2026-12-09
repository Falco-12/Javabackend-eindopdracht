package vives.be.Eindproject.java.backend.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "collections")
public class Collection {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@Column(length = 2000)
	private String description;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User owner;

	@OneToMany(mappedBy = "collection", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<CollectionItem> items = new ArrayList<>();

	@Column(nullable = false, columnDefinition = "boolean default false")
	private boolean main;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	protected Collection() {
	}

	public Collection(String name, String description, User owner) {
		this.name = name;
		this.description = description;
		this.owner = owner;
	}

	/** The collection every user starts with. It cannot be deleted. */
	public static Collection main(User owner) {
		Collection collection = new Collection("Main collection", null, owner);
		collection.main = true;
		return collection;
	}

	@PrePersist
	void setCreatedAtIfMissing() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}

	public void addItem(CollectionItem item) {
		items.add(item);
		item.setCollection(this);
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean isMain() {
		return main;
	}

	public User getOwner() {
		return owner;
	}

	public List<CollectionItem> getItems() {
		return items;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
}

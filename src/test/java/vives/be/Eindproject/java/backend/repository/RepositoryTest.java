package vives.be.Eindproject.java.backend.repository;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import vives.be.Eindproject.java.backend.model.Collection;
import vives.be.Eindproject.java.backend.model.CollectionItem;
import vives.be.Eindproject.java.backend.model.LegoSet;
import vives.be.Eindproject.java.backend.model.Review;
import vives.be.Eindproject.java.backend.model.Role;
import vives.be.Eindproject.java.backend.model.User;
import vives.be.Eindproject.java.backend.model.WishlistItem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class RepositoryTest {

	@Autowired
	private TestEntityManager entityManager;

	@Autowired
	private UserRepository users;

	@Autowired
	private LegoSetRepository sets;

	@Autowired
	private CollectionRepository collections;

	@Autowired
	private CollectionItemRepository items;

	@Autowired
	private ReviewRepository reviews;

	@Autowired
	private WishlistItemRepository wishlist;

	private User alice;
	private User bob;
	private LegoSet porsche;
	private LegoSet falcon;

	@BeforeEach
	void setUp() {
		alice = entityManager.persist(new User("alice", "alice@example.com", "hash", Role.USER));
		bob = entityManager.persist(new User("bob", "bob@example.com", "hash", Role.USER));
		porsche = entityManager.persist(new LegoSet("10295-1", "Porsche 911", 2021, 1458, null));
		falcon = entityManager.persist(new LegoSet("75192-1", "Millennium Falcon", 2017, 7541, null));
	}

	@Test
	void usersAreFoundByUsernameAndEmail() {
		assertThat(users.existsByUsername("alice")).isTrue();
		assertThat(users.existsByUsername("carol")).isFalse();
		assertThat(users.existsByEmail("bob@example.com")).isTrue();
		assertThat(users.existsByEmail("carol@example.com")).isFalse();
		assertThat(users.findByUsername("bob")).contains(bob);
		assertThat(users.findByUsername("carol")).isEmpty();
	}

	@Test
	void setIsFoundBySetNumber() {
		assertThat(sets.findBySetNumber("10295-1")).contains(porsche);
		assertThat(sets.findBySetNumber("1-1")).isEmpty();
	}

	@Test
	void collectionsOfOneOwnerAreReturnedNewestFirst() {
		collection("Old", alice, LocalDateTime.of(2025, 1, 1, 0, 0));
		collection("New", alice, LocalDateTime.of(2026, 1, 1, 0, 0));
		collection("Other", bob, LocalDateTime.of(2026, 1, 1, 0, 0));

		assertThat(collections.findAllByOwnerIdOrderByCreatedAtDesc(alice.getId()))
				.extracting(Collection::getName)
				.containsExactly("New", "Old");
	}

	@Test
	void nameFilterIgnoresCaseAndOtherOwners() {
		collection("Star Wars", alice, LocalDateTime.of(2025, 1, 1, 0, 0));
		collection("Technic", alice, LocalDateTime.of(2025, 1, 1, 0, 0));
		collection("Star Trek", bob, LocalDateTime.of(2025, 1, 1, 0, 0));

		assertThat(collections.findAllByOwnerIdAndNameContainingIgnoreCaseOrderByCreatedAtDesc(alice.getId(), "STAR"))
				.extracting(Collection::getName)
				.containsExactly("Star Wars");
	}

	@Test
	void collectionIsOnlyFoundForItsOwner() {
		Collection collection = collection("Mine", alice, LocalDateTime.now());

		assertThat(collections.findByIdAndOwnerId(collection.getId(), alice.getId())).contains(collection);
		assertThat(collections.findByIdAndOwnerId(collection.getId(), bob.getId())).isEmpty();
	}

	@Test
	void itemsAreScopedToTheirCollection() {
		Collection first = collection("First", alice, LocalDateTime.now());
		Collection second = collection("Second", alice, LocalDateTime.now());
		CollectionItem a = item(first, porsche);
		CollectionItem b = item(first, falcon);
		item(second, porsche);

		assertThat(items.findAllByCollectionIdOrderById(first.getId())).containsExactly(a, b);
		assertThat(items.findByIdAndCollectionId(a.getId(), first.getId())).contains(a);
		assertThat(items.findByIdAndCollectionId(a.getId(), second.getId())).isEmpty();
	}

	@Test
	void deletingACollectionAlsoDeletesItsItems() {
		Collection collection = collection("Gone", alice, LocalDateTime.now());
		item(collection, porsche);
		entityManager.flush();
		entityManager.clear();

		collections.delete(collections.findById(collection.getId()).orElseThrow());
		entityManager.flush();

		assertThat(items.count()).isZero();
		assertThat(sets.count()).isEqualTo(2);
	}

	@Test
	void reviewQueriesFilterOnUserAndSet() {
		Review older = review(alice, porsche, LocalDateTime.of(2025, 1, 1, 0, 0));
		Review newer = review(alice, falcon, LocalDateTime.of(2026, 1, 1, 0, 0));
		Review bobs = review(bob, porsche, LocalDateTime.of(2026, 2, 1, 0, 0));

		assertThat(reviews.findAllByUserIdOrderByCreatedAtDesc(alice.getId())).containsExactly(newer, older);
		assertThat(reviews.findAllByLegoSetSetNumberOrderByCreatedAtDesc("10295-1")).containsExactly(bobs, older);
		assertThat(reviews.findByIdAndUserId(bobs.getId(), alice.getId())).isEmpty();
		assertThat(reviews.findByIdAndUserId(bobs.getId(), bob.getId())).contains(bobs);
		assertThat(reviews.existsByUserIdAndLegoSetSetNumber(bob.getId(), "10295-1")).isTrue();
		assertThat(reviews.existsByUserIdAndLegoSetSetNumber(bob.getId(), "75192-1")).isFalse();

		reviews.deleteAllByUserId(alice.getId());

		assertThat(reviews.findAll()).containsExactly(bobs);
	}

	@Test
	void aUserCanReviewASetOnlyOnce() {
		review(alice, porsche, LocalDateTime.now());

		assertThatThrownBy(() -> reviews.saveAndFlush(new Review(alice, porsche, 3, null)))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void wishlistQueriesSortOnPriorityAndFilterOnUser() {
		WishlistItem low = entityManager.persist(new WishlistItem(alice, porsche, 5));
		WishlistItem high = entityManager.persist(new WishlistItem(alice, falcon, 1));
		WishlistItem bobs = entityManager.persist(new WishlistItem(bob, porsche, 1));

		assertThat(wishlist.findAllByUserIdOrderByPriorityAscAddedAtDesc(alice.getId())).containsExactly(high, low);
		assertThat(wishlist.findByIdAndUserId(bobs.getId(), alice.getId())).isEmpty();
		assertThat(wishlist.findByIdAndUserId(bobs.getId(), bob.getId())).contains(bobs);
		assertThat(wishlist.existsByUserIdAndLegoSetSetNumber(alice.getId(), "75192-1")).isTrue();
		assertThat(wishlist.existsByUserIdAndLegoSetSetNumber(bob.getId(), "75192-1")).isFalse();

		wishlist.deleteAllByUserId(alice.getId());

		assertThat(wishlist.findAll()).containsExactly(bobs);
	}

	private Collection collection(String name, User owner, LocalDateTime createdAt) {
		Collection collection = new Collection(name, null, owner);
		ReflectionTestUtils.setField(collection, "createdAt", createdAt);
		return entityManager.persist(collection);
	}

	private CollectionItem item(Collection collection, LegoSet set) {
		CollectionItem item = new CollectionItem(set, null, null, null, null);
		collection.addItem(item);
		return entityManager.persist(item);
	}

	private Review review(User user, LegoSet set, LocalDateTime createdAt) {
		Review review = new Review(user, set, 4, null);
		ReflectionTestUtils.setField(review, "createdAt", createdAt);
		return entityManager.persist(review);
	}
}

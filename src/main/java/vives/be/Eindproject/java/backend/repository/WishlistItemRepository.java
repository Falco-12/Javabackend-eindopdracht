package vives.be.Eindproject.java.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import vives.be.Eindproject.java.backend.model.WishlistItem;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {

	@EntityGraph(attributePaths = "legoSet")
	List<WishlistItem> findAllByUserIdOrderByPriorityAscAddedAtDesc(Long userId);

	Optional<WishlistItem> findByIdAndUserId(Long id, Long userId);

	boolean existsByUserIdAndLegoSetSetNumber(Long userId, String setNumber);

	void deleteAllByUserId(Long userId);
}

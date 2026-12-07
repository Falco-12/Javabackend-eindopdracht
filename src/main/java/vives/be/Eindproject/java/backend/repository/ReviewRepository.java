package vives.be.Eindproject.java.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import vives.be.Eindproject.java.backend.model.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {

	@EntityGraph(attributePaths = { "legoSet", "user" })
	List<Review> findAllByUserIdOrderByCreatedAtDesc(Long userId);

	@EntityGraph(attributePaths = { "legoSet", "user" })
	List<Review> findAllByLegoSetSetNumberOrderByCreatedAtDesc(String setNumber);

	Optional<Review> findByIdAndUserId(Long id, Long userId);

	boolean existsByUserIdAndLegoSetSetNumber(Long userId, String setNumber);

	void deleteAllByUserId(Long userId);
}

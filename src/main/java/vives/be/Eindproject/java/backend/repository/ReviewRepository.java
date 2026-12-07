package vives.be.Eindproject.java.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vives.be.Eindproject.java.backend.model.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {

	List<Review> findAllByUserIdOrderByCreatedAtDesc(Long userId);

	Optional<Review> findByIdAndUserId(Long id, Long userId);
}

package vives.be.Eindproject.java.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vives.be.Eindproject.java.backend.model.Wishlist;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

	List<Wishlist> findAllByUserIdOrderByPriorityAscAddedAtDesc(Long userId);

	Optional<Wishlist> findByIdAndUserId(Long id, Long userId);
}

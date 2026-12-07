package vives.be.Eindproject.java.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vives.be.Eindproject.java.backend.model.Collection;

public interface CollectionRepository extends JpaRepository<Collection, Long> {

	List<Collection> findAllByUserIdOrderByCreatedAtDesc(Long userId);

	Optional<Collection> findByIdAndUserId(Long id, Long userId);

	boolean existsByIdAndUserId(Long id, Long userId);
}

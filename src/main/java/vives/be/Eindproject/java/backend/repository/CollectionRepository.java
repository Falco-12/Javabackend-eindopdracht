package vives.be.Eindproject.java.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vives.be.Eindproject.java.backend.model.Collection;

public interface CollectionRepository extends JpaRepository<Collection, Long> {

	List<Collection> findAllByOwnerIdOrderByCreatedAtDesc(Long ownerId);

	List<Collection> findAllByOwnerIdAndNameContainingIgnoreCaseOrderByCreatedAtDesc(Long ownerId, String name);

	boolean existsByOwnerIdAndMainTrue(Long ownerId);

	Optional<Collection> findByIdAndOwnerId(Long id, Long ownerId);
}

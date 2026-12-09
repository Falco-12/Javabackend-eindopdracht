package vives.be.Eindproject.java.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import vives.be.Eindproject.java.backend.model.CollectionItem;

public interface CollectionItemRepository extends JpaRepository<CollectionItem, Long> {

	@EntityGraph(attributePaths = "legoSet")
	List<CollectionItem> findAllByCollectionIdOrderById(Long collectionId);

	Optional<CollectionItem> findByIdAndCollectionId(Long id, Long collectionId);
}

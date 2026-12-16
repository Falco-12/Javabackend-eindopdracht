package be.vives.ti.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import be.vives.ti.model.CollectionItem;

public interface CollectionItemRepository extends JpaRepository<CollectionItem, Long> {

	@EntityGraph(attributePaths = "legoSet")
	List<CollectionItem> findAllByCollectionIdOrderById(Long collectionId);

	Optional<CollectionItem> findByIdAndCollectionId(Long id, Long collectionId);
}

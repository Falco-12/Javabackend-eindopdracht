package vives.be.Eindproject.java.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vives.be.Eindproject.java.backend.dto.CollectionRequest;
import vives.be.Eindproject.java.backend.dto.CollectionResponse;
import vives.be.Eindproject.java.backend.exception.ResourceNotFoundException;
import vives.be.Eindproject.java.backend.model.Collection;
import vives.be.Eindproject.java.backend.repository.CollectionRepository;
import vives.be.Eindproject.java.backend.repository.UserRepository;

@Service
@Transactional
public class CollectionService {

	private final CollectionRepository collectionRepository;
	private final UserRepository userRepository;

	public CollectionService(CollectionRepository collectionRepository, UserRepository userRepository) {
		this.collectionRepository = collectionRepository;
		this.userRepository = userRepository;
	}

	@Transactional(readOnly = true)
	public List<CollectionResponse> findAll(Long userId, String name) {
		List<Collection> collections = name == null || name.isBlank()
				? collectionRepository.findAllByOwnerIdOrderByCreatedAtDesc(userId)
				: collectionRepository.findAllByOwnerIdAndNameContainingIgnoreCaseOrderByCreatedAtDesc(
						userId, name.trim());
		return collections.stream().map(CollectionService::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public CollectionResponse findById(Long userId, Long id) {
		return toResponse(findOwned(userId, id));
	}

	public CollectionResponse create(Long userId, CollectionRequest request) {
		Collection collection = new Collection(
				request.name().trim(), request.description(), userRepository.getReferenceById(userId));
		return toResponse(collectionRepository.save(collection));
	}

	public CollectionResponse update(Long userId, Long id, CollectionRequest request) {
		Collection collection = findOwned(userId, id);
		collection.setName(request.name().trim());
		collection.setDescription(request.description());
		return toResponse(collection);
	}

	/** The items are removed together with the collection. */
	public void delete(Long userId, Long id) {
		collectionRepository.delete(findOwned(userId, id));
	}

	/** Someone else's collection is reported as not found, so its existence is not revealed. */
	Collection findOwned(Long userId, Long id) {
		return collectionRepository.findByIdAndOwnerId(id, userId)
				.orElseThrow(() -> new ResourceNotFoundException("Collection", id));
	}

	private static CollectionResponse toResponse(Collection collection) {
		return new CollectionResponse(
				collection.getId(),
				collection.getName(),
				collection.getDescription(),
				collection.getCreatedAt());
	}
}

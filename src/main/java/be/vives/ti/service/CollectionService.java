package be.vives.ti.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import be.vives.ti.dto.CollectionRequest;
import be.vives.ti.dto.CollectionResponse;
import be.vives.ti.exception.ConflictException;
import be.vives.ti.exception.ResourceNotFoundException;
import be.vives.ti.model.Collection;
import be.vives.ti.dao.CollectionRepository;
import be.vives.ti.dao.UserRepository;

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
		// The sort is stable, so the main collection comes first and the rest stay newest first.
		return collections.stream()
				.sorted(Comparator.comparing(Collection::isMain).reversed())
				.map(CollectionService::toResponse)
				.toList();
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

	/** Gives the user their main collection when they do not have one yet. */
	public void ensureMainCollection(Long userId) {
		if (!collectionRepository.existsByOwnerIdAndMainTrue(userId)) {
			collectionRepository.save(Collection.main(userRepository.getReferenceById(userId)));
		}
	}

	/** The items are removed together with the collection. The main collection stays. */
	public void delete(Long userId, Long id) {
		Collection collection = findOwned(userId, id);
		if (collection.isMain()) {
			throw new ConflictException("The main collection cannot be deleted");
		}
		collectionRepository.delete(collection);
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
				collection.isMain(),
				collection.getCreatedAt());
	}
}

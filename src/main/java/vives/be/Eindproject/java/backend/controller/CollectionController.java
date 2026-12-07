package vives.be.Eindproject.java.backend.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import vives.be.Eindproject.java.backend.dto.CollectionResponse;
import vives.be.Eindproject.java.backend.dto.CreateCollectionRequest;
import vives.be.Eindproject.java.backend.dto.UpdateCollectionRequest;
import vives.be.Eindproject.java.backend.service.CollectionService;

@RestController
@RequestMapping("/api/users/{userId}/collections")
public class CollectionController {

	private final CollectionService collectionService;

	public CollectionController(CollectionService collectionService) {
		this.collectionService = collectionService;
	}

	@GetMapping
	public ResponseEntity<List<CollectionResponse>> getCollections(@PathVariable Long userId) {
		return ResponseEntity.ok(collectionService.findAllByUserId(userId));
	}

	@GetMapping("/{id}")
	public ResponseEntity<CollectionResponse> getCollection(
			@PathVariable Long userId, @PathVariable Long id) {
		return ResponseEntity.ok(collectionService.findById(userId, id));
	}

	@PostMapping
	public ResponseEntity<CollectionResponse> createCollection(
			@PathVariable Long userId, @Valid @RequestBody CreateCollectionRequest request) {
		CollectionResponse created = collectionService.create(userId, request);
		URI location = ServletUriComponentsBuilder
				.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(created.id())
				.toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PutMapping("/{id}")
	public ResponseEntity<CollectionResponse> updateCollection(
			@PathVariable Long userId,
			@PathVariable Long id,
			@Valid @RequestBody UpdateCollectionRequest request) {
		return ResponseEntity.ok(collectionService.update(userId, id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteCollection(@PathVariable Long userId, @PathVariable Long id) {
		collectionService.delete(userId, id);
		return ResponseEntity.noContent().build();
	}
}

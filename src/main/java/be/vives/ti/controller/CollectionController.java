package be.vives.ti.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.bind.annotation.RequestParam;

import io.swagger.v3.oas.annotations.Operation;

import be.vives.ti.config.ApiErrors;
import be.vives.ti.dto.CollectionRequest;
import be.vives.ti.dto.CollectionResponse;
import be.vives.ti.security.CurrentUserId;
import be.vives.ti.service.CollectionService;

@RestController
@RequestMapping("/api/collections")
public class CollectionController {

	private final CollectionService collectionService;

	public CollectionController(CollectionService collectionService) {
		this.collectionService = collectionService;
	}

	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@Operation(summary = "USER: list your collections, optionally filtered on part of the name")
	public ResponseEntity<List<CollectionResponse>> getCollections(
			@CurrentUserId Long userId, @RequestParam(required = false) @Size(max = 255) String name) {
		return ResponseEntity.ok(collectionService.findAll(userId, name));
	}

	@GetMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.NotFound
	@Operation(summary = "USER: one of your collections")
	public ResponseEntity<CollectionResponse> getCollection(@CurrentUserId Long userId, @PathVariable Long id) {
		return ResponseEntity.ok(collectionService.findById(userId, id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@Operation(summary = "USER: create a collection")
	public ResponseEntity<CollectionResponse> createCollection(
			@CurrentUserId Long userId, @Valid @RequestBody CollectionRequest request) {
		CollectionResponse created = collectionService.create(userId, request);
		URI location = ServletUriComponentsBuilder
				.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(created.id())
				.toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PutMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.NotFound
	@Operation(summary = "USER: update a collection")
	public ResponseEntity<CollectionResponse> updateCollection(
			@CurrentUserId Long userId, @PathVariable Long id, @Valid @RequestBody CollectionRequest request) {
		return ResponseEntity.ok(collectionService.update(userId, id, request));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.NotFound
	@ApiErrors.Conflict
	@Operation(summary = "USER: delete a collection and its items")
	public ResponseEntity<Void> deleteCollection(@CurrentUserId Long userId, @PathVariable Long id) {
		collectionService.delete(userId, id);
		return ResponseEntity.noContent().build();
	}
}

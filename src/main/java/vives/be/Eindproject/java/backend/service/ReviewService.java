package vives.be.Eindproject.java.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vives.be.Eindproject.java.backend.dto.ReviewRequest;
import vives.be.Eindproject.java.backend.dto.ReviewResponse;
import vives.be.Eindproject.java.backend.exception.ResourceNotFoundException;
import vives.be.Eindproject.java.backend.model.Review;
import vives.be.Eindproject.java.backend.repository.ReviewRepository;
import vives.be.Eindproject.java.backend.repository.UserRepository;

@Service
@Transactional
public class ReviewService {

	private final ReviewRepository reviewRepository;
	private final UserRepository userRepository;

	public ReviewService(ReviewRepository reviewRepository, UserRepository userRepository) {
		this.reviewRepository = reviewRepository;
		this.userRepository = userRepository;
	}

	@Transactional(readOnly = true)
	public List<ReviewResponse> findAll(Long userId) {
		requireUser(userId);
		return reviewRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
				.stream()
				.map(ReviewService::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public ReviewResponse findById(Long userId, Long id) {
		return toResponse(findOwnedReview(userId, id));
	}

	public ReviewResponse create(Long userId, ReviewRequest request) {
		requireUser(userId);
		Review review = new Review(
				userId,
				request.brickLinkSetId().trim(),
				request.rating(),
				request.comment());
		return toResponse(reviewRepository.save(review));
	}

	public ReviewResponse update(Long userId, Long id, ReviewRequest request) {
		Review review = findOwnedReview(userId, id);
		review.setBrickLinkSetId(request.brickLinkSetId().trim());
		review.setRating(request.rating());
		review.setComment(request.comment());
		return toResponse(reviewRepository.save(review));
	}

	public void delete(Long userId, Long id) {
		reviewRepository.delete(findOwnedReview(userId, id));
	}

	private void requireUser(Long userId) {
		if (!userRepository.existsById(userId)) {
			throw new ResourceNotFoundException("User", userId);
		}
	}

	private Review findOwnedReview(Long userId, Long id) {
		requireUser(userId);
		return reviewRepository.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ResourceNotFoundException("Review", id));
	}

	private static ReviewResponse toResponse(Review review) {
		return new ReviewResponse(
				review.getId(),
				review.getUserId(),
				review.getBrickLinkSetId(),
				review.getRating(),
				review.getComment(),
				review.getCreatedAt());
	}
}

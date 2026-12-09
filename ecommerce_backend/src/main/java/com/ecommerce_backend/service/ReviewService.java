package com.ecommerce_backend.service;

import com.ecommerce_backend.dto.ProductRatingResponse;
import com.ecommerce_backend.dto.ReviewRequest;
import com.ecommerce_backend.dto.ReviewResponse;
import com.ecommerce_backend.entity.Product;
import com.ecommerce_backend.entity.Review;
import com.ecommerce_backend.entity.User;
import com.ecommerce_backend.enums.OrderStatus;
import com.ecommerce_backend.exception.DuplicateResourceException;
import com.ecommerce_backend.exception.ResourceNotFoundException;
import com.ecommerce_backend.repository.OrderItemRepository;
import com.ecommerce_backend.repository.ProductRepository;
import com.ecommerce_backend.repository.ReviewRepository;
import com.ecommerce_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderItemRepository orderItemRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         ProductRepository productRepository,
                         UserRepository userRepository,
                         OrderItemRepository orderItemRepository) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional
    public ReviewResponse addReview(String email, Long productId, ReviewRequest request) {
        User user = findUser(email);
        Product product = findProduct(productId);

        if (!orderItemRepository.existsByOrderUserIdAndProductIdAndOrderStatus(
                user.getId(), productId, OrderStatus.DELIVERED)) {
            throw new IllegalArgumentException("You can review only products from delivered orders.");
        }

        if (reviewRepository.existsByUserIdAndProductId(user.getId(), productId)) {
            throw new DuplicateResourceException("You have already reviewed this product.");
        }

        Review review = new Review(user, product, request.rating(), trimComment(request.comment()));
        return toResponse(reviewRepository.save(review));
    }

    @Transactional
    public ReviewResponse updateReview(String email, Long productId, ReviewRequest request) {
        User user = findUser(email);
        Review review = reviewRepository.findByUserIdAndProductId(user.getId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found."));

        review.update(request.rating(), trimComment(request.comment()));
        return toResponse(reviewRepository.save(review));
    }

    @Transactional
    public void deleteReview(String email, Long productId) {
        User user = findUser(email);
        Review review = reviewRepository.findByUserIdAndProductId(user.getId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found."));
        reviewRepository.delete(review);
    }

    @Transactional(readOnly = true)
    public ProductRatingResponse getProductReviews(Long productId) {
        findProduct(productId);
        List<ReviewResponse> reviews = reviewRepository
                .findByProductIdOrderByCreatedAtDesc(productId)
                .stream()
                .map(this::toResponse)
                .toList();

        long reviewCount = reviews.size();
        double average = reviewCount == 0
                ? 0.0
                : reviews.stream().mapToInt(ReviewResponse::rating).average().orElse(0.0);

        double roundedAverage = Math.round(average * 10.0) / 10.0;
        return new ProductRatingResponse(roundedAverage, reviewCount, reviews);
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated customer not found."));
    }

    private Product findProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
    }

    private String trimComment(String comment) {
        return comment == null ? null : comment.trim();
    }

    private ReviewResponse toResponse(Review review) {
        User user = review.getUser();
        return new ReviewResponse(
                review.getId(),
                review.getProduct().getId(),
                user.getFirstName() + " " + user.getLastName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}

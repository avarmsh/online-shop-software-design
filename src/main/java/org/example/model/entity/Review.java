package org.example.model.entity;

import java.time.LocalDateTime;
import org.example.model.exception.ValidationException;
import org.example.model.vo.PublicReview;
import org.example.model.vo.Rating;

/** A review and rating of one buyer for one product. */
public class Review {

    public static final int MAX_COMMENT_LENGTH = 500;

    private final String id;
    private final String productId;
    private final String customerId;
    private final Rating rating;
    private final String comment;
    private final LocalDateTime createdAt;

    public Review(String id, String productId, String customerId, Rating rating, String comment,
                  LocalDateTime createdAt) {
        if (comment == null || comment.isBlank()) {
            throw new ValidationException("Review text must not be empty");
        }
        if (comment.length() > MAX_COMMENT_LENGTH) {
            throw new ValidationException("Review text must have at most " + MAX_COMMENT_LENGTH + " characters");
        }
        this.id = id;
        this.productId = productId;
        this.customerId = customerId;
        this.rating = rating;
        this.comment = comment.trim();
        this.createdAt = createdAt;
    }

    public PublicReview toPublicReview(String authorAlias) {
        return new PublicReview(authorAlias, rating.value(), comment, createdAt);
    }

    public String getId() {
        return id;
    }

    public String getProductId() {
        return productId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public Rating getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

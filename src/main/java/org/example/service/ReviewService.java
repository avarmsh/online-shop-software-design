package org.example.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.example.model.entity.Customer;
import org.example.model.entity.Product;
import org.example.model.entity.Review;
import org.example.model.exception.PurchaseRequiredException;
import org.example.model.vo.PublicReview;
import org.example.model.vo.Rating;

/** Adding reviews (buyers only) and showing public reviews. */
public class ReviewService {

    private final AccessGuard access;
    private final UserReader users;
    private final ProductLookup productLookup;
    private final PurchaseHistory purchaseHistory;
    private final List<Review> reviews = new ArrayList<>();
    private final IdGenerator ids = new IdGenerator("R");

    public ReviewService(AccessGuard access, UserReader users, ProductLookup productLookup,
                         PurchaseHistory purchaseHistory) {
        this.access = access;
        this.users = users;
        this.productLookup = productLookup;
        this.purchaseHistory = purchaseHistory;
    }

    public Review addReview(String sessionId, String productId, int ratingValue, String comment) {
        Customer customer = access.requireCustomer(sessionId);
        Product product = productLookup.getProduct(productId);
        if (!purchaseHistory.hasPurchased(customer.getId(), productId)) {
            throw new PurchaseRequiredException();
        }
        Review review = new Review(ids.next(), productId, customer.getId(), Rating.of(ratingValue), comment,
                LocalDateTime.now());
        reviews.add(review);
        product.recordRating(review.getRating());
        return review;
    }

    public List<PublicReview> getPublicReviews(String productId) {
        productLookup.getProduct(productId);
        return reviews.stream()
                .filter(r -> r.getProductId().equals(productId))
                .map(r -> r.toPublicReview(users.getById(r.getCustomerId()).displayAlias()))
                .toList();
    }
}
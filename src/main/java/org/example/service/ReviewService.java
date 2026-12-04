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

    private final UserService userService;
    private final ProductService productService;
    private final OrderService orderService;
    private final List<Review> reviews = new ArrayList<>();
    private final IdGenerator ids = new IdGenerator("R");

    public ReviewService(UserService userService, ProductService productService, OrderService orderService) {
        this.userService = userService;
        this.productService = productService;
        this.orderService = orderService;
    }

    public Review addReview(String sessionId, String productId, int ratingValue, String comment) {
        Customer customer = userService.requireCustomer(sessionId);
        Product product = productService.getProduct(productId);
        Review review = new Review(ids.next(), productId, customer.getId(), Rating.of(ratingValue), comment,
                LocalDateTime.now());
        if (!orderService.hasPurchased(customer.getId(), productId)) {
            throw new PurchaseRequiredException();
        }
        reviews.add(review);
        product.recordRating(review.getRating());
        return review;
    }

    public List<PublicReview> getPublicReviews(String productId) {
        productService.getProduct(productId);
        return reviews.stream()
                .filter(r -> r.getProductId().equals(productId))
                .map(r -> r.toPublicReview(userService.getById(r.getCustomerId()).displayAlias()))
                .toList();
    }
}

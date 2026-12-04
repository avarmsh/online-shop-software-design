package org.example.model.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.example.model.exception.InsufficientStockException;
import org.example.model.exception.NegativeStockException;
import org.example.model.exception.UnavailableProductException;
import org.example.model.vo.Money;
import org.example.model.vo.ProductDetails;
import org.example.model.vo.Quantity;
import org.example.model.vo.Rating;

/** A product with price, stock, rating and sales count. */
public class Product {

    private final String id;
    private final LocalDateTime createdAt;
    private ProductDetails details;
    private boolean active = true;
    private int ratingSum;
    private int ratingCount;
    private int salesCount;

    public Product(String id, ProductDetails details, LocalDateTime createdAt) {
        this.id = id;
        this.details = details;
        this.createdAt = createdAt;
    }

    public void update(ProductDetails newDetails) {
        this.details = newDetails;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean isAvailableFor(Quantity quantity) {
        return active && details.stock() >= quantity.value();
    }

    public void ensureStockFor(Quantity quantity) {
        if (!active) {
            throw new UnavailableProductException(details.name());
        }
        if (quantity.value() > details.stock()) {
            throw new InsufficientStockException(details.name(), details.stock());
        }
    }

    public void changeStock(int change) {
        int newStock = details.stock() + change;
        if (newStock < 0) {
            throw new NegativeStockException(details.stock(), change);
        }
        this.details = details.withStock(newStock);
    }

    public void recordRating(Rating rating) {
        ratingSum += rating.value();
        ratingCount++;
    }

    public void recordSale(Quantity quantity) {
        salesCount += quantity.value();
    }

    public double averageRating() {
        return ratingCount == 0 ? 0.0 : (double) ratingSum / ratingCount;
    }

    public boolean matchesPhrase(String phrase) {
        return contains(details.name(), phrase)
                || contains(details.description(), phrase)
                || contains(details.brand(), phrase);
    }

    private boolean contains(String text, String needle) {
        return text.toLowerCase(Locale.ROOT).contains(needle.trim().toLowerCase(Locale.ROOT));
    }

    public String getId() {
        return id;
    }

    public ProductDetails getDetails() {
        return details;
    }

    public String getName() {
        return details.name();
    }

    public String getBrand() {
        return details.brand();
    }

    public Money getPrice() {
        return details.price();
    }

    public int getStock() {
        return details.stock();
    }

    public String getCategoryId() {
        return details.categoryId();
    }

    public List<String> getImageUrls() {
        return details.imageUrls();
    }

    public boolean isActive() {
        return active;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    public int getSalesCount() {
        return salesCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

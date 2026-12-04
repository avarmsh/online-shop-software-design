package org.example.model.enums;

import java.util.Comparator;
import org.example.model.entity.Product;

/** Sort options for products, each with its own comparator. */
public enum ProductSortOption {
    CHEAPEST(Comparator.comparing(Product::getPrice)),
    MOST_EXPENSIVE(Comparator.comparing(Product::getPrice).reversed()),
    NEWEST(Comparator.comparing(Product::getCreatedAt).reversed()),
    MOST_POPULAR(Comparator.comparingInt(Product::getSalesCount).reversed()),
    TOP_RATED(Comparator.comparingDouble(Product::averageRating).reversed());

    private final Comparator<Product> comparator;

    ProductSortOption(Comparator<Product> comparator) {
        this.comparator = comparator;
    }

    public Comparator<Product> comparator() {
        return comparator;
    }
}

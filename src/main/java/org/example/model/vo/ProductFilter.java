package org.example.model.vo;

import java.util.Optional;
import org.example.model.entity.Product;
import org.example.model.exception.ValidationException;

/** Filter criteria for products (category, price, brand, rating, availability). */
public record ProductFilter(Optional<String> categoryId, Optional<Money> minPrice, Optional<Money> maxPrice,
                            Optional<String> brand, Optional<Rating> minRating, boolean availableOnly) {

    public ProductFilter {
        if (categoryId == null || minPrice == null || maxPrice == null || brand == null || minRating == null) {
            throw new ValidationException("Absent criteria must be Optional.empty()");
        }
        if (minPrice.map(Money::isNegative).orElse(false) || maxPrice.map(Money::isNegative).orElse(false)) {
            throw new ValidationException("Prices must not be negative");
        }
        if (minPrice.isPresent() && maxPrice.isPresent() && minPrice.get().compareTo(maxPrice.get()) > 0) {
            throw new ValidationException("Minimum price must not be greater than maximum price");
        }
    }

    public static ProductFilter none() {
        return new ProductFilter(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), false);
    }

    public boolean matches(Product product) {
        return matchesCategory(product)
                && matchesPrice(product)
                && matchesBrand(product)
                && matchesRating(product)
                && (!availableOnly || product.getStock() > 0);
    }

    private boolean matchesCategory(Product product) {
        return categoryId.map(id -> id.equals(product.getCategoryId())).orElse(true);
    }

    private boolean matchesPrice(Product product) {
        boolean aboveMin = minPrice.map(min -> product.getPrice().compareTo(min) >= 0).orElse(true);
        boolean belowMax = maxPrice.map(max -> product.getPrice().compareTo(max) <= 0).orElse(true);
        return aboveMin && belowMax;
    }

    private boolean matchesBrand(Product product) {
        return brand.map(b -> b.equalsIgnoreCase(product.getBrand())).orElse(true);
    }

    private boolean matchesRating(Product product) {
        return minRating.map(r -> product.averageRating() >= r.value()).orElse(true);
    }
}

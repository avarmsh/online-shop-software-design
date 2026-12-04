package org.example.model.vo;

import java.util.List;
import org.example.model.exception.ValidationException;

/** Editable product information; it keeps only the category id, not the category itself. */
public record ProductDetails(String name, String description, String brand, Money price, int stock,
                             String categoryId, List<String> imageUrls) {

    public ProductDetails {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Product name must not be empty");
        }
        if (price == null || price.isNegative()) {
            throw new ValidationException("Product price must not be negative");
        }
        if (stock < 0) {
            throw new ValidationException("Product stock must not be negative");
        }
        if (categoryId == null || categoryId.isBlank()) {
            throw new ValidationException("Product must have a category");
        }
        description = description == null ? "" : description;
        brand = brand == null ? "" : brand;
        imageUrls = imageUrls == null ? List.of() : List.copyOf(imageUrls);
    }

    public ProductDetails withStock(int newStock) {
        return new ProductDetails(name, description, brand, price, newStock, categoryId, imageUrls);
    }
}

package org.example.cli;

import java.util.List;
import org.example.model.entity.Product;
import org.example.model.exception.NotFoundException;
import org.example.service.ProductService;

/** Product texts for the terminal (needs the category name, so it asks ProductService). */
class ProductTexts {

    private final ProductService products;

    ProductTexts(ProductService products) {
        this.products = products;
    }

    String line(Product product) {
        return product.getName() + " | " + product.getPrice() + " | " + CliFormatter.ratingText(product)
                + " | " + categoryName(product);
    }

    String adminLine(Product product) {
        return product.getId() + " | " + product.getName() + " | " + product.getPrice()
                + " | stock " + product.getStock() + " | " + (product.isActive() ? "active" : "inactive");
    }

    String details(Product product) {
        return "Name: " + product.getName() + "\n"
                + "Description: " + CliFormatter.dash(product.getDetails().description()) + "\n"
                + "Brand: " + CliFormatter.dash(product.getBrand()) + "\n"
                + "Price: " + product.getPrice() + "\n"
                + "Stock: " + product.getStock() + "\n"
                + "Category: " + categoryName(product) + "\n"
                + "Rating: " + CliFormatter.ratingText(product) + "\n"
                + "Images: " + imageText(product.getImageUrls());
    }

    private String categoryName(Product product) {
        try {
            return products.getCategory(product.getCategoryId()).getName();
        } catch (NotFoundException e) {
            return "-";
        }
    }

    private String imageText(List<String> imageUrls) {
        return imageUrls.isEmpty() ? "-" : String.join(", ", imageUrls);
    }
}

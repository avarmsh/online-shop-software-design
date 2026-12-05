package org.example.service;

import java.util.List;
import org.example.model.entity.Category;
import org.example.model.entity.Product;
import org.example.model.vo.ProductDetails;

/** Management side of the catalog: what only the admin side needs. */
public interface ProductAdministration {

    // TODO: createCategory has no admin check yet; fix it in a separate "fix:" commit.
    Category createCategory(String name);

    Product createProduct(String sessionId, ProductDetails details);

    Product updateProduct(String sessionId, String productId, ProductDetails details);

    void deactivateProduct(String sessionId, String productId);

    /** All products, also the inactive ones. */
    List<Product> getAllProducts(String sessionId);
}
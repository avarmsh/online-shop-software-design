package org.example.service;

import java.util.List;
import org.example.model.entity.Category;
import org.example.model.entity.Product;
import org.example.model.enums.ProductSortOption;
import org.example.model.vo.ProductFilter;

/** Read side of the catalog: browsing, search, filter, sort and categories. */
public interface ProductCatalog extends ProductLookup {

    List<Product> getActiveProducts();

    List<Product> search(String phrase);

    List<Product> filterAndSort(ProductFilter filter, ProductSortOption sortOption);

    List<Category> getActiveCategories();

    List<Product> getActiveProductsByCategory(String categoryId);

    Category getCategory(String categoryId);
}
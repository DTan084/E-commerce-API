package com.ecommerce.api.repository;

import com.ecommerce.api.dto.request.ProductSearchRequest;
import com.ecommerce.api.dto.response.ProductResponse;
import org.jooq.DSLContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ProductSearchRepositoryTest {

    @Autowired
    private ProductSearchRepository repository;

    @Autowired
    private DSLContext dsl;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM products");
        jdbcTemplate.update("DELETE FROM categories");

        insertCategory(101L, "Electronics", false);
        insertCategory(102L, "Books", false);
        insertCategory(103L, "Hidden", true);

        insertProduct(1001L, "Alpha Laptop", new BigDecimal("1200.00"), 5, 101L, false);
        insertProduct(1002L, "Budget Phone", new BigDecimal("500.00"), 10, 101L, false);
        insertProduct(1003L, "Java Book", new BigDecimal("50.00"), 20, 102L, false);
        insertProduct(1004L, "Deleted Product", new BigDecimal("10.00"), 1, 102L, true);
        insertProduct(1005L, "Hidden Category Product", new BigDecimal("20.00"), 1, 103L, false);
    }

    @Test
    void shouldFilterByNameCategoryAndPriceRange() {
        ProductSearchRequest request = request();
        request.setName("PHONE");
        request.setCategoryId(101L);
        request.setMinPrice(new BigDecimal("400.00"));
        request.setMaxPrice(new BigDecimal("600.00"));

        Page<ProductResponse> result = repository.search(request);

        assertEquals(1, result.getTotalElements());
        assertAll(
                () -> assertEquals("Budget Phone", result.getContent().get(0).getName()),
                () -> assertEquals(101L, result.getContent().get(0).getCategoryId()),
                () -> assertEquals("Electronics", result.getContent().get(0).getCategoryName())
        );
    }

    @Test
    void shouldSupportOneSidedPriceRanges() {
        ProductSearchRequest minimumRequest = request();
        minimumRequest.setMinPrice(new BigDecimal("1000.00"));

        ProductSearchRequest maximumRequest = request();
        maximumRequest.setMaxPrice(new BigDecimal("60.00"));

        assertEquals(
                "Alpha Laptop",
                repository.search(minimumRequest).getContent().get(0).getName());
        assertEquals(
                "Java Book",
                repository.search(maximumRequest).getContent().get(0).getName());
    }

    @Test
    void shouldFilterByMultipleCategoryIdsAndKeepSingleCategoryCompatible() {
        ProductSearchRequest multipleCategoriesRequest = request();
        multipleCategoriesRequest.setCategoryIds(List.of(101L, 102L));

        ProductSearchRequest combinedRequest = request();
        combinedRequest.setCategoryId(101L);
        combinedRequest.setCategoryIds(List.of(102L));

        Page<ProductResponse> multipleCategories = repository.search(multipleCategoriesRequest);
        Page<ProductResponse> combinedCategories = repository.search(combinedRequest);

        assertAll(
                () -> assertEquals(3, multipleCategories.getTotalElements()),
                () -> assertEquals(3, combinedCategories.getTotalElements()),
                () -> assertTrue(multipleCategories.getContent().stream()
                        .allMatch(product -> List.of(101L, 102L).contains(product.getCategoryId())))
        );
    }

    @Test
    void shouldExcludeDeletedProductsAndCategories() {
        Page<ProductResponse> result = repository.search(request());

        assertEquals(3, result.getTotalElements());
        assertFalse(result.getContent().stream()
                .anyMatch(product -> product.getName().equals("Deleted Product")));
        assertFalse(result.getContent().stream()
                .anyMatch(product -> product.getName().equals("Hidden Category Product")));
    }

    @Test
    void shouldPaginateAndSortUsingWhitelistedFields() {
        ProductSearchRequest firstPageRequest = request();
        firstPageRequest.setSize(2);
        firstPageRequest.setSortBy("price");
        firstPageRequest.setDirection("desc");

        Page<ProductResponse> firstPage = repository.search(firstPageRequest);

        ProductSearchRequest secondPageRequest = request();
        secondPageRequest.setPage(1);
        secondPageRequest.setSize(2);
        secondPageRequest.setSortBy("price");
        secondPageRequest.setDirection("desc");

        Page<ProductResponse> secondPage = repository.search(secondPageRequest);

        ProductSearchRequest categorySortRequest = request();
        categorySortRequest.setSortBy("categoryName");
        Page<ProductResponse> categorySorted = repository.search(categorySortRequest);

        assertAll(
                () -> assertEquals(3, firstPage.getTotalElements()),
                () -> assertEquals(2, firstPage.getContent().size()),
                () -> assertEquals("Alpha Laptop", firstPage.getContent().get(0).getName()),
                () -> assertEquals("Budget Phone", firstPage.getContent().get(1).getName()),
                () -> assertTrue(firstPage.getSort().getOrderFor("price").isDescending()),
                () -> assertEquals("Java Book", secondPage.getContent().get(0).getName()),
                () -> assertEquals("Java Book", categorySorted.getContent().get(0).getName())
        );
    }

    @Test
    void shouldFallbackToIdSortingAndProvideDslContext() {
        ProductSearchRequest request = request();
        request.setSortBy("unsupportedField");
        request.setDirection("desc");

        Page<ProductResponse> result = repository.search(request);

        assertNotNull(dsl);
        assertNotNull(result.getSort().getOrderFor("id"));
        assertEquals(1003L, result.getContent().get(0).getId());
        assertEquals(1002L, result.getContent().get(1).getId());
        assertEquals(1001L, result.getContent().get(2).getId());
    }

    private ProductSearchRequest request() {
        return new ProductSearchRequest();
    }

    private void insertCategory(Long id, String name, boolean deleted) {
        jdbcTemplate.update(
                "INSERT INTO categories (id, name, description, created_at, deleted) VALUES (?, ?, ?, CURRENT_TIMESTAMP, ?)",
                id, name, name + " description", deleted);
    }

    private void insertProduct(
            Long id,
            String name,
            BigDecimal price,
            int stockQuantity,
            Long categoryId,
            boolean deleted) {
        jdbcTemplate.update(
                "INSERT INTO products (id, name, description, price, stock_quantity, category_id, created_at, deleted) "
                        + "VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, ?)",
                id, name, name + " description", price, stockQuantity, categoryId, deleted);
    }
}

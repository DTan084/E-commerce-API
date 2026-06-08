package com.ecommerce.api.mapper;

import com.ecommerce.api.dto.request.ProductRequest;
import com.ecommerce.api.dto.response.ProductResponse;
import com.ecommerce.api.entity.Category;
import com.ecommerce.api.entity.Product;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductMapperTest {

    private final ProductMapper mapper = Mappers.getMapper(ProductMapper.class);

    @Test
    void shouldFlattenCategoryAndHandleNull() {
        Category category = Category.builder().id(2L).name("Electronics").build();
        Product product = Product.builder()
                .id(1L)
                .name("Laptop")
                .description("Portable computer")
                .price(new BigDecimal("1200.00"))
                .stockQuantity(5)
                .category(category)
                .build();

        ProductResponse response = mapper.toResponse(product);

        assertNull(mapper.toResponse(null));
        assertAll(
                () -> assertEquals(1L, response.getId()),
                () -> assertEquals("Laptop", response.getName()),
                () -> assertEquals(new BigDecimal("1200.00"), response.getPrice()),
                () -> assertEquals(2L, response.getCategoryId()),
                () -> assertEquals("Electronics", response.getCategoryName())
        );
    }

    @Test
    void shouldCreateAndUpdateUsingResolvedCategory() {
        Category category = Category.builder().id(2L).name("Electronics").build();
        ProductRequest request = new ProductRequest(
                "Phone", "Smart phone", new BigDecimal("500.00"), 10, 2L);

        Product created = mapper.toEntity(request, category);
        assertAll(
                () -> assertEquals("Phone", created.getName()),
                () -> assertSame(category, created.getCategory()),
                () -> assertNull(created.getId())
        );

        Product existing = Product.builder()
                .id(7L)
                .name("Old")
                .price(BigDecimal.ONE)
                .stockQuantity(1)
                .category(Category.builder().id(3L).build())
                .deleted(true)
                .build();

        mapper.updateEntity(request, category, existing);

        assertAll(
                () -> assertEquals(7L, existing.getId()),
                () -> assertTrue(existing.isDeleted()),
                () -> assertEquals("Phone", existing.getName()),
                () -> assertEquals(new BigDecimal("500.00"), existing.getPrice()),
                () -> assertSame(category, existing.getCategory())
        );
    }
}

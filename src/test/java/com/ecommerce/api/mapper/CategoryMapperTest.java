package com.ecommerce.api.mapper;

import com.ecommerce.api.dto.request.CategoryRequest;
import com.ecommerce.api.entity.Category;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CategoryMapperTest {

    private final CategoryMapper mapper = Mappers.getMapper(CategoryMapper.class);

    @Test
    void shouldMapCategoryAndHandleNull() {
        Category category = Category.builder()
                .id(1L)
                .name("Electronics")
                .description("Devices")
                .build();

        assertNull(mapper.toResponse(null));
        assertAll(
                () -> assertEquals(1L, mapper.toResponse(category).getId()),
                () -> assertEquals("Electronics", mapper.toResponse(category).getName()),
                () -> assertEquals("Devices", mapper.toResponse(category).getDescription())
        );
    }

    @Test
    void shouldCreateAndUpdateWithoutOverwritingEntityMetadata() {
        Category created = mapper.toEntity(new CategoryRequest("Books", "Reading"));
        assertAll(
                () -> assertEquals("Books", created.getName()),
                () -> assertEquals("Reading", created.getDescription()),
                () -> assertNull(created.getId())
        );

        Category existing = Category.builder()
                .id(9L)
                .name("Old")
                .description("Old description")
                .deleted(true)
                .build();
        LocalDateTime createdAt = LocalDateTime.of(2026, 1, 1, 10, 0);
        LocalDateTime updatedAt = LocalDateTime.of(2026, 1, 2, 10, 0);
        existing.setCreatedAt(createdAt);
        existing.setUpdatedAt(updatedAt);

        mapper.updateEntity(new CategoryRequest("New", "New description"), existing);

        assertAll(
                () -> assertEquals(9L, existing.getId()),
                () -> assertEquals(createdAt, existing.getCreatedAt()),
                () -> assertEquals(updatedAt, existing.getUpdatedAt()),
                () -> assertTrue(existing.isDeleted()),
                () -> assertEquals("New", existing.getName()),
                () -> assertEquals("New description", existing.getDescription())
        );
    }
}

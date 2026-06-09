package com.ecommerce.api.repository;

import com.ecommerce.api.dto.request.ProductSearchRequest;
import com.ecommerce.api.dto.response.ProductResponse;
import com.ecommerce.api.jooq.tables.Categories;
import com.ecommerce.api.jooq.tables.Products;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.SortField;
import org.jooq.impl.DSL;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Repository
public class ProductSearchRepository {

    private static final Products PRODUCTS = Products.PRODUCTS.as("p");
    private static final Categories CATEGORIES = Categories.CATEGORIES.as("c");

    private static final Map<String, Field<?>> SORT_FIELDS = Map.of(
            "id", PRODUCTS.ID,
            "name", PRODUCTS.NAME,
            "price", PRODUCTS.PRICE,
            "stockQuantity", PRODUCTS.STOCK_QUANTITY,
            "categoryName", CATEGORIES.NAME
    );

    private final DSLContext dsl;

    public ProductSearchRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public Page<ProductResponse> search(ProductSearchRequest request) {
        String sortProperty = resolveSortProperty(request.getSortBy());
        Sort.Direction direction = "desc".equalsIgnoreCase(request.getDirection())
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(
                request.getPage(),
                request.getSize(),
                Sort.by(direction, sortProperty));
        Condition condition = buildCondition(request);

        List<ProductResponse> products = dsl
                .select(
                        PRODUCTS.ID,
                        PRODUCTS.NAME,
                        PRODUCTS.DESCRIPTION,
                        PRODUCTS.PRICE,
                        PRODUCTS.STOCK_QUANTITY,
                        CATEGORIES.ID,
                        CATEGORIES.NAME)
                .from(PRODUCTS)
                .join(CATEGORIES).on(PRODUCTS.CATEGORY_ID.eq(CATEGORIES.ID))
                .where(condition)
                .orderBy(resolveSort(sortProperty, direction))
                .limit(pageable.getPageSize())
                .offset((int) pageable.getOffset())
                .fetch(record -> new ProductResponse(
                        record.get(PRODUCTS.ID),
                        record.get(PRODUCTS.NAME),
                        record.get(PRODUCTS.DESCRIPTION),
                        record.get(PRODUCTS.PRICE),
                        record.get(PRODUCTS.STOCK_QUANTITY),
                        record.get(CATEGORIES.ID),
                        record.get(CATEGORIES.NAME)
                ));

        int total = dsl
                .selectCount()
                .from(PRODUCTS)
                .join(CATEGORIES).on(PRODUCTS.CATEGORY_ID.eq(CATEGORIES.ID))
                .where(condition)
                .fetchOne(0, int.class);

        return new PageImpl<>(products, pageable, total);
    }

    private Condition buildCondition(ProductSearchRequest request) {
        Condition condition = PRODUCTS.DELETED.isFalse()
                .and(CATEGORIES.DELETED.isFalse());

        if (StringUtils.hasText(request.getName())) {
            String namePattern = "%" + request.getName().toLowerCase(Locale.ROOT) + "%";
            condition = condition.and(DSL.lower(PRODUCTS.NAME).like(namePattern));
        }
        Set<Long> categoryIds = new LinkedHashSet<>();
        categoryIds.addAll(request.getCategoryIds());
        if (!categoryIds.isEmpty()) {
            condition = condition.and(CATEGORIES.ID.in(categoryIds));
        }
        if (request.getMinPrice() != null) {
            condition = condition.and(PRODUCTS.PRICE.ge(request.getMinPrice()));
        }
        if (request.getMaxPrice() != null) {
            condition = condition.and(PRODUCTS.PRICE.le(request.getMaxPrice()));
        }

        return condition;
    }

    private String resolveSortProperty(String requestedSort) {
        return requestedSort != null && SORT_FIELDS.containsKey(requestedSort)
                ? requestedSort
                : "id";
    }

    private SortField<?> resolveSort(String sortProperty, Sort.Direction direction) {
        Field<?> sortField = SORT_FIELDS.get(sortProperty);
        return direction.isDescending() ? sortField.desc() : sortField.asc();
    }
}

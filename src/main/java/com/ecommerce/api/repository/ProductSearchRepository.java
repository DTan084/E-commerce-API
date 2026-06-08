package com.ecommerce.api.repository;

import com.ecommerce.api.dto.request.ProductSearchRequest;
import com.ecommerce.api.dto.response.ProductResponse;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.SortField;
import org.jooq.Table;
import org.jooq.impl.DSL;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Repository
public class ProductSearchRepository {

    private static final Table<?> PRODUCTS =
            DSL.table(DSL.unquotedName("products")).as(DSL.unquotedName("p"));
    private static final Table<?> CATEGORIES =
            DSL.table(DSL.unquotedName("categories")).as(DSL.unquotedName("c"));

    private static final Field<Long> PRODUCT_ID = DSL.field(DSL.unquotedName("p", "id"), Long.class);
    private static final Field<String> PRODUCT_NAME = DSL.field(DSL.unquotedName("p", "name"), String.class);
    private static final Field<String> PRODUCT_DESCRIPTION =
            DSL.field(DSL.unquotedName("p", "description"), String.class);
    private static final Field<BigDecimal> PRODUCT_PRICE =
            DSL.field(DSL.unquotedName("p", "price"), BigDecimal.class);
    private static final Field<Integer> PRODUCT_STOCK =
            DSL.field(DSL.unquotedName("p", "stock_quantity"), Integer.class);
    private static final Field<Long> PRODUCT_CATEGORY_ID =
            DSL.field(DSL.unquotedName("p", "category_id"), Long.class);
    private static final Field<Boolean> PRODUCT_DELETED =
            DSL.field(DSL.unquotedName("p", "deleted"), Boolean.class);

    private static final Field<Long> CATEGORY_ID = DSL.field(DSL.unquotedName("c", "id"), Long.class);
    private static final Field<String> CATEGORY_NAME = DSL.field(DSL.unquotedName("c", "name"), String.class);
    private static final Field<Boolean> CATEGORY_DELETED =
            DSL.field(DSL.unquotedName("c", "deleted"), Boolean.class);

    private static final Map<String, Field<?>> SORT_FIELDS = Map.of(
            "id", PRODUCT_ID,
            "name", PRODUCT_NAME,
            "price", PRODUCT_PRICE,
            "stockQuantity", PRODUCT_STOCK,
            "categoryName", CATEGORY_NAME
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
                        PRODUCT_ID,
                        PRODUCT_NAME,
                        PRODUCT_DESCRIPTION,
                        PRODUCT_PRICE,
                        PRODUCT_STOCK,
                        CATEGORY_ID,
                        CATEGORY_NAME)
                .from(PRODUCTS)
                .join(CATEGORIES).on(PRODUCT_CATEGORY_ID.eq(CATEGORY_ID))
                .where(condition)
                .orderBy(resolveSort(sortProperty, direction))
                .limit(pageable.getPageSize())
                .offset((int) pageable.getOffset())
                .fetch(record -> new ProductResponse(
                        record.get(PRODUCT_ID),
                        record.get(PRODUCT_NAME),
                        record.get(PRODUCT_DESCRIPTION),
                        record.get(PRODUCT_PRICE),
                        record.get(PRODUCT_STOCK),
                        record.get(CATEGORY_ID),
                        record.get(CATEGORY_NAME)
                ));

        int total = dsl
                .selectCount()
                .from(PRODUCTS)
                .join(CATEGORIES).on(PRODUCT_CATEGORY_ID.eq(CATEGORY_ID))
                .where(condition)
                .fetchOne(0, int.class);

        return new PageImpl<>(products, pageable, total);
    }

    private Condition buildCondition(ProductSearchRequest request) {
        Condition condition = PRODUCT_DELETED.isFalse()
                .and(CATEGORY_DELETED.isFalse());

        if (StringUtils.hasText(request.getName())) {
            String namePattern = "%" + request.getName().toLowerCase(Locale.ROOT) + "%";
            condition = condition.and(DSL.lower(PRODUCT_NAME).like(namePattern));
        }
        Set<Long> categoryIds = new LinkedHashSet<>();
        categoryIds.addAll(request.getCategoryIds());
        if (!categoryIds.isEmpty()) {
            condition = condition.and(CATEGORY_ID.in(categoryIds));
        }
        if (request.getMinPrice() != null) {
            condition = condition.and(PRODUCT_PRICE.ge(request.getMinPrice()));
        }
        if (request.getMaxPrice() != null) {
            condition = condition.and(PRODUCT_PRICE.le(request.getMaxPrice()));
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

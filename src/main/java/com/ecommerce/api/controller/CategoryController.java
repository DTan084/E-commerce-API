package com.ecommerce.api.controller;

import com.ecommerce.api.constant.ApiConstants;
import com.ecommerce.api.dto.request.CategoryRequest;
import com.ecommerce.api.dto.response.ApiResponse;
import com.ecommerce.api.dto.response.CategoryResponse;
import com.ecommerce.api.security.Authorities;
import com.ecommerce.api.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories() {
        List<CategoryResponse> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(ApiResponse.success(categories, ApiConstants.CATEGORY_RETRIEVED));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('" + Authorities.CATEGORY_CREATE + "')")
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse category = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(category, ApiConstants.CATEGORY_CREATED));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + Authorities.CATEGORY_UPDATE + "')")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        CategoryResponse category = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(ApiResponse.success(category, ApiConstants.CATEGORY_UPDATED));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + Authorities.CATEGORY_DELETE + "')")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success(null, ApiConstants.CATEGORY_DELETED));
    }
}

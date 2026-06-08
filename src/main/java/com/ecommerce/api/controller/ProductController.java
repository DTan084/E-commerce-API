package com.ecommerce.api.controller;

import com.ecommerce.api.constant.ApiConstants;
import com.ecommerce.api.dto.request.ProductRequest;
import com.ecommerce.api.dto.request.ProductSearchRequest;
import com.ecommerce.api.dto.response.ApiResponse;
import com.ecommerce.api.dto.response.ProductResponse;
import com.ecommerce.api.security.Authorities;
import com.ecommerce.api.service.ProductService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.Explode;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.enums.ParameterStyle;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Parameters;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Page<ProductResponse> products = productService.getAllProducts(page, size, sortBy, direction);
        return ResponseEntity.ok(ApiResponse.success(products, ApiConstants.PRODUCT_RETRIEVED));
    }

    @GetMapping("/search")
    @Parameters({
            @Parameter(name = "categoryIds", description = "Category IDs separated by commas", in = ParameterIn.QUERY, example = "1,2", style = ParameterStyle.FORM, explode = Explode.FALSE, array = @ArraySchema(schema = @Schema(type = "integer", format = "int64")))
    })
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> searchProducts(
            @ParameterObject @ModelAttribute ProductSearchRequest request) {

        Page<ProductResponse> products = productService.getFilteredProducts(request);
        return ResponseEntity.ok(ApiResponse.success(products, ApiConstants.PRODUCT_RETRIEVED));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        ProductResponse product = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.success(product, ApiConstants.PRODUCT_RETRIEVED));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('" + Authorities.PRODUCT_CREATE + "')")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(@Valid @RequestBody ProductRequest request) {
        ProductResponse product = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(product, ApiConstants.PRODUCT_CREATED));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + Authorities.PRODUCT_UPDATE + "')")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        ProductResponse product = productService.updateProduct(id, request);
        return ResponseEntity.ok(ApiResponse.success(product, ApiConstants.PRODUCT_UPDATED));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + Authorities.PRODUCT_DELETE + "')")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success(null, ApiConstants.PRODUCT_DELETED));
    }
}

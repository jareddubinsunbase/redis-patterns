package com.dubin.sample.demo.web;

import com.dubin.sample.demo.service.ProductCatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST example for distributed cache with TTL and invalidation.
 */
@RestController
@RequestMapping("/api/v1/demo/cache")
@Tag(name = "Cache", description = "Distributed cache with TTL and invalidation")
public class CacheDemoController {

    private final ProductCatalogService catalogService;

    public CacheDemoController(ProductCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/products/{sku}")
    @Operation(summary = "Get product (cache-aside demo)")
    public ResponseEntity<Map<String, String>> getProduct(@PathVariable String sku) {
        return catalogService.getProduct(sku)
                .map(value -> ResponseEntity.ok(Map.of("sku", sku, "value", value, "source", "cache-or-db")))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/products/{sku}")
    @Operation(summary = "Invalidate single product cache entry")
    public ResponseEntity<Void> invalidateProduct(@PathVariable String sku) {
        catalogService.invalidateProduct(sku);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/products")
    @Operation(summary = "Invalidate entire product cache prefix")
    public ResponseEntity<Void> invalidateCatalog() {
        catalogService.invalidateCatalog();
        return ResponseEntity.noContent().build();
    }
}

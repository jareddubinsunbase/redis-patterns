package com.dubin.sample.demo.service;

import com.dubin.sample.application.cache.DistributedCachePort;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

/**
 * Example service layer — cache-aside for expensive lookups.
 *
 * <p><strong>Why:</strong> Shows the recommended layering: controller → service → cache port.
 */
@Service
public class ProductCatalogService {

    private final DistributedCachePort cache;

    public ProductCatalogService(DistributedCachePort cache) {
        this.cache = cache;
    }

    public Optional<String> getProduct(String sku) {
        return cache.get("product:" + sku, String.class)
                .or(() -> {
                    // Simulate database load
                    String value = "Product-" + sku;
                    cache.put("product:" + sku, value, Duration.ofMinutes(10));
                    return Optional.of(value);
                });
    }

    public void invalidateProduct(String sku) {
        cache.evict("product:" + sku);
    }

    public void invalidateCatalog() {
        cache.evictByPrefix("product:");
    }
}

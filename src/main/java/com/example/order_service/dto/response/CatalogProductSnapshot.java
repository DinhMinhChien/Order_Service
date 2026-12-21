package com.example.order_service.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record CatalogProductSnapshot(
        String productId,
        String productName,
        String sku,
        String brand,
        BigDecimal price,
        String imageUrl,
        int stock,
        List<CatalogVariantSnapshot> variants
) {
    public CatalogProductSnapshot(
            String productId,
            String productName,
            String sku,
            String brand,
            BigDecimal price,
            String imageUrl,
            int stock) {
        this(productId, productName, sku, brand, price, imageUrl, stock, List.of());
    }
}

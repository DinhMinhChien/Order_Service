package com.example.order_service.dto.response;

import java.math.BigDecimal;
import java.util.Map;

public record CatalogVariantSnapshot(
        String variantId,
        String sku,
        BigDecimal price,
        String imageUrl,
        Map<String, String> options,
        boolean defaultVariant,
        boolean active,
        int stock
) {
}

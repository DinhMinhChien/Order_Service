package com.example.order_service.dto.response;

import java.math.BigDecimal;

public record CartItemResponse(
        String productId,
        String variantId,
        String variantLabel,
        String name,
        String sku,
        String imageUrl,
        BigDecimal unitPrice,
        int quantity,
        int stock,
        boolean selected
) {}

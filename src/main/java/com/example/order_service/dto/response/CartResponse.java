package com.example.order_service.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        List<CartItemResponse> items,
        int count,
        BigDecimal selectedTotal
) {}

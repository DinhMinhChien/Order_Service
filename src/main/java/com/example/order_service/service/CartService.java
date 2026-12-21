package com.example.order_service.service;

import com.example.order_service.dto.request.AddCartItemRequest;
import com.example.order_service.dto.request.UpdateCartItemRequest;
import com.example.order_service.dto.response.CartResponse;

public interface CartService {
    CartResponse getCart(String userId);
    CartResponse addItem(String userId, AddCartItemRequest request);
    CartResponse updateItem(String userId, String variantId, UpdateCartItemRequest request);
    CartResponse removeItem(String userId, String variantId);
    CartResponse removeSelected(String userId);
    CartResponse selectAll(String userId, boolean selected);
    CartResponse refreshStock(String userId);
}

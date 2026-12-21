package com.example.order_service.controller;

import com.example.order_service.common.BaseResponse;
import com.example.order_service.dto.request.AddCartItemRequest;
import com.example.order_service.dto.request.UpdateCartItemRequest;
import com.example.order_service.dto.response.CartResponse;
import com.example.order_service.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/cart")
public class CartController {
    private final CartService cartService;

    @GetMapping
    public ResponseEntity<BaseResponse<CartResponse>> getCart(
            @RequestHeader("X-Keycloak-User-Id") String userId) {
        return ResponseEntity.ok(BaseResponse.ofSuccess(cartService.getCart(userId), "Lấy giỏ hàng thành công"));
    }

    @PostMapping("/items")
    public ResponseEntity<BaseResponse<CartResponse>> addItem(
            @RequestHeader("X-Keycloak-User-Id") String userId,
            @Valid @RequestBody AddCartItemRequest request) {
        return ResponseEntity.ok(BaseResponse.ofSuccess(cartService.addItem(userId, request), "Đã thêm sản phẩm vào giỏ hàng"));
    }

    @PatchMapping("/items/{variantId}")
    public ResponseEntity<BaseResponse<CartResponse>> updateItem(
            @RequestHeader("X-Keycloak-User-Id") String userId,
            @PathVariable String variantId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        return ResponseEntity.ok(BaseResponse.ofSuccess(
                cartService.updateItem(userId, variantId, request), "Đã cập nhật giỏ hàng"));
    }

    @DeleteMapping("/items/{variantId}")
    public ResponseEntity<BaseResponse<CartResponse>> removeItem(
            @RequestHeader("X-Keycloak-User-Id") String userId,
            @PathVariable String variantId) {
        return ResponseEntity.ok(BaseResponse.ofSuccess(
                cartService.removeItem(userId, variantId), "Đã xóa sản phẩm khỏi giỏ hàng"));
    }

    @DeleteMapping("/selected")
    public ResponseEntity<BaseResponse<CartResponse>> removeSelected(
            @RequestHeader("X-Keycloak-User-Id") String userId) {
        return ResponseEntity.ok(BaseResponse.ofSuccess(
                cartService.removeSelected(userId), "Đã xóa sản phẩm đã chọn"));
    }

    @PutMapping("/select-all")
    public ResponseEntity<BaseResponse<CartResponse>> selectAll(
            @RequestHeader("X-Keycloak-User-Id") String userId,
            @RequestParam boolean selected) {
        return ResponseEntity.ok(BaseResponse.ofSuccess(
                cartService.selectAll(userId, selected), "Đã cập nhật lựa chọn"));
    }

    @PostMapping("/validate")
    public ResponseEntity<BaseResponse<CartResponse>> validate(
            @RequestHeader("X-Keycloak-User-Id") String userId) {
        return ResponseEntity.ok(BaseResponse.ofSuccess(
                cartService.refreshStock(userId), "Đã kiểm tra giỏ hàng"));
    }
}

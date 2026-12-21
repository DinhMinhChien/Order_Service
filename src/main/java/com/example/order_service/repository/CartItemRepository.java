package com.example.order_service.repository;

import com.example.order_service.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, String> {
    List<CartItem> findByCartIdAndDeletedFalseOrderByCreatedAtAsc(String cartId);
    Optional<CartItem> findByCartIdAndVariantIdAndDeletedFalse(String cartId, String variantId);
    Optional<CartItem> findByCartIdAndVariantId(String cartId, String variantId);
}

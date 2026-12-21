package com.example.order_service.service.implement;

import com.example.order_service.client.CatalogProductClient;
import com.example.order_service.common.BaseResponse;
import com.example.order_service.dto.request.AddCartItemRequest;
import com.example.order_service.dto.response.CartResponse;
import com.example.order_service.dto.response.CatalogVariantSnapshot;
import com.example.order_service.dto.response.CatalogProductSnapshot;
import com.example.order_service.entity.Cart;
import com.example.order_service.entity.CartItem;
import com.example.order_service.repository.CartItemRepository;
import com.example.order_service.repository.CartRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceImplementTest {
    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private CatalogProductClient catalogProductClient;

    @InjectMocks
    private CartServiceImplement cartService;

    @Test
    void addItemReactivatesSoftDeletedItemInsteadOfInsertingDuplicate() {
        Cart cart = new Cart();
        cart.setId("cart-1");

        CartItem existingItem = new CartItem();
        existingItem.setId("item-1");
        existingItem.setCartId("cart-1");
        existingItem.setProductId("product-1");
        existingItem.setVariantId("product-1");
        existingItem.setQuantity(4);
        existingItem.setStock(8);
        existingItem.setDeleted(true);

        AddCartItemRequest request = new AddCartItemRequest();
        request.setProductId("product-1");
        request.setQuantity(2);

        CatalogProductSnapshot product = new CatalogProductSnapshot(
                "product-1",
                "Product",
                "SKU-1",
                "Brand",
                new BigDecimal("1250"),
                null,
                8
        );
        when(catalogProductClient.getProduct("product-1"))
                .thenReturn(BaseResponse.ofSuccess(product, "ok"));
        when(cartRepository.findByUserIdAndDeletedFalseForUpdate("user-1")).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndVariantId("cart-1", "product-1"))
                .thenReturn(Optional.of(existingItem));
        when(cartItemRepository.findByCartIdAndDeletedFalseOrderByCreatedAtAsc("cart-1"))
                .thenReturn(List.of(existingItem));
        when(cartItemRepository.save(existingItem)).thenReturn(existingItem);

        CartResponse response = cartService.addItem("user-1", request);

        assertFalse(existingItem.getDeleted());
        assertTrue(existingItem.isSelected());
        assertEquals(2, existingItem.getQuantity());
        assertEquals(2, response.count());
        assertEquals(new BigDecimal("2500"), response.selectedTotal());
        verify(cartItemRepository).save(existingItem);
    }

    @Test
    void addItemUsesSelectedVariantAndKeepsVariantsAsSeparateCartLines() {
        Cart cart = new Cart();
        cart.setId("cart-1");
        CatalogProductSnapshot product = new CatalogProductSnapshot(
                "product-1",
                "Shirt",
                "SHIRT",
                "Brand",
                new BigDecimal("100"),
                "product.jpg",
                7,
                List.of(
                        new CatalogVariantSnapshot(
                                "variant-s", "SHIRT-S", new BigDecimal("110"), null,
                                Map.of("Size", "S"), true, true, 3),
                        new CatalogVariantSnapshot(
                                "variant-m", "SHIRT-M", new BigDecimal("120"), "medium.jpg",
                                Map.of("Size", "M"), false, true, 4)));
        when(catalogProductClient.getProduct("product-1"))
                .thenReturn(BaseResponse.ofSuccess(product, "ok"), BaseResponse.ofSuccess(product, "ok"));
        when(cartRepository.findByUserIdAndDeletedFalseForUpdate("user-1"))
                .thenReturn(Optional.of(cart), Optional.of(cart));
        when(cartItemRepository.findByCartIdAndVariantId("cart-1", "variant-m"))
                .thenReturn(Optional.empty());
        when(cartItemRepository.findByCartIdAndVariantId("cart-1", "variant-s"))
                .thenReturn(Optional.empty());
        when(cartItemRepository.findByCartIdAndDeletedFalseOrderByCreatedAtAsc("cart-1"))
                .thenReturn(List.of(), List.of());

        AddCartItemRequest request = new AddCartItemRequest();
        request.setProductId("product-1");
        request.setVariantId("variant-m");
        request.setQuantity(2);

        cartService.addItem("user-1", request);
        request.setVariantId("variant-s");
        request.setQuantity(1);
        cartService.addItem("user-1", request);

        org.mockito.ArgumentCaptor<CartItem> itemCaptor = org.mockito.ArgumentCaptor.forClass(CartItem.class);
        verify(cartItemRepository, org.mockito.Mockito.times(2)).save(itemCaptor.capture());
        List<CartItem> savedItems = itemCaptor.getAllValues();
        CartItem saved = savedItems.getFirst();
        assertEquals("product-1", saved.getProductId());
        assertEquals("variant-m", saved.getVariantId());
        assertEquals("Size: M", saved.getVariantLabelSnapshot());
        assertEquals("SHIRT-M", saved.getSkuSnapshot());
        assertEquals("medium.jpg", saved.getImageUrlSnapshot());
        assertEquals(new BigDecimal("120"), saved.getUnitPriceSnapshot());
        assertEquals(4, saved.getStock());
        assertEquals(List.of("variant-m", "variant-s"),
                savedItems.stream().map(CartItem::getVariantId).toList());
    }

    @Test
    void refreshStockRevalidatesCartAgainstCurrentVariantInventory() {
        Cart cart = new Cart();
        cart.setId("cart-1");
        CartItem item = new CartItem();
        item.setId("item-1");
        item.setCartId("cart-1");
        item.setProductId("product-1");
        item.setVariantId("variant-m");
        item.setQuantity(5);
        item.setStock(10);
        item.setSelected(true);
        CatalogProductSnapshot product = new CatalogProductSnapshot(
                "product-1",
                "Shirt",
                "SHIRT",
                "Brand",
                new BigDecimal("100"),
                "product.jpg",
                3,
                List.of(new CatalogVariantSnapshot(
                        "variant-m", "SHIRT-M", new BigDecimal("120"), null,
                        Map.of("Size", "M"), false, true, 3)));
        when(cartRepository.findByUserIdAndDeletedFalse("user-1")).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndDeletedFalseOrderByCreatedAtAsc("cart-1"))
                .thenReturn(List.of(item));
        when(catalogProductClient.getProduct("product-1"))
                .thenReturn(BaseResponse.ofSuccess(product, "ok"));

        CartResponse response = cartService.refreshStock("user-1");

        assertEquals(3, item.getStock());
        assertEquals(3, item.getQuantity());
        assertEquals(new BigDecimal("120"), item.getUnitPriceSnapshot());
        assertEquals("Size: M", item.getVariantLabelSnapshot());
        assertTrue(item.isSelected());
        assertEquals(new BigDecimal("360"), response.selectedTotal());
    }
}

package com.example.order_service.service.implement;

import com.example.order_service.client.CatalogProductClient;
import com.example.order_service.dto.request.AddCartItemRequest;
import com.example.order_service.dto.request.UpdateCartItemRequest;
import com.example.order_service.dto.response.CartItemResponse;
import com.example.order_service.dto.response.CartResponse;
import com.example.order_service.dto.response.CatalogVariantSnapshot;
import com.example.order_service.dto.response.CatalogProductSnapshot;
import com.example.order_service.entity.Cart;
import com.example.order_service.entity.CartItem;
import com.example.order_service.exception.BusinessException;
import com.example.order_service.repository.CartItemRepository;
import com.example.order_service.repository.CartRepository;
import com.example.order_service.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImplement implements CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CatalogProductClient catalogProductClient;

    @Override
    @Transactional
    public CartResponse getCart(String userId) {
        return toResponse(getOrCreateCart(userId));
    }

    @Override
    @Transactional
    public CartResponse addItem(String userId, AddCartItemRequest request) {
        CatalogProductSnapshot product = fetchProduct(request.getProductId());
        CatalogVariantSnapshot variant = resolveVariant(product, request.getVariantId());
        if (!variant.active()) {
            throw new BusinessException(409, "Biến thể này hiện không được bán");
        }
        int stock = Math.max(0, variant.stock());
        if (stock <= 0) {
            throw new BusinessException("Biến thể đã hết hàng");
        }
        Cart cart = cartRepository.findByUserIdAndDeletedFalseForUpdate(userId)
                .orElseGet(() -> cartRepository.save(createCart(userId)));
        CartItem item = cartItemRepository
                .findByCartIdAndVariantId(cart.getId(), variant.variantId())
                .orElseGet(CartItem::new);
        boolean isNewItem = item.getId() == null;
        boolean wasDeleted = Boolean.TRUE.equals(item.getDeleted());
        if (isNewItem) {
            item.setCartId(cart.getId());
            item.setProductId(product.productId());
            item.setVariantId(variant.variantId());
        }
        int existingQuantity = isNewItem || wasDeleted ? 0 : item.getQuantity();
        int requestedQuantity = existingQuantity + request.getQuantity();
        if (requestedQuantity > stock) {
            requestedQuantity = stock;
        }
        item.setQuantity(requestedQuantity);
        item.setStock(stock);
        item.setProductNameSnapshot(product.productName());
        item.setVariantLabelSnapshot(variantLabel(variant.options()));
        item.setSkuSnapshot(variant.sku() == null ? product.sku() : variant.sku());
        item.setImageUrlSnapshot(variant.imageUrl() == null ? product.imageUrl() : variant.imageUrl());
        item.setUnitPriceSnapshot(variant.price() == null ? product.price() : variant.price());
        item.setDeleted(false);
        item.setSelected(true);
        cartItemRepository.save(item);
        return toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse updateItem(String userId, String variantId, UpdateCartItemRequest request) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cartItemRepository.findByCartIdAndVariantIdAndDeletedFalse(cart.getId(), variantId)
                .orElseThrow(() -> new BusinessException("Biến thể không có trong giỏ hàng"));
        if (request.getQuantity() != null) {
            int quantity = Math.max(1, Math.min(request.getQuantity(), item.getStock()));
            item.setQuantity(quantity);
        }
        if (request.getSelected() != null) {
            item.setSelected(item.getStock() > 0 && request.getSelected());
        }
        cartItemRepository.save(item);
        return toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse removeItem(String userId, String variantId) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cartItemRepository.findByCartIdAndVariantIdAndDeletedFalse(cart.getId(), variantId)
                .orElseThrow(() -> new BusinessException("Biến thể không có trong giỏ hàng"));
        item.setDeleted(true);
        cartItemRepository.save(item);
        return toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse removeSelected(String userId) {
        Cart cart = getOrCreateCart(userId);
        for (CartItem item : cartItemRepository.findByCartIdAndDeletedFalseOrderByCreatedAtAsc(cart.getId())) {
            if (item.isSelected() && item.getStock() > 0) {
                item.setDeleted(true);
                cartItemRepository.save(item);
            }
        }
        return toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse selectAll(String userId, boolean selected) {
        Cart cart = getOrCreateCart(userId);
        for (CartItem item : cartItemRepository.findByCartIdAndDeletedFalseOrderByCreatedAtAsc(cart.getId())) {
            item.setSelected(item.getStock() > 0 && selected);
            cartItemRepository.save(item);
        }
        return toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse refreshStock(String userId) {
        Cart cart = getOrCreateCart(userId);
        Map<String, CatalogProductSnapshot> products = new java.util.HashMap<>();
        for (CartItem item : cartItemRepository.findByCartIdAndDeletedFalseOrderByCreatedAtAsc(cart.getId())) {
            CatalogProductSnapshot product = products.computeIfAbsent(
                    item.getProductId(),
                    this::fetchProduct
            );
            CatalogVariantSnapshot variant = findVariant(product, item.getVariantId());
            int currentStock = variant == null || !variant.active() ? 0 : Math.max(variant.stock(), 0);
            item.setStock(currentStock);
            if (variant != null) {
                item.setUnitPriceSnapshot(variant.price() == null ? product.price() : variant.price());
                item.setSkuSnapshot(variant.sku() == null ? product.sku() : variant.sku());
                item.setImageUrlSnapshot(
                        variant.imageUrl() == null ? product.imageUrl() : variant.imageUrl());
                item.setVariantLabelSnapshot(variantLabel(variant.options()));
            }
            if (currentStock > 0 && item.getQuantity() > currentStock) {
                item.setQuantity(currentStock);
            }
            if (currentStock <= 0) {
                item.setSelected(false);
            }
            cartItemRepository.save(item);
        }
        return toResponse(cart);
    }

    private Cart getOrCreateCart(String userId) {
        return cartRepository.findByUserIdAndDeletedFalse(userId)
                .orElseGet(() -> cartRepository.save(createCart(userId)));
    }

    private Cart createCart(String userId) {
        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setCurrency("VND");
        cart.setDeleted(false);
        return cart;
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItem> items = cartItemRepository.findByCartIdAndDeletedFalseOrderByCreatedAtAsc(cart.getId());
        List<CartItemResponse> responses = items.stream().map(item -> new CartItemResponse(
                item.getProductId(),
                item.getVariantId(),
                item.getVariantLabelSnapshot(),
                item.getProductNameSnapshot(),
                item.getSkuSnapshot(),
                item.getImageUrlSnapshot(),
                item.getUnitPriceSnapshot(),
                item.getQuantity(),
                item.getStock(),
                item.isSelected()
        )).toList();
        int count = responses.stream().mapToInt(CartItemResponse::quantity).sum();
        BigDecimal selectedTotal = responses.stream()
                .filter(CartItemResponse::selected)
                .filter(item -> item.stock() > 0)
                .map(item -> item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(responses, count, selectedTotal);
    }

    private CatalogProductSnapshot fetchProduct(String productId) {
        try {
            var response = catalogProductClient.getProduct(productId);
            if (response == null || response.getMeta() == null || response.getMeta().getCode() != 200) {
                throw new BusinessException(503, "Không thể xác thực thông tin sản phẩm lúc này");
            }
            CatalogProductSnapshot product = response.getData();
            if (product == null) {
                throw new BusinessException(404, "Sản phẩm không tồn tại");
            }
            return product;
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException(503, "Không thể xác thực thông tin sản phẩm lúc này");
        }
    }

    private CatalogVariantSnapshot resolveVariant(CatalogProductSnapshot product, String requestedVariantId) {
        if (product.variants() == null || product.variants().isEmpty()) {
            if (requestedVariantId != null
                    && !requestedVariantId.isBlank()
                    && !requestedVariantId.equals(product.productId())) {
                throw new BusinessException(400, "Biến thể không thuộc sản phẩm này");
            }
            return new CatalogVariantSnapshot(
                    product.productId(),
                    product.sku(),
                    product.price(),
                    product.imageUrl(),
                    Map.of(),
                    true,
                    true,
                    product.stock());
        }
        if (requestedVariantId != null && !requestedVariantId.isBlank()) {
            CatalogVariantSnapshot requested = findVariant(product, requestedVariantId);
            if (requested == null) {
                throw new BusinessException(400, "Biến thể không thuộc sản phẩm này");
            }
            return requested;
        }
        return product.variants().stream()
                .filter(CatalogVariantSnapshot::active)
                .filter(variant -> variant.stock() > 0)
                .filter(CatalogVariantSnapshot::defaultVariant)
                .findFirst()
                .or(() -> product.variants().stream()
                        .filter(CatalogVariantSnapshot::active)
                        .filter(variant -> variant.stock() > 0)
                        .findFirst())
                .orElseGet(() -> product.variants().stream()
                        .filter(CatalogVariantSnapshot::active)
                        .filter(CatalogVariantSnapshot::defaultVariant)
                        .findFirst()
                        .orElseThrow(() -> new BusinessException(409, "Sản phẩm hiện không có biến thể đang bán")));
    }

    private CatalogVariantSnapshot findVariant(CatalogProductSnapshot product, String variantId) {
        if (product.variants() == null || product.variants().isEmpty()) {
            return product.productId().equals(variantId)
                    ? resolveVariant(product, null)
                    : null;
        }
        return product.variants().stream()
                .filter(variant -> variant.variantId().equals(variantId))
                .findFirst()
                .orElse(null);
    }

    private String variantLabel(Map<String, String> options) {
        if (options == null || options.isEmpty()) {
            return null;
        }
        return options.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(String.CASE_INSENSITIVE_ORDER))
                .map(entry -> entry.getKey() + ": " + entry.getValue())
                .collect(java.util.stream.Collectors.joining(" · "));
    }
}

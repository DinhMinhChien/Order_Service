package com.example.order_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Index;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "cart_items",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_cart_items_cart_variant",
                columnNames = {"cart_id", "variant_id"}
        ),
        indexes = @Index(name = "idx_cart_items_product", columnList = "product_id")
)
public class CartItem extends BaseEntity {

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "cart_id", nullable = false, length = 36)
    private String cartId;

    @Column(name = "product_id", nullable = false, length = 36)
    private String productId;

    @Column(name = "variant_id", nullable = false, length = 36)
    private String variantId;

    @Column(name = "variant_label_snapshot", length = 500)
    private String variantLabelSnapshot;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "selected", nullable = false)
    private boolean selected = false;

    @Column(name = "product_name_snapshot")
    private String productNameSnapshot;

    @Column(name = "sku_snapshot", length = 100)
    private String skuSnapshot;

    @Column(name = "image_url_snapshot", length = 2048)
    private String imageUrlSnapshot;

    @Column(name = "unit_price_snapshot", precision = 15, scale = 0)
    private BigDecimal unitPriceSnapshot;

    @Column(name = "stock_snapshot", nullable = false)
    private int stock;
}

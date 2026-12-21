package com.example.order_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "shop_orders",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_shop_orders_order_shop",
                columnNames = {"order_id", "shop_id"}
        ),
        indexes = @Index(
                name = "idx_shop_orders_shop_status_created",
                columnList = "shop_id, status, created_at"
        )
)
public class ShopOrder extends BaseEntity {

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "order_id", nullable = false, length = 36)
    private String orderId;

    @Column(name = "shop_id", nullable = false, length = 36)
    private String shopId;

    @Column(name = "status", nullable = false, length = 40)
    private String status = "PENDING_CONFIRMATION";

    @Column(name = "shipping_method", length = 24)
    private String shippingMethod;

    @Column(name = "carrier", length = 100)
    private String carrier;

    @Column(name = "tracking_number", length = 100)
    private String trackingNumber;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @Column(name = "shipped_at")
    private LocalDateTime shippedAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancel_reason", length = 500)
    private String cancelReason;
}

package com.example.order_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Index;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "orders",
        indexes = {
                @Index(name = "idx_orders_buyer_created", columnList = "buyer_user_id, created_at"),
                @Index(name = "idx_orders_status_created", columnList = "status, created_at")
        }
)
public class Order extends BaseEntity {

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "order_code", nullable = false, unique = true, length = 40)
    private String orderCode;

    @Column(name = "buyer_user_id", nullable = false, length = 36)
    private String buyerUserId;

    @Column(name = "recipient_name", nullable = false, length = 120)
    private String recipientName;

    @Column(name = "recipient_phone", nullable = false, length = 32)
    private String recipientPhone;

    @Column(name = "province_code", length = 20)
    private String provinceCode;

    @Column(name = "province_name", nullable = false, length = 120)
    private String provinceName;

    @Column(name = "ward_code", length = 32)
    private String wardCode;

    @Column(name = "ward_name", nullable = false, length = 150)
    private String wardName;

    @Column(name = "detail_address", nullable = false, length = 512)
    private String detailAddress;

    @Column(name = "status", nullable = false, length = 40)
    private String status = "WAITING_STOCK";

    @Column(name = "payment_method", nullable = false, length = 24)
    private String paymentMethod = "COD";

    @Column(name = "payment_status", nullable = false, length = 32)
    private String paymentStatus = "PENDING_COLLECTION";

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "VND";

    @Column(name = "subtotal", nullable = false, precision = 15, scale = 0)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "discount_amount", nullable = false, precision = 15, scale = 0)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "shipping_fee", nullable = false, precision = 15, scale = 0)
    private BigDecimal shippingFee = BigDecimal.valueOf(30000);

    @Column(name = "total_amount", nullable = false, precision = 15, scale = 0)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "promotion_id", length = 64)
    private String promotionId;

    @Column(name = "promotion_code_snapshot", length = 64)
    private String promotionCodeSnapshot;

    @Column(name = "promotion_name_snapshot", length = 150)
    private String promotionNameSnapshot;

    @Column(name = "note", length = 1000)
    private String note;

    @Column(name = "cancel_reason", length = 500)
    private String cancelReason;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;
}

package com.example.order_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "order_status_history",
        indexes = {
                @Index(name = "idx_order_history_order_created", columnList = "order_id, created_at"),
                @Index(name = "idx_order_history_shop_order_created", columnList = "shop_order_id, created_at")
        }
)
public class OrderStatusHistory extends BaseEntity {

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "order_id", nullable = false, length = 36)
    private String orderId;

    @Column(name = "shop_order_id", length = 36)
    private String shopOrderId;

    @Column(name = "from_status", length = 40)
    private String fromStatus;

    @Column(name = "to_status", nullable = false, length = 40)
    private String toStatus;

    @Column(name = "actor_user_id", columnDefinition = "CHAR(36)")
    private String actorUserId;

    @Column(name = "actor_role", length = 24)
    private String actorRole;

    @Column(name = "note", length = 1000)
    private String note;
}

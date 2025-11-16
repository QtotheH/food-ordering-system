package com.food.ordering.system.restaurant.service.dataaccess.entity;

import com.food.ordering.system.valueobject.OrderApprovalStatus;
import com.food.ordering.system.valueobject.OrderStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;

import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "order_approval", schema = "restaurant_service")
public class OrderApprovalEntity {
    @Id
    private UUID id;

    @Column(name = "restaurant_id", nullable = false)
    private UUID restaurantId;

    @Column(name = "order_id", nullable = false, unique = true)
    private UUID orderId;

    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "approval_status", nullable = false)
    private OrderApprovalStatus orderApprovalStatus;

    @Column(name = "created_at", nullable = false)
    private ZonedDateTime createdAt;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderApprovalEntity that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

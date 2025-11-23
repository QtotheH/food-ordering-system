package com.food.ordering.system.restaurant.service.domain.service;

import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import com.food.ordering.system.restaurant.service.domain.entity.Product;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovalEvent;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovedEvent;
import com.food.ordering.system.restaurant.service.domain.event.OrderRejectedEvent;
import com.food.ordering.system.restaurant.service.domain.valueobject.OrderItem;
import com.food.ordering.system.valueobject.OrderApprovalStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

//@ExtendWith(MockitoExtension.class)
@DisplayName("RestaurantDomainServiceImplTest")
class RestaurantDomainServiceTest {


    private final RestaurantDomainService service = new RestaurantDomainService();

    @Test
    @DisplayName("validateAndInitiateOrderApproval - Thành công (tồn kho đủ, mọi thứ hợp lệ)")
    void validateAndInitiateOrderApproval_success() {
        // Arrange
        UUID restaurantId = UUID.randomUUID();
        UUID productId1 = UUID.randomUUID();
        UUID productId2 = UUID.randomUUID();

        OrderApproval orderApproval = OrderApproval.builder()
                .restaurantId(restaurantId)
                .orderId(UUID.randomUUID())
                .items(List.of(
                        OrderItem.builder().productId(productId1).quantity(2).build(),
                        OrderItem.builder().productId(productId2).quantity(3).build()
                ))
                .build();

        Restaurant restaurant = Restaurant.builder()
                .products(List.of(
                        Product.builder().id(productId1).quantity(10).build(),
                        Product.builder().id(productId2).quantity(5).build()
                ))
                .build();

        List<String> failures = new ArrayList<>();

        // Act
        OrderApprovalEvent event = service.validateAndInitiateOrderApproval(
                orderApproval, Optional.of(restaurant), failures);

        // Assert
        assertTrue(failures.isEmpty(), "Không được có lỗi khi đủ điều kiện");
        assertEquals(OrderApprovalStatus.APPROVED, orderApproval.getOrderApprovalStatus());
        assertTrue(event instanceof OrderApprovedEvent, "Phải trả về OrderApprovedEvent");
        assertNotNull(event.getCreatedAt());

        // tồn kho bị trừ đúng
        Product rP1 = restaurant.getProducts().stream().filter(p -> p.getId().equals(productId1)).findFirst().orElseThrow();
        Product rP2 = restaurant.getProducts().stream().filter(p -> p.getId().equals(productId2)).findFirst().orElseThrow();
        assertEquals(8, rP1.getQuantity());
        assertEquals(2, rP2.getQuantity());
    }

    @Test
    @DisplayName("validateAndInitiateOrderApproval - Thất bại do không tìm thấy Restaurant")
    void validateAndInitiateOrderApproval_noRestaurant_fails() {
        // Arrange
        OrderApproval orderApproval = OrderApproval.builder()
                .restaurantId(UUID.randomUUID())
                .orderId(UUID.randomUUID())
                .items(List.of(
                        OrderItem.builder().productId(UUID.randomUUID()).quantity(1).build()
                ))
                .build();

        List<String> failures = new ArrayList<>();

        // Act
        OrderApprovalEvent event = service.validateAndInitiateOrderApproval(
                orderApproval, Optional.empty(), failures);

        // Assert
        assertFalse(failures.isEmpty());
        assertTrue(failures.get(0).startsWith("Could not find restaurant with restaurant id:"));
        assertEquals(OrderApprovalStatus.REJECTED, orderApproval.getOrderApprovalStatus());
        assertTrue(event instanceof OrderRejectedEvent);
        assertNotNull(event.getCreatedAt());
    }

    @Test
    @DisplayName("validateAndInitiateOrderApproval - Thất bại do thiếu sản phẩm trong Restaurant")
    void validateAndInitiateOrderApproval_productMissing_fails() {
        // Arrange
        UUID restaurantId = UUID.randomUUID();
        UUID orderedProductId = UUID.randomUUID(); // sản phẩm trong order

        OrderApproval orderApproval = OrderApproval.builder()
                .restaurantId(restaurantId)
                .orderId(UUID.randomUUID())
                .items(List.of(
                        OrderItem.builder().productId(orderedProductId).quantity(1).build()
                ))
                .build();

        // Restaurant không có orderedProductId
        Restaurant restaurant = Restaurant.builder()
                .products(List.of(
                        Product.builder().id(UUID.randomUUID()).quantity(5).build()
                ))
                .build();

        List<String> failures = new ArrayList<>();

        // Act
        OrderApprovalEvent event = service.validateAndInitiateOrderApproval(
                orderApproval, Optional.of(restaurant), failures);

        // Assert
        assertEquals(OrderApprovalStatus.REJECTED, orderApproval.getOrderApprovalStatus());
        assertTrue(event instanceof OrderRejectedEvent);
        assertTrue(failures.stream().anyMatch(m -> m.contains("Cannot find product") || m.contains("not found")));
        // tồn kho không bị thay đổi
        assertEquals(5, restaurant.getProducts().get(0).getQuantity());
    }

    @Test
    @DisplayName("validateAndInitiateOrderApproval - Thất bại do tồn kho không đủ")
    void validateAndInitiateOrderApproval_insufficientStock_fails() {
        // Arrange
        UUID restaurantId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        OrderApproval orderApproval = OrderApproval.builder()
                .restaurantId(restaurantId)
                .orderId(UUID.randomUUID())
                .items(List.of(
                        OrderItem.builder().productId(productId).quantity(10).build() // yêu cầu 10
                ))
                .build();

        Restaurant restaurant = Restaurant.builder()
                .products(List.of(
                        Product.builder().id(productId).quantity(5).build() // chỉ có 5
                ))
                .build();

        List<String> failures = new ArrayList<>();

        // Act
        OrderApprovalEvent event = service.validateAndInitiateOrderApproval(
                orderApproval, Optional.of(restaurant), failures);

        // Assert
        assertEquals(OrderApprovalStatus.REJECTED, orderApproval.getOrderApprovalStatus());
        assertTrue(event instanceof OrderRejectedEvent);
        assertTrue(failures.stream().anyMatch(m -> m.contains("Stock quantity is not enough")
                || m.contains("insufficient")));
        // không để stock âm / không trừ khi fail
        assertEquals(5, restaurant.getProducts().get(0).getQuantity());
    }
}

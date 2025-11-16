package com.food.ordering.system.order.service.domain;

import com.food.ordering.system.order.service.domain.dto.Address;
import com.food.ordering.system.order.service.domain.dto.Item;
import com.food.ordering.system.order.service.domain.dto.history.OrderHistoryResponse;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.exception.OrderNotFoundException;
import com.food.ordering.system.order.service.domain.handler.HistoryOrderHandler;
import com.food.ordering.system.order.service.domain.mapper.OrderDataMapper;
import com.food.ordering.system.order.service.domain.ports.output.repository.OrderRepository;
import com.food.ordering.system.valueobject.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HistoryOrderTest {
    @Mock
    OrderRepository orderRepository;

    @Mock
    OrderDataMapper orderDataMapper;

    @InjectMocks
    HistoryOrderHandler historyOrderHandler;

    private UUID customerId;
    private Order order1;
    private Order order2;
    private OrderHistoryResponse historyOrderResponse1;
    private OrderHistoryResponse historyOrderResponse2;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();

        // Tạo đối tượng orders giả (test data)
        order1 = mock(Order.class);
        order2 = mock(Order.class);

        Address address1 = Address.builder()
                .street("273 An Dương Vương")
                .postalCode("700000")
                .city("Tp. Hồ Chí Minh")
                .build();

        Address address2 = Address.builder()
                .street("6 Nguyễn Trãi")
                .postalCode("700000")
                .city("Tp. Hồ Chí Minh")
                .build();

        List<Item> items1 = Arrays.asList(
                Item.builder()
                        .productId(UUID.randomUUID())
                        .quantity(17)
                        .price(new BigDecimal("9.00"))
                        .subTotal(new BigDecimal("153.00"))
                        .build(),
                Item.builder()
                        .productId(UUID.randomUUID())
                        .quantity(8)
                        .price(new BigDecimal("8.00"))
                        .subTotal(new BigDecimal("64.00"))
                        .build()
        );

        List<Item> items2 = Arrays.asList(
                Item.builder()
                        .productId(UUID.randomUUID())
                        .quantity(6)
                        .price(new BigDecimal("9.00"))
                        .subTotal(new BigDecimal("54.00"))
                        .build(),
                Item.builder()
                        .productId(UUID.randomUUID())
                        .quantity(9)
                        .price(new BigDecimal("4.00"))
                        .subTotal(new BigDecimal("36.00"))
                        .build()
        );

        historyOrderResponse1 = OrderHistoryResponse.builder()
                .trackingId(UUID.randomUUID())
                .restaurantId(UUID.randomUUID())
                .price(new BigDecimal("217.00"))
                .items(items1)
                .address(address1)
                .orderStatus(OrderStatus.APPROVED)
                .failureMessage(Collections.emptyList())
                .createdAt(ZonedDateTime.now())
                .build();

        historyOrderResponse2 = OrderHistoryResponse.builder()
                .trackingId(UUID.randomUUID())
                .restaurantId(UUID.randomUUID())
                .price(new BigDecimal("90.00"))
                .items(items2)
                .address(address2)
                .orderStatus(OrderStatus.PAID)
                .failureMessage(Collections.emptyList())
                .createdAt(ZonedDateTime.now())
                .build();
    }

    // Test case 1: Lấy danh sách HistoryOrderResponse thành công
    @Test
    @DisplayName("Get List<HistoryOrderResponse> successfully ")
    void getOrderByCustomerIdTest_Success() {
        // Arrage
        List<Order> orders = Arrays.asList(order1, order2);

        when(orderRepository.getOrderByCustomerId(customerId)).thenReturn(orders);
        when(orderDataMapper.orderToHistoryOrderResponse(order1)).thenReturn(historyOrderResponse1);
        when(orderDataMapper.orderToHistoryOrderResponse(order2)).thenReturn(historyOrderResponse2);

        // Act
        List<OrderHistoryResponse> result =
                historyOrderHandler.getOrderByCustomerId(customerId);

        // Assert
        assertNotNull(result, "The result should not be null");
        assertEquals(2, result.size(), "The order list should contain 2 elements");

        OrderHistoryResponse responseResult1 = result.get(0);
        assertEquals(historyOrderResponse1.getTrackingId(), responseResult1.getTrackingId());
        assertEquals(historyOrderResponse1.getPrice(), responseResult1.getPrice());
        assertEquals(historyOrderResponse1.getAddress().getStreet(), responseResult1.getAddress().getStreet());
        assertEquals(historyOrderResponse1.getOrderStatus(), responseResult1.getOrderStatus());

        OrderHistoryResponse responseResult2 = result.get(1);
        assertEquals(historyOrderResponse2.getTrackingId(), responseResult2.getTrackingId());
        assertEquals(historyOrderResponse2.getPrice(), responseResult2.getPrice());
        assertEquals(historyOrderResponse2.getAddress().getStreet(), responseResult2.getAddress().getStreet());
        assertEquals(historyOrderResponse2.getOrderStatus(), responseResult2.getOrderStatus());

        // Verify
        verify(orderRepository, times(1)).getOrderByCustomerId(customerId);
        verify(orderDataMapper, times(1)).orderToHistoryOrderResponse(order1);
        verify(orderDataMapper, times(1)).orderToHistoryOrderResponse(order2);
    }


    // Test case 2: Ném ngoại lệ OrderNotFoundException khi customer không có order nào
    @Test
    @DisplayName("Throw OrderNotFoundException when customer has no orders")
    void getOrderByCustomerIdTest_OrderNotFound() {
        // Arrage
        when(orderRepository.getOrderByCustomerId(customerId)).thenReturn(Collections.emptyList());

        // Act
        OrderNotFoundException exception = assertThrows(
                OrderNotFoundException.class,
                () -> historyOrderHandler.getOrderByCustomerId(customerId),
                "Should throw OrderNotFoundException when there is no orders"
        );

        // Assert
        assertEquals("Order not found",
                exception.getMessage());

        // verify
        verify(orderRepository, times(1)).getOrderByCustomerId(customerId);
        verify(orderDataMapper, times(0)).orderToHistoryOrderResponse(order1);
    }
}


package com.food.ordering.system.order.service.domain;

import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.entity.OrderItem;
import com.food.ordering.system.order.service.domain.exception.OrderDomainException;
import com.food.ordering.system.order.service.domain.valueobject.DeliveryAddress;
import com.food.ordering.system.order.service.domain.valueobject.OrderRating;
import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Order Domain Entity Unit Tests")
public class OrderTest {
    @Mock
    OrderItem orderItem1;

    @Mock
    OrderItem orderItem2;

    private DeliveryAddress deliveryAddress;
    private List<OrderItem> orderItems;
    private UUID customerId;
    private UUID restaurantId;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        restaurantId = UUID.randomUUID();
        deliveryAddress = DeliveryAddress.builder()
                .street("273 An Dương Vương")
                .postalCode("170898")
                .city("Thành phố Hồ Chí Minh")
                .build();

        orderItems = new ArrayList<>();
        orderItems.add(orderItem1);
        orderItems.add(orderItem2);
    }

    /* Test case 1: Khởi tạo và kiểm tra đơn hàng thành công (đơn hàng hợp
    lệ) */
    @Test
    @DisplayName("validateAndInitiateOrder - Success")
    void validateAndInitiateOrderTest_Success() {
        // Arrage
        Money itemPrice1 = new Money(new BigDecimal("10.00"));
        Money itemPrice2 = new Money(new BigDecimal("15.00"));
        Money totalPrice = new Money(new BigDecimal("25.00"));

        when(orderItem1.getSubTotal()).thenReturn(itemPrice1);
        when(orderItem2.getSubTotal()).thenReturn(itemPrice2);

        when(orderItem1.isQuantityValid()).thenReturn(true);
        when(orderItem1.isPriceValid()).thenReturn(true);
        when(orderItem1.isSubTotalValid()).thenReturn(true);

        when(orderItem2.isQuantityValid()).thenReturn(true);
        when(orderItem2.isPriceValid()).thenReturn(true);
        when(orderItem2.isSubTotalValid()).thenReturn(true);

        Order order = Order.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .deliveryAddress(deliveryAddress)
                .price(totalPrice)
                .items(orderItems)
                .build();

        // Act
        order.validateAndInitiateOrder();

        // Assert
        assertNotNull(order.getOrderId(), "Order Id is null!");
        assertNotNull(order.getTrackingId(), "Tracking Id is null!");
        assertNotNull(order.getCreatedAt(), "Create at is null!");

        assertEquals(OrderStatus.PENDING, order.getOrderStatus(),
                "Order status should be PENDING");

        // Verify
        verify(orderItem1, times(1)).initializeOrderItem(eq(1L),
                any(UUID.class));
        verify(orderItem2, times(1)).initializeOrderItem(eq(2L),
                any(UUID.class));

        verify(orderItem1, times(1)).isQuantityValid();
        verify(orderItem1, times(1)).isPriceValid();
        verify(orderItem1, times(1)).isSubTotalValid();

        verify(orderItem2, times(1)).isQuantityValid();
        verify(orderItem2, times(1)).isPriceValid();
        verify(orderItem2, times(1)).isSubTotalValid();
    }

    /* Test case 2: Ném ngoại lệ khi total price null */
    @Test
    @DisplayName("validateAndInitiateOrder - Throw exception when total price is null")
    void validateAndInitiateOrderTest_NullTotalPrice() {
        // Arrage
        Order order = Order.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .deliveryAddress(deliveryAddress)
                .price(null)
                .items(orderItems)
                .build();

        // Act & Assert
        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                order::validateAndInitiateOrder,
                "Should throw OrderDomainException when total price is null"
        );

        assertEquals("Total price must greater than zero",
                exception.getMessage());

        // Verify - Kiểm tra các phương thức validate order item không được
        // gọi lần nào
        verify(orderItem1, never()).isQuantityValid();
        verify(orderItem1, never()).isPriceValid();
        verify(orderItem1, never()).isSubTotalValid();
        verify(orderItem1, never()).getSubTotal();

        verify(orderItem2, never()).isQuantityValid();
        verify(orderItem2, never()).isPriceValid();
        verify(orderItem2, never()).isSubTotalValid();
        verify(orderItem2, never()).getSubTotal();

    }

    /* Test case 3: Ném ngoại lệ khi total price bằng 0 */
    @Test
    @DisplayName("validateAndInitiateOrder - Throw exception when total price is zero")
    void validateAndInitiateOrderTest_ZeroPrice() {
        // Arrage
        Order order = Order.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .deliveryAddress(deliveryAddress)
                .price(new Money(new BigDecimal(0)))
                .items(orderItems)
                .build();

        // Act & Assert
        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                order::validateAndInitiateOrder,
                "Should throw OrderDomainException when total price is zero"
        );

        assertEquals("Total price must greater than zero",
                exception.getMessage());

        // Verify
        verify(orderItem1, never()).isQuantityValid();
        verify(orderItem1, never()).isPriceValid();
        verify(orderItem1, never()).isSubTotalValid();
        verify(orderItem1, never()).getSubTotal();

        verify(orderItem2, never()).isQuantityValid();
        verify(orderItem2, never()).isPriceValid();
        verify(orderItem2, never()).isSubTotalValid();
        verify(orderItem2, never()).getSubTotal();
    }

    /* Test case 4: Ném ngoại lệ khi total price < 0 */
    @Test
    @DisplayName("validateAndInitiateOrder - Throw exception when total price is negative")
    void validateAndInitiateOrderTest_NegativeTotalPrice() {
        // Arrange
        Order order = Order.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .deliveryAddress(deliveryAddress)
                .price(new Money(new BigDecimal("-10.00")))
                .items(orderItems)
                .build();

        // Act & Assert
        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                order::validateAndInitiateOrder,
                "Should throw OrderDomainException when total price is negative"
        );

        assertEquals("Total price must greater than zero", exception.getMessage());

        // Verify - Không gọi validate order item nào
        verify(orderItem1, never()).isQuantityValid();
        verify(orderItem1, never()).isPriceValid();
        verify(orderItem1, never()).isSubTotalValid();
        verify(orderItem1, never()).getSubTotal();

        verify(orderItem2, never()).isQuantityValid();
        verify(orderItem2, never()).isPriceValid();
        verify(orderItem2, never()).isSubTotalValid();
        verify(orderItem2, never()).getSubTotal();
    }

    /* Test case 5: Ném ngoại lệ khi tổng sub total của order item khác total
     price */
    @Test
    @DisplayName("validateAndInitiateOrder - Throw exception when total price not equal to order items subtotal")
    void validateAndInitiateOrderTest_TotalPriceMismatch() {
        // Arrange
        Money itemPrice1 = new Money(new BigDecimal("10.00"));
        Money itemPrice2 = new Money(new BigDecimal("15.00"));
        Money totalPrice = new Money(new BigDecimal("30.00")); // Tổng giá khác subtotal (25.00)

        when(orderItem1.getSubTotal()).thenReturn(itemPrice1);
        when(orderItem2.getSubTotal()).thenReturn(itemPrice2);

        when(orderItem1.isQuantityValid()).thenReturn(true);
        when(orderItem1.isPriceValid()).thenReturn(true);
        when(orderItem1.isSubTotalValid()).thenReturn(true);

        when(orderItem2.isQuantityValid()).thenReturn(true);
        when(orderItem2.isPriceValid()).thenReturn(true);
        when(orderItem2.isSubTotalValid()).thenReturn(true);

        Order order = Order.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .deliveryAddress(deliveryAddress)
                .price(totalPrice)
                .items(orderItems)
                .build();

        // Act & Assert
        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                order::validateAndInitiateOrder,
                "Should throw OrderDomainException when total price not equal to order items subtotal"
        );

        BigDecimal orderItemsTotal = itemPrice1.getAmount().add(itemPrice2.getAmount());

        assertEquals(
                String.format("Total price: %s is not equal to Order items total: %s!",
                        totalPrice.getAmount(), orderItemsTotal),
                exception.getMessage()
        );

        // Verify - Các item vẫn được khởi tạo, nhưng validation thất bại ở tổng
        verify(orderItem1, times(1)).getSubTotal();
        verify(orderItem2, times(1)).getSubTotal();

        verify(orderItem1, times(1)).isQuantityValid();
        verify(orderItem1, times(1)).isPriceValid();
        verify(orderItem1, times(1)).isSubTotalValid();

        verify(orderItem2, times(1)).isQuantityValid();
        verify(orderItem2, times(1)).isPriceValid();
        verify(orderItem2, times(1)).isSubTotalValid();
    }

    /* Test case 6: Ném ngoại lệ khi order item quantity không hợp lệ */
    @Test
    @DisplayName("validateAndInitiateOrder - Throw exception when order item quantity is invalid")
    void validateAndInitiateOrderTest_InvalidQuantity() {
        // arrage
        Order order = Order.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .deliveryAddress(deliveryAddress)
                .price(new Money(new BigDecimal("10.00")))
                .items(orderItems)
                .build();

        when(orderItem1.isQuantityValid()).thenReturn(false);

        //act
        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                order::validateAndInitiateOrder,
                "Should throw OrderDomainException when quantity is invalid"
        );

        // assert
        assertEquals("Quantity is invalid",
                exception.getMessage());

        // verify
        verify(orderItem1, times(1)).isQuantityValid();
        verify(orderItem1, never()).isPriceValid();
        verify(orderItem1, never()).isSubTotalValid();
        verify(orderItem1, never()).getSubTotal();
    }

    /* Test case 7: Ném ngoại lệ khi order item price không hợp lệ */
    @Test
    @DisplayName("validateAndInitiateOrder - Throw exception when order item price is invalid")
    void validateAndInitiateOrderTest_InvalidPrice() {
        // arrage
        Order order = Order.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .deliveryAddress(deliveryAddress)
                .price(new Money(new BigDecimal("10.00")))
                .items(orderItems)
                .build();
        when(orderItem1.isQuantityValid()).thenReturn(true);
        when(orderItem1.isPriceValid()).thenReturn(false);

        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                order::validateAndInitiateOrder,
                "Should throw OrderDomainException when quantity is invalid"
        );

        // assert
        assertEquals("Product's price is invalid",
                exception.getMessage());

        // verify
        verify(orderItem1, times(1)).isQuantityValid();
        verify(orderItem1, times(1)).isPriceValid();
        verify(orderItem1, never()).isSubTotalValid();
        verify(orderItem1, never()).getSubTotal();
    }

    /* Test case 8: Ném ngoại lệ khi order item sub total không hợp lệ */
    @Test
    @DisplayName("validateAndInitiateOrder - Throw exception when order item sub total is valid")
    void validateAndInitiateOrderTest_InvalidSubTotal() {
        // arrage
        Order order = Order.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .deliveryAddress(deliveryAddress)
                .price(new Money(new BigDecimal("10.00")))
                .items(orderItems)
                .build();
        when(orderItem1.isQuantityValid()).thenReturn(true);
        when(orderItem1.isPriceValid()).thenReturn(true);
        when(orderItem1.isSubTotalValid()).thenReturn(false);

        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                order::validateAndInitiateOrder,
                "Should throw OrderDomainException when sub total is invalid"
        );

        // assert
        assertEquals("Subtotal is invalid",
                exception.getMessage());

        // verify
        verify(orderItem1, times(1)).isQuantityValid();
        verify(orderItem1, times(1)).isPriceValid();
        verify(orderItem1, times(1)).isSubTotalValid();
        verify(orderItem1, never()).getSubTotal();
    }

    /* Hàm helper tạo order với orderStatus cụ thể */
    private Order createOrderWithStatus(OrderStatus orderStatus) {
        return Order.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .deliveryAddress(deliveryAddress)
                .orderId(UUID.randomUUID())
                .trackingId(UUID.randomUUID())
                .items(orderItems)
                .price(new Money(new BigDecimal("100.00")))
                .orderStatus(orderStatus)
                .build();
    }

    /* Test case 9: Đánh dấu trạng thái đơn hàng là PAID thành công */
    @Test
    @DisplayName("pay - Success: Mark order as PAID when order status is PENDING")
    public void payTest_Success() {
        Order order = createOrderWithStatus(OrderStatus.PENDING);

        order.pay();

        assertEquals(OrderStatus.PAID, order.getOrderStatus());
    }

    /* Test case 10: Đánh dấu trạng thái đơn hàng là PAID thành thất bại khi order status là APPROVED */
    @Test
    @DisplayName("pay - Throw exception when trying to pay order with order status is APPROVED")
    public void payTest_WhenOrderStatusIsApproved() {
        Order order = createOrderWithStatus(OrderStatus.APPROVED);

        OrderDomainException ex = assertThrows(
                OrderDomainException.class,
                order::pay,
                "Should throw OrderDomainException when trying to pay order with status APPROVED");

        assertEquals("Order is not in correct state for pay operation!", ex.getMessage());
    }


    /* Test case 11: Đánh dấu trạng thái đơn hàng là PAID thành thất bại khi order status là CANCELLING */
    @Test
    @DisplayName("pay - Throw exception when trying to pay order with order status is CANCELLING")
    public void payTest_WhenOrderStatusIsCancelling() {
        Order order = createOrderWithStatus(OrderStatus.CANCELLING);

        OrderDomainException ex = assertThrows(
                OrderDomainException.class,
                order::pay,
                "Should throw OrderDomainException when trying to pay order with status CANCELLING");

        assertEquals("Order is not in correct state for pay operation!", ex.getMessage());
    }


    /* Test case 12: Đánh dấu trạng thái đơn hàng là PAID thành thất bại khi order status là CANCELLED */
    @Test
    @DisplayName("pay - Throw exception when trying to pay order with order status is CANCELLED")
    public void payTest_WhenOrderStatusIsCancelled() {
        Order order = createOrderWithStatus(OrderStatus.CANCELLED);

        OrderDomainException ex = assertThrows(
                OrderDomainException.class,
                order::pay,
                "Should throw OrderDomainException when trying to pay order with status CANCELLED");

        assertEquals("Order is not in correct state for pay operation!", ex.getMessage());
    }

    /* Test case 13: Đánh dấu trạng thái đơn hàng là PAID thành thất bại khi order status là PAID */
    @Test
    @DisplayName("pay - Throw exception when trying to pay order with order status is PAID")
    public void payTest_WhenOrderStatusIsPaid() {
        Order order = createOrderWithStatus(OrderStatus.PAID);

        OrderDomainException ex = assertThrows(
                OrderDomainException.class,
                order::pay,
                "Should throw OrderDomainException when trying to pay order with status PAID");

        assertEquals("Order is not in correct state for pay operation!", ex.getMessage());
    }

    /* Test case 14: Đánh dấu trạng thái đơn hàng là CANCELLING thành công khi order status là PAID */
    @Test
    @DisplayName("initCancel - Success: Successfully initiate cancel when order status is PAID")
    public void initCancelTest_Success() {
        Order order = createOrderWithStatus(OrderStatus.PAID);
        List<String> failureMessages = List.of("Cancelling order");

        order.initCancel(failureMessages);

        assertEquals(OrderStatus.CANCELLING, order.getOrderStatus());
    }

    /* Test case 15: Đánh dấu trạng thái đơn hàng là CANCELLING thất bại khi order status là PENDING */
    @Test
    @DisplayName("initCancel - Throw exception when trying initiate cancel with order status is PENDING")
    public void initCancelTest_WhenOrderStatusIsPending() {
        Order order = createOrderWithStatus(OrderStatus.PENDING);
        List<String> failureMessages = List.of("Cancelling order");

        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                () -> order.initCancel(failureMessages),
                "Should throw OrderDomainException when trying initiate cancel with order status is PENDING"

        );

        assertEquals("Order is not in correct state for cancel operation!", exception.getMessage());
    }

    /* Test case 16: Đánh dấu trạng thái đơn hàng là CANCELLING thất bại khi order status là APPROVED */
    @Test
    @DisplayName("initCancel - Throw exception when trying initiate cancel with order status is APPROVED")
    public void initCancelTest_WhenOrderStatusIsApproved() {
        Order order = createOrderWithStatus(OrderStatus.APPROVED);
        List<String> failureMessages = List.of("Cancelling order");

        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                () -> order.initCancel(failureMessages),
                "Should throw OrderDomainException when trying initiate cancel with order status is APPROVED"

        );

        assertEquals("Order is not in correct state for cancel operation!", exception.getMessage());
    }

    /* Test case 17: Đánh dấu trạng thái đơn hàng là CANCELLING thất bại khi order status là CANCELLED */
    @Test
    @DisplayName("initCancel - Throw exception when trying initiate cancel with order status is CANCELLED")
    public void initCancelTest_WhenOrderStatusIsCancelled() {
        Order order = createOrderWithStatus(OrderStatus.CANCELLED);
        List<String> failureMessages = List.of("Cancelling order");

        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                () -> order.initCancel(failureMessages),
                "Should throw OrderDomainException when trying initiate cancel with order status is CANCELLED"

        );

        assertEquals("Order is not in correct state for cancel operation!", exception.getMessage());
    }

    /* Test case 18: Đánh dấu trạng thái đơn hàng là CANCELLING thất bại khi order status là CANCELLING */
    @Test
    @DisplayName("initCancel - Throw exception when trying initiate cancel with order status is CANCELLING")
    public void initCancelTest_WhenOrderStatusIsCancelling() {
        Order order = createOrderWithStatus(OrderStatus.CANCELLING);
        List<String> failureMessages = List.of("Cancelling order");

        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                () -> order.initCancel(failureMessages),
                "Should throw OrderDomainException when trying initiate cancel with order status is CANCELLING"

        );

        assertEquals("Order is not in correct state for cancel operation!", exception.getMessage());
    }

    // Test case 19: Đánh dấu trạng thái đơn hàng = CANCELLED thành công khi order status = PENDING
    @Test
    @DisplayName("cancelOrder - Success: when orderStatus is PENDING")
    public void cancelOrder_WhenOrderStatusIsPending_Success() {
        Order order = createOrderWithStatus(OrderStatus.PENDING);
        List<String> failureMessages = List.of("Cancelling order");

        order.cancelOrder(failureMessages);

        assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());
    }

    // Test case 20: Đánh dấu trạng thái đơn hàng = CANCELLED thành công khi order status = CANCELLING
    @Test
    @DisplayName("cancelOrder - Success: when orderStatus is CANCELLING")
    public void cancelOrder_WhenOrderStatusIsCancelling_Success() {
        Order order = createOrderWithStatus(OrderStatus.CANCELLING);
        List<String> failureMessages = List.of("Cancelling order");

        order.cancelOrder(failureMessages);

        assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());
    }

    // Test case 21: Đánh dấu trạng thái đơn hàng = CANCELLED thất bại khi order status = PAID
    @Test
    @DisplayName("cancelOrder - Throw Exception when trying to cancel order with orderStatus is PAID")
    public void cancelOrder_WhenOrderStatusIsPaid() {
        Order order = createOrderWithStatus(OrderStatus.PAID);
        List<String> failureMessages = List.of("Cancelling order");


        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                () -> order.cancelOrder(failureMessages) ,
                "Should throw OrderDomainException when trying to cancel order with orderStatus is PAID"

        );

        assertEquals("Order is not in correct state for cancel operation!", exception.getMessage());
    }

    // Test case 22: Đánh dấu trạng thái đơn hàng = CANCELLED thất bại khi order status = APPROVED
    @Test
    @DisplayName("cancelOrder - Throw Exception when trying to cancel order with orderStatus is APPROVED")
    public void cancelOrder_WhenOrderStatusIsApproved() {
        Order order = createOrderWithStatus(OrderStatus.APPROVED);
        List<String> failureMessages = List.of("Cancelling order");


        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                () -> order.cancelOrder(failureMessages) ,
                "Should throw OrderDomainException when trying to cancel order with orderStatus is APPROVED"

        );

        assertEquals("Order is not in correct state for cancel operation!", exception.getMessage());
    }

    // Test case 23: Đánh dấu trạng thái đơn hàng = CANCELLED thất bại khi order status = CANCELLED
    @Test
    @DisplayName("cancelOrder - Throw Exception when trying to cancel order with orderStatus is CANCELLED")
    public void cancelOrder_WhenOrderStatusIsCancelled() {
        Order order = createOrderWithStatus(OrderStatus.CANCELLED);
        List<String> failureMessages = List.of("Cancelling order");


        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                () -> order.cancelOrder(failureMessages) ,
                "Should throw OrderDomainException when trying to cancel order with orderStatus is CANCELLED"

        );

        assertEquals("Order is not in correct state for cancel operation!", exception.getMessage());
    }

    // Test case 24: Đánh dấu trạng thái đơn hàng = APPROVED thành công khi order status = PAID
    @Test
    @DisplayName("completedOrder - Success: when orderStatus is PAID")
    public void completedOrder_WhenOrderStatusIsPaid_Success() {
        Order order = createOrderWithStatus(OrderStatus.PAID);

        order.completedOrder();

        assertEquals(OrderStatus.APPROVED, order.getOrderStatus());
    }

    // Test case 25: Đánh dấu trạng thái đơn hàng = APPROVED thất bại khi order status = PENDING
    @Test
    @DisplayName("completedOrder - Throw Exception when trying to complete order with orderStatus is PENDING")
    public void completedOrder_WhenOrderStatusIsPending() {
        Order order = createOrderWithStatus(OrderStatus.PENDING);


        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                order::completedOrder,
                "Should throw OrderDomainException when trying to complete order with orderStatus is PENDING"

        );

        assertEquals("Order is not in correct state for complete operation!", exception.getMessage());
    }

    // Test case 26: Đánh dấu trạng thái đơn hàng = APPROVED thất bại khi order status = CANCELLING
    @Test
    @DisplayName("completedOrder - Throw Exception when trying to complete order with orderStatus is CANCELLING")
    public void completedOrder_WhenOrderStatusIsCancelling() {
        Order order = createOrderWithStatus(OrderStatus.CANCELLING);


        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                order::completedOrder,
                "Should throw OrderDomainException when trying to complete order with orderStatus is CANCELLING"

        );

        assertEquals("Order is not in correct state for complete operation!", exception.getMessage());
    }

    // Test case 27: Đánh dấu trạng thái đơn hàng = APPROVED thất bại khi order status = CANCELLED
    @Test
    @DisplayName("completedOrder - Throw Exception when trying to complete order with orderStatus is CANCELLED")
    public void completedOrder_WhenOrderStatusIsCancelled() {
        Order order = createOrderWithStatus(OrderStatus.CANCELLED);


        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                order::completedOrder,
                "Should throw OrderDomainException when trying to complete order with orderStatus is CANCELLED"

        );

        assertEquals("Order is not in correct state for complete operation!", exception.getMessage());
    }


    // Test case 28: Đánh dấu trạng thái đơn hàng = APPROVED thất bại khi order status = APPROVED
    @Test
    @DisplayName("completedOrder - Throw Exception when trying to complete order with orderStatus is APPROVED")
    public void completedOrder_WhenOrderStatusIsApproved() {
        Order order = createOrderWithStatus(OrderStatus.APPROVED);


        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                order::completedOrder,
                "Should throw OrderDomainException when trying to complete order with orderStatus is APPROVED"

        );

        assertEquals("Order is not in correct state for complete operation!", exception.getMessage());
    }

    /* Test case 29: Kiểm tra và khởi tạo đánh giá đơn hàng thành công khi order status = APPROVED và rating hợp lệ */
    @Test
    @DisplayName("validateAndInitializeRating - Success: when order status = APPROVED & valid rating")
    public void validateAndInitializeRatingTest_WhenOrserStatusIsApprovedAndValidRating_Success() {
        Order order = createOrderWithStatus(OrderStatus.APPROVED);
        OrderRating validRating = OrderRating.builder()
                .star(4)
                .comment("Ok")
                .build();

        order.validateAndInitializeRating(validRating);

        assertNotNull(order.getRating());
        assertEquals(validRating, order.getRating());
        assertEquals(4, order.getRating().getStar());
    }

    /* Test case 30: Kiểm tra và khởi tạo đánh giá đơn hàng thành công khi order status = APPROVED và rating = 1 */
    @Test
    @DisplayName("validateAndInitializeRating - Success: when order status = APPROVED & minimum rating (star = 1)")
    public void validateAndInitializeRatingTest_WhenOrserStatusIsApprovedAndMinimumRating_Success() {
        Order order = createOrderWithStatus(OrderStatus.APPROVED);
        OrderRating validRating = OrderRating.builder()
                .star(1)
                .comment("Poor service!")
                .build();

        order.validateAndInitializeRating(validRating);

        assertNotNull(order.getRating());
        assertEquals(validRating, order.getRating());
        assertEquals(1, order.getRating().getStar());
    }

    /* Test case 31: Kiểm tra và khởi tạo đánh giá đơn hàng thành công khi order status = APPROVED và rating = 5 */
    @Test
    @DisplayName("validateAndInitializeRating - Success: when order status = APPROVED & maximum rating (star = 5)")
    public void validateAndInitializeRatingTest_WhenOrserStatusIsApprovedAndMaximumRating_Success() {
        Order order = createOrderWithStatus(OrderStatus.APPROVED);
        OrderRating validRating = OrderRating.builder()
                .star(5)
                .comment("Good service!")
                .build();

        order.validateAndInitializeRating(validRating);

        assertNotNull(order.getRating());
        assertEquals(validRating, order.getRating());
        assertEquals(5, order.getRating().getStar());
    }

    /* Test case 32: Kiểm tra và khởi tạo đánh giá đơn hàng thất bại khi order status = PENDING */
    @Test
    @DisplayName("validateAndInitializeRating - Throw exception when order status is PENDING")
    public void validateAndInitializeRatingTest_WhenOrserStatusIsPending() {
        Order order = createOrderWithStatus(OrderStatus.PENDING);
        OrderRating validRating = OrderRating.builder()
                .star(5)
                .comment("Good")
                .build();

        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                () -> order.validateAndInitializeRating(validRating)
        );

        assertEquals("Order is not in correct state for rate", exception.getMessage());
        assertNull(order.getRating());
    }

    /* Test case 33: Kiểm tra và khởi tạo đánh giá đơn hàng thất bại khi order status = PAID */
    @Test
    @DisplayName("validateAndInitializeRating - Throw exception when order status is PAID")
    public void validateAndInitializeRatingTest_WhenOrserStatusIsPaid() {
        Order order = createOrderWithStatus(OrderStatus.PAID);
        OrderRating validRating = OrderRating.builder()
                .star(5)
                .comment("Good")
                .build();

        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                () -> order.validateAndInitializeRating(validRating)
        );

        assertEquals("Order is not in correct state for rate", exception.getMessage());
        assertNull(order.getRating());
    }

    /* Test case 34: Kiểm tra và khởi tạo đánh giá đơn hàng thất bại khi order status = CANCELLING */
    @Test
    @DisplayName("validateAndInitializeRating - Throw exception when order status is CANCELLING")
    public void validateAndInitializeRatingTest_WhenOrserStatusIsCancelling() {
        Order order = createOrderWithStatus(OrderStatus.CANCELLING);
        OrderRating validRating = OrderRating.builder()
                .star(5)
                .comment("Good")
                .build();

        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                () -> order.validateAndInitializeRating(validRating)
        );

        assertEquals("Order is not in correct state for rate", exception.getMessage());
        assertNull(order.getRating());
    }

    /* Test case 35: Kiểm tra và khởi tạo đánh giá đơn hàng thất bại khi order status = CANCELLED */
    @Test
    @DisplayName("validateAndInitializeRating - Throw exception when order status is CANCELLED")
    public void validateAndInitializeRatingTest_WhenOrserStatusIsCancelled() {
        Order order = createOrderWithStatus(OrderStatus.CANCELLED);
        OrderRating validRating = OrderRating.builder()
                .star(5)
                .comment("Good")
                .build();

        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                () -> order.validateAndInitializeRating(validRating)
        );

        assertEquals("Order is not in correct state for rate", exception.getMessage());
        assertNull(order.getRating());
    }

    /* Test case 36: Kiểm tra và khởi tạo đánh giá đơn hàng thất bại khi rating < 1 */
    @Test
    @DisplayName("validateAndInitializeRating - Throw exception when rating star is less than 1")
    public void validateAndInitializeRatingTest_WhenRatingStarLessThan1() {
        Order order = createOrderWithStatus(OrderStatus.APPROVED);
        OrderRating validRating = OrderRating.builder()
                .star(0)
                .comment("Bad service")
                .build();

        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                () -> order.validateAndInitializeRating(validRating)
        );

        assertEquals("You can only rate from 1 to 5 star", exception.getMessage());
        assertNull(order.getRating());
    }

    /* Test case 37: Kiểm tra và khởi tạo đánh giá đơn hàng thất bại khi rating > 5 */
    @Test
    @DisplayName("validateAndInitializeRating - Throw exception when rating star is greater than 5")
    public void validateAndInitializeRatingTest_WhenRatingStarGreaterThan5() {
        Order order = createOrderWithStatus(OrderStatus.APPROVED);
        OrderRating validRating = OrderRating.builder()
                .star(6)
                .comment("Very good service")
                .build();

        OrderDomainException exception = assertThrows(
                OrderDomainException.class,
                () -> order.validateAndInitializeRating(validRating)
        );

        assertEquals("You can only rate from 1 to 5 star", exception.getMessage());
        assertNull(order.getRating());
    }

}

package com.food.ordering.system.order.service.domain.entity;

import com.food.ordering.system.order.service.domain.exception.OrderDomainException;
import com.food.ordering.system.order.service.domain.valueobject.DeliveryAddress;
import com.food.ordering.system.order.service.domain.valueobject.OrderRating;
import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.Getter;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Getter
public class Order {
    // Immutable fields - set once in the constructor
    private final UUID customerId;
    private final UUID restaurantId;
    private final DeliveryAddress deliveryAddress;
    private final Money price;
    private final List<OrderItem> items;
    // Mutable fields - can be changed via business logic
    private OrderRating rating;
    private UUID orderId;
    private UUID trackingId;
    private OrderStatus orderStatus;
    private List<String> failureMessages;
    private ZonedDateTime createdAt;

    private Order(Builder builder) {
        this.customerId = builder.customerId;
        this.restaurantId = builder.restaurantId;
        this.deliveryAddress = builder.deliveryAddress;
        this.price = builder.price;
        this.items = builder.items;
        this.rating = builder.rating;
        this.orderId = builder.orderId;
        this.trackingId = builder.trackingId;
        this.orderStatus = builder.orderStatus;
        this.failureMessages = builder.failureMessages;
        this.createdAt = builder.createdAt;
    }

    /* ================= BUSINESS LOGIC ================= */
    /**
     * BUSINESS LOGIC: Initialize Order
     */
    private void initializeOrder() {
        orderId = UUID.randomUUID();
        trackingId = UUID.randomUUID();
        orderStatus = OrderStatus.PENDING;
        createdAt = ZonedDateTime.now();
        initializeOrderItems();
    }

    private void initializeOrderItems() {
        long id = 1;
        for(OrderItem orderItem : items)
            orderItem.initializeOrderItem(id++, orderId);
    }

    private void validateOrder(){
        validateTotalPrice();
        deliveryAddress.validateDeliveryAddress();
    }
    /**
     * BUSINESS RULE: Total price must greater than zero and equal the sum of items
     */
    private void validateTotalPrice(){
        // Validate the total price: must greater than zero
        if(price == null || !price.isGreaterThanZero())
            throw new OrderDomainException("Total price must greater than zero");

        // Calculate total from items
        Money orderItemsTotal = Money.ZERO;
        for(OrderItem orderItem : items) {
            // validate order item, make sure the information of each item
            // (include quantity, price of each product and subtotal) is valid
            validateOrderItem(orderItem);
//            orderItemsTotal = orderItemsTotal.add(orderItem.getSubTotal());
            orderItemsTotal = orderItemsTotal.add(orderItem.getSubTotal());
        }

        // Compare with order price
        if (!price.equals(orderItemsTotal)) {
            throw new OrderDomainException(
                    "Total price: " + price.getAmount() +
                            " is not equal to Order items total: " +
                            orderItemsTotal.getAmount() + "!");
        }
    }

    private void validateOrderItem(OrderItem orderItem){
        // quantity is valid
        if(!orderItem.isQuantityValid())
            throw new OrderDomainException("Quantity is invalid");
        // price is valid
        if(!orderItem.isPriceValid())
            throw new OrderDomainException("Product's price is invalid");
        // subTotal is valid
        if(!orderItem.isSubTotalValid())
            throw new OrderDomainException("Subtotal is invalid");
    }

    public void validateAndInitiateOrder(){
        validateOrder();
        initializeOrder();
    }

    /* ================= RATING ================= */
    private void validateRating(OrderRating orderRating){
        // check the order status: if the order status is APROVPED, allow to rate order
        if(orderStatus != OrderStatus.APPROVED)
            throw new OrderDomainException("Order is not in correct state for rate");
        // validate the rating
        if(!orderRating.validateRating())
            throw new OrderDomainException("You can only rate from 1 to 5 star");
    }

    public void validateAndInitializeRating(OrderRating orderRating){
        validateRating(orderRating);
        rating = orderRating;
    }

    /* ================= STATE TRANSITIONS ================= */
    /**
     * BUSINESS LOGIC: Mark order as PAID
     */
    public void pay() {
        if (orderStatus != OrderStatus.PENDING) {
            throw new OrderDomainException("Order is not in correct state for pay operation!");
        }
        orderStatus = OrderStatus.PAID;
    }

    /**
     * BUSINESS LOGIC: Mark order as CANCELLING
     */
    public void initCancel(List<String> failureMessages) {
        if (orderStatus != OrderStatus.PAID) {
            throw new OrderDomainException(
                    "Order is not in correct state for cancel operation!");
        }
        orderStatus = OrderStatus.CANCELLING;
        updateFailureMessages(failureMessages);
    }

    /**
     * BUSINESS LOGIC: Mark order as CANCELLED
     */
    public void cancelOrder(List<String> failureMessages) {
        if (orderStatus != OrderStatus.PENDING &&
            orderStatus != OrderStatus.CANCELLING) {
            throw new OrderDomainException(
                    "Order is not in correct state for cancel operation!");
        }
        orderStatus = OrderStatus.CANCELLED;
        updateFailureMessages(failureMessages);
    }

    /**
     * BUSINESS LOGIC: Mark order as APPROVED
     */
    public void completedOrder(){
        if (orderStatus != OrderStatus.PAID) {
            throw new OrderDomainException("Order is not in correct state for complete operation!");
        }
        orderStatus = OrderStatus.APPROVED;
    }


    private void updateFailureMessages(List<String> failureMessages){
        if(this.failureMessages == null)
            this.failureMessages = failureMessages;
        else this.failureMessages.addAll(failureMessages);
    }

    /* ================= BUILDER ================= */
    public static Builder builder(){
        return new Builder();
    }

    public static class Builder{
        private UUID customerId;
        private UUID restaurantId;
        private DeliveryAddress deliveryAddress;
        private Money price;
        private List<OrderItem> items;
        private OrderRating rating;
        private UUID orderId;
        private UUID trackingId;
        private OrderStatus orderStatus;
        private List<String> failureMessages;
        private ZonedDateTime createdAt;

        public Builder customerId(UUID customerId){
            this.customerId = customerId;
            return this;
        }

        public Builder restaurantId(UUID restaurantId){
            this.restaurantId = restaurantId;
            return this;
        }

        public Builder deliveryAddress(DeliveryAddress deliveryAddress){
            this.deliveryAddress = deliveryAddress;
            return this;
        }

        public Builder price(Money price) {
            this.price = price;
            return this;
        }


        public Builder items(List<OrderItem> items) {
            this.items = items;
            return this;
        }


        public Builder rating(OrderRating rating) {
            this.rating = rating;
            return this;
        }


        public Builder failureMessages(List<String> failureMessages) {
            this.failureMessages = failureMessages;
            return this;
        }


        public Builder orderStatus(OrderStatus orderStatus) {
            this.orderStatus = orderStatus;
            return this;
        }


        public Builder orderId(UUID orderId) {
            this.orderId = orderId;
            return this;
        }


        public Builder trackingId(UUID trackingId) {
            this.trackingId = trackingId;
            return this;
        }


        public Builder createdAt(ZonedDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Order build(){
            return new Order(this);
        }

    }

}
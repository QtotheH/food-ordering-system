package com.food.ordering.system.payment.service.domain.entity;

import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Getter
public class Payment {
    private UUID paymentId;
    private final UUID orderId;
    private final UUID customerId;
    private final Money price;

    @Setter
    private PaymentStatus paymentStatus;
    private ZonedDateTime createdAt;

    private Payment(Builder builder) {
        this.paymentId = builder.paymentId;
        this.orderId = builder.orderId;
        this.customerId = builder.customerId;
        this.price = builder.price;
        this.paymentStatus = builder.paymentStatus;
        this.createdAt = builder.createdAt;
    }

    public void initiatePayment() {
        paymentId = UUID.randomUUID();
        createdAt = ZonedDateTime.now();
    }

    //  Không dừng chương trình, chỉ ghi nhận lỗi. Khi muốn tổng hợp nhiều lỗi và trả ra kết quả xử lý tổng thể sau cùng.
    public void validatePayment(List<String> failureMessage) {
        if(price == null || !price.isGreaterThanZero()) {
            failureMessage.add("Total price must be greater than zero");
        }
    }

    /* ============= BUILDER ============= */

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private UUID paymentId;
        private UUID orderId;
        private UUID customerId;
        private Money price;
        private PaymentStatus paymentStatus;
        private ZonedDateTime createdAt;

        public Builder paymentId(UUID paymentId) {
            this.paymentId = paymentId;
            return this;
        }

        public Builder orderId(UUID orderId) {
            this.orderId = orderId;
            return this;
        }

        public Builder customerId(UUID customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder price(Money price) {
            this.price = price;
            return this;
        }

        public Builder paymentStatus(PaymentStatus paymentStatus) {
            this.paymentStatus = paymentStatus;
            return this;
        }

        public Builder createdAt(ZonedDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Payment build() {
            return new Payment(this);
        }
    }
}

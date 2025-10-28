package com.food.ordering.system.event;

import com.food.ordering.system.entity.Payment;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.List;

@Getter
@Setter
// Sự kiện Payment-Service phát ra gửi qua Kafka (gửi thông tin thay đổi qua các service khác)
// -> KL: Thông báo cho hệ thống biết chuyện gì xảy ra trong domain payment
// Làm template chung cho các class kế thừa (các event trong payment: complete, cancel, fail)
public abstract class PaymentEvent{
    private final Payment payment;
    private final ZonedDateTime createdAt;
    private final List<String> failureMessage;

    protected PaymentEvent(Payment payment, ZonedDateTime createdAt, List<String> failureMessage) {
        this.payment = payment;
        this.createdAt = createdAt;
        this.failureMessage = failureMessage;
    }
}

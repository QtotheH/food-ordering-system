package com.food.ordering.system.kafka.message;

import com.food.ordering.system.valueobject.PaymentStatus;
import lombok.*;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponseMessage {
    private UUID eventId;
    private ZonedDateTime createdAt;
    private UUID paymentId;
    private UUID orderId;
    private PaymentStatus paymentStatus;
    private List<String> failureMessages;
}

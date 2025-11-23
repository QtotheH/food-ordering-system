package com.food.ordering.system.payment.service.domain.entity;

import com.food.ordering.system.payment.service.domain.entity.Payment;
import com.food.ordering.system.valueobject.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)   // Bắt buộc phải có
@DisplayName("Payment.validatePayment() tests")
public class PaymentTest {
    @Test
    @DisplayName("Thành công: trường hợp giá hợp lệ")
    void validatePayment_validPrice_noError() {
        List<String> failures = new ArrayList<>();
        Payment payment = Payment.builder()
                .orderId(UUID.randomUUID())
                .customerId(UUID.randomUUID())
                .price(new Money(BigDecimal.valueOf(100))) // hợp lệ
                .build();

        payment.validatePayment(failures);

        assertTrue(failures.isEmpty());
    }

    @Test
    @DisplayName("Ném lỗi khi giá không hợp lệ")
    void validatePayment_validPrice_addsError() {
        List<String> failures = new ArrayList<>();
        Payment payment = Payment.builder()
                .orderId(UUID.randomUUID())
                .customerId(UUID.randomUUID())
                .price(new Money(BigDecimal.valueOf(-1))) // hợp lệ
                .build();

        payment.validatePayment(failures);

        assertFalse(failures.isEmpty());
        assertEquals("Total price must be greater than zero", failures.get(0));
    }

}


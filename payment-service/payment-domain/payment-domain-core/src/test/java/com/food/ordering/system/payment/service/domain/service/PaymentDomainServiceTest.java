package com.food.ordering.system.payment.service.domain.service;

import com.food.ordering.system.payment.service.domain.entity.CreditEntry;
import com.food.ordering.system.payment.service.domain.entity.CreditHistory;
import com.food.ordering.system.payment.service.domain.entity.Payment;
import com.food.ordering.system.payment.service.domain.event.PaymentCancelledEvent;
import com.food.ordering.system.payment.service.domain.event.PaymentCompletedEvent;
import com.food.ordering.system.payment.service.domain.event.PaymentEvent;
import com.food.ordering.system.payment.service.domain.event.PaymentFailedEvent;
import com.food.ordering.system.payment.service.domain.service.PaymentDomainService;
import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.PaymentStatus;
import com.food.ordering.system.payment.service.domain.valueobject.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentDomainService Test")
public class PaymentDomainServiceTest {

    private PaymentDomainService service;

    @Mock
    private CreditEntry creditEntry;

    @Mock
    private CreditHistory creditHistory;

    @BeforeEach
    void setUp() {
        service = new PaymentDomainService();
    }

    // ======================================================
    //  Test validateAndInitiatePayment()
    // ======================================================

    /* Test case 1: Thanh toán thành công (payment hợp lệ, có credit, đủ tiền) */
    @Test
    @DisplayName("validateAndInitiatePayment - Success when payment valid and balance is enough")
    void validateAndInitiatePayment_Success() {
        // Arrange
        UUID customerId = UUID.randomUUID();
        Money price = new Money(new BigDecimal("100.00"));

        Payment payment = Payment.builder()
                .customerId(customerId)
                .orderId(UUID.randomUUID())
                .price(price)
                .build();

        // đủ tiền: 200 > 100
        when(creditEntry.getTotalCreditAmount())
                .thenReturn(new Money(new BigDecimal("200.00")));

        // Act
        PaymentEvent event = service.validateAndInitiatePayment(
                payment,
                Optional.of(creditEntry),
                creditHistory
        );

        // Assert
        assertTrue(event instanceof PaymentCompletedEvent,
                "Should return PaymentCompletedEvent when success");
        assertEquals(PaymentStatus.COMPLETED, payment.getPaymentStatus());
        assertNotNull(event.getCreatedAt());

        // verify subtract và ghi lịch sử DEBIT
        verify(creditEntry, times(1)).subtractCreditAmount(price);
        verify(creditHistory, times(1))
                .initiateCreditHistory(customerId, price, TransactionType.DEBIT);
    }

    /* Test case 2: Thất bại vì không có CreditEntry */
    @Test
    @DisplayName("validateAndInitiatePayment - Fail when CreditEntry is empty")
    void validateAndInitiatePayment_NoCreditEntry_Fail() {
        // Arrange
        Payment payment = Payment.builder()
                .customerId(UUID.randomUUID())
                .orderId(UUID.randomUUID())
                .price(new Money(new BigDecimal("100.00")))
                .build();

        // Act
        PaymentEvent event = service.validateAndInitiatePayment(
                payment,
                Optional.empty(),
                creditHistory
        );

        // Assert
        assertTrue(event instanceof PaymentFailedEvent,
                "Should return PaymentFailedEvent when creditEntry is empty");
        assertEquals(PaymentStatus.FAILED, payment.getPaymentStatus());

        // Không được trừ tiền, không ghi lịch sử vì đã fail
        verify(creditEntry, never()).subtractCreditAmount(any());
        verify(creditHistory, never())
                .initiateCreditHistory(any(), any(), any());
    }

    /* Test case 3: Thất bại vì không đủ tiền trong credit */
    @Test
    @DisplayName("validateAndInitiatePayment - Fail when balance is not enough")
    void validateAndInitiatePayment_InsufficientBalance_Fail() {
        // Arrange
        UUID customerId = UUID.randomUUID();
        Money price = new Money(new BigDecimal("300.00"));

        Payment payment = Payment.builder()
                .customerId(customerId)
                .orderId(UUID.randomUUID())
                .price(price)
                .build();

        // không đủ tiền: 100 < 300
        when(creditEntry.getTotalCreditAmount())
                .thenReturn(new Money(new BigDecimal("100.00")));

        // Act
        PaymentEvent event = service.validateAndInitiatePayment(
                payment,
                Optional.of(creditEntry),
                creditHistory
        );

        // Assert
        assertTrue(event instanceof PaymentFailedEvent,
                "Should return PaymentFailedEvent when balance is not enough");
        assertEquals(PaymentStatus.FAILED, payment.getPaymentStatus());

        // Không được trừ tiền, không ghi lịch sử
        verify(creditEntry, never()).subtractCreditAmount(any());
        verify(creditHistory, never())
                .initiateCreditHistory(any(), any(), any());
    }


    /* Test case 4: Payment không hợp lệ do validatePayment thêm lỗi */
    @Test
    @DisplayName("validateAndInitiatePayment - Fail when payment.validatePayment adds failure")
    void validateAndInitiatePayment_InvalidPayment_Fail() {
        // Arrange
        UUID customerId = UUID.randomUUID();
        Money price = new Money(new BigDecimal("100.00"));

        Payment realPayment = Payment.builder()
                .customerId(customerId)
                .orderId(UUID.randomUUID())
                .price(price)
                .build();

        // dùng spy để kiểm soát hành vi validatePayment
        Payment payment = spy(realPayment);

        // Mỗi lần validatePayment được gọi sẽ thêm 1 lỗi vào failureMessages
        doAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            var failures = (java.util.List<String>) invocation.getArgument(0);
            failures.add("Payment is invalid");
            return null;
        }).when(payment).validatePayment(anyList());

        // credit vẫn đủ tiền để chắc chắn fail là do validatePayment
        when(creditEntry.getTotalCreditAmount())
                .thenReturn(new Money(new BigDecimal("500.00")));

        // Act
        PaymentEvent event = service.validateAndInitiatePayment(
                payment,
                Optional.of(creditEntry),
                creditHistory
        );

        // Assert
        assertTrue(event instanceof PaymentFailedEvent);
        assertEquals(PaymentStatus.FAILED, payment.getPaymentStatus());

        // Vì đã có lỗi từ validatePayment nên không được trừ tiền, không ghi lịch sử
        verify(creditEntry, never()).subtractCreditAmount(any());
        verify(creditHistory, never())
                .initiateCreditHistory(any(), any(), any());
    }

    // ======================================================
    //  Test validateAndCancelPayment()
    // ======================================================

    /* Test case 5: Hủy thanh toán thành công */
    @Test
    @DisplayName("validateAndCancelPayment - Success")
    void validateAndCancelPayment_Success() {
        // Arrange
        UUID customerId = UUID.randomUUID();
        Money price = new Money(new BigDecimal("120.00"));

        Payment payment = Payment.builder()
                .customerId(customerId)
                .orderId(UUID.randomUUID())
                .paymentStatus(PaymentStatus.COMPLETED)
                .price(price)
                .build();

        // Act
        PaymentEvent event = service.validateAndCancelPayment(
                payment, creditEntry, creditHistory);

        // Assert
        assertTrue(event instanceof PaymentCancelledEvent);
        assertEquals(PaymentStatus.CANCELLED, payment.getPaymentStatus());

        verify(creditEntry, times(1)).addCreditAmount(price);
        verify(creditHistory, times(1))
                .initiateCreditHistory(customerId, price, TransactionType.CREDIT);
    }

}


package com.food.ordering.system.service;

import com.food.ordering.system.entity.CreditEntry;
import com.food.ordering.system.entity.Payment;
import com.food.ordering.system.event.PaymentCancelledEvent;
import com.food.ordering.system.event.PaymentCompletedEvent;
import com.food.ordering.system.event.PaymentEvent;
import com.food.ordering.system.event.PaymentFailedEvent;
import com.food.ordering.system.valueobject.PaymentStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class PaymentDomainServiceImpl implements PaymentDomainService{

    @Override
    public PaymentEvent validateAndInitiatePayment(Payment payment, Optional<CreditEntry> creditEntry, List<String> failureMessages) {
        payment.initiatePayment();
        // check if creditEntry exists
        if(creditEntry.isEmpty()){
            failureMessages.add("Could not find credit entry for customer: " + payment.getCustomerId());
        } else{
            payment.validatePayment(failureMessages);
            validateAndSubtractCreditEntry(payment, creditEntry, failureMessages);
        }

        // Nếu không xảy ra lỗi nào
        if(failureMessages.isEmpty()) {
            log.info("Payment is initiated for order id {}", payment.getOrderId());
            // Cập nhật trạng thái Payment
            payment.setPaymentStatus(PaymentStatus.COMPLETED);
            // Trả về PaymentCompletedEvent
            return new PaymentCompletedEvent(payment,
                    ZonedDateTime.now());
        } else {
            // Trả về FAILED nếu không hợp lệ
            log.info("Payment initiation is failed for order id {}",
                    payment.getOrderId());
            payment.setPaymentStatus(PaymentStatus.FAILED);
            return new PaymentFailedEvent(payment,
                    ZonedDateTime.now(), failureMessages);
        }
    }

    @Override
    public PaymentEvent validateAndCancelPayment(Payment payment, CreditEntry creditEntry, List<String> failureMessages) {
        payment.validatePayment(failureMessages);

        // Cộng lại số tiền đã trừ
        addCreditEntry(payment, creditEntry);

        if(failureMessages.isEmpty()) {
            log.info("Payment is cancelled for order id {}", payment.getOrderId());
            return new PaymentCancelledEvent(payment,
                    ZonedDateTime.now());
        } else {
            log.info("Payment cancellation is failed for order id {}",
                    payment.getOrderId());
            payment.setPaymentStatus(PaymentStatus.FAILED);
            return new PaymentFailedEvent(payment,
                    ZonedDateTime.now(), failureMessages);
        }
    }

    // Validate: Kiểm tra xem số tiền cần thanh toán có > số dư hiện tại hay không?
    private void validateAndSubtractCreditEntry(Payment payment, Optional<CreditEntry> creditEntry, List<String> failureMessages) {
        if(creditEntry.isPresent() &&
            payment.getPrice().isGreaterThan(creditEntry.get().getTotalCreditAmount())){
            log.error("Customer with id: {} doesn't have enough money in " +
                    "credit for payment", payment.getCustomerId());
            failureMessages.add("Customer with id: " + payment.getCustomerId() + "doesn't have enough money in credit for payment");
        }else{
            creditEntry.get().subtractCreditAmount(payment.getPrice());
        }
    }

    private void addCreditEntry(Payment payment, CreditEntry creditEntry) {
        creditEntry.addCreditAmount(payment.getPrice());
    }
}


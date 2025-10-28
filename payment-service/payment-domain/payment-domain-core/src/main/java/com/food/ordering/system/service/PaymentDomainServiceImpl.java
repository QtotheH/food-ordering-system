package com.food.ordering.system.service;

import com.food.ordering.system.entity.CreditEntry;
import com.food.ordering.system.entity.Payment;
import com.food.ordering.system.event.PaymentCancelledEvent;
import com.food.ordering.system.event.PaymentCompletedEvent;
import com.food.ordering.system.event.PaymentEvent;
import com.food.ordering.system.event.PaymentFailedEvent;
import com.food.ordering.system.valueobject.PaymentStatus;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

public class PaymentDomainServiceImpl implements PaymentDomainService{

    @Override
    public PaymentEvent validateAndInitiatePayment(Payment payment, CreditEntry creditEntry, List<String> failureMessages) {
        payment.validatePayment(failureMessages);
        payment.initializePayment();

        validateCreditEntry(payment, creditEntry, failureMessages);
        subtractCreditEntry(payment, creditEntry);

        // Nếu không xảy ra lỗi nào
        if(failureMessages.isEmpty()) {
//            log.info("Payment is initiated for order id {}", payment.getOrderId());

            // Cập nhật trạng thái Payment
            payment.setPaymentStatus(PaymentStatus.COMPLETED);
            // Trả về PaymentCompletedEvent
            return new PaymentCompletedEvent(payment,
                    ZonedDateTime.now(ZoneId.of("UTC")));
        } else { // Trả về FAILED nếu không hợp lệ
//            log.info("Payment initiation is failed for order id {}",
//                    payment.getOrderId());
            payment.setPaymentStatus(PaymentStatus.FAILED);
            return new PaymentFailedEvent(payment,
                    ZonedDateTime.now(ZoneId.of("UTC")), failureMessages);
        }
    }

    @Override
    public PaymentEvent validateAndCancelPayment(Payment payment, CreditEntry creditEntry, List<String> failureMessages) {
        payment.validatePayment(failureMessages);

        // Cộng lại số tiền đã trừ
        addCreditEntry(payment, creditEntry);

        if(failureMessages.isEmpty()) {
//            log.info("Payment is cancelled for order id {}", payment.getOrderId());
            return new PaymentCancelledEvent(payment,
                    ZonedDateTime.now(ZoneId.of("UTC")));
        } else {
//            log.info("Payment cancellation is failed for order id {}",
//                    payment.getOrderId());
            payment.setPaymentStatus(PaymentStatus.FAILED);
            return new PaymentFailedEvent(payment,
                    ZonedDateTime.now(ZoneId.of("UTC")), failureMessages);
        }
    }

    // Validate: Kiểm tra xem số tiền cần thanh toán có > số dư hiện tại hay không?
    private void validateCreditEntry(Payment payment, CreditEntry creditEntry, List<String> failureMessages) {
        if(payment.getPrice().isGreaterThan(creditEntry.getTotalCreditAmount())) {
//            log.error("Customer with id: {} doesn't have enough money in " +
//                    "credit for payment", payment.getCustomerId());

            failureMessages.add("Customer with id: " + payment.getCustomerId() + "doesn't have enough money in credit for payment");
        }
    }

    // Trừ tiền trong số dư hiện tại
    private void subtractCreditEntry(Payment payment, CreditEntry creditEntry) {
        creditEntry.subtractCreditAmount(payment.getPrice());
    }

    private void addCreditEntry(Payment payment, CreditEntry creditEntry) {
        creditEntry.addCreditAmount(payment.getPrice());
    }
}


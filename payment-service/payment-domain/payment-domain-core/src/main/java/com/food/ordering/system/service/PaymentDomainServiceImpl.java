package com.food.ordering.system.service;

import com.food.ordering.system.entity.CreditEntry;
import com.food.ordering.system.entity.CreditHistory;
import com.food.ordering.system.entity.Payment;
import com.food.ordering.system.event.PaymentCancelledEvent;
import com.food.ordering.system.event.PaymentCompletedEvent;
import com.food.ordering.system.event.PaymentEvent;
import com.food.ordering.system.event.PaymentFailedEvent;
import com.food.ordering.system.exception.PaymentDomainException;
import com.food.ordering.system.valueobject.PaymentStatus;
import com.food.ordering.system.valueobject.TransactionType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class PaymentDomainServiceImpl implements PaymentDomainService{

    @Override
    public PaymentEvent validateAndInitiatePayment(Payment payment, Optional<CreditEntry> creditEntry, CreditHistory creditHistory) {
        payment.initiatePayment();
        List<String> failureMessages = new ArrayList<>();
        payment.validatePayment(failureMessages);
        validateAndSubtractCreditEntry(payment, creditEntry, creditHistory, failureMessages);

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
    public PaymentEvent validateAndCancelPayment(Payment payment, CreditEntry creditEntry, CreditHistory creditHistory) {
        // check if order is already paid (payment is existed) and payment's price is valid
        log.info("Payment is cancelled for order id {}", payment.getOrderId());
        addCreditEntry(payment, creditEntry, creditHistory);
        payment.setPaymentStatus(PaymentStatus.CANCELLED);
        return new PaymentCancelledEvent(payment,
                ZonedDateTime.now());
    }

    // Validate: Kiểm tra xem số tiền cần thanh toán có > số dư hiện tại hay không?
    private void validateAndSubtractCreditEntry(Payment payment, Optional<CreditEntry> creditEntry, CreditHistory creditHistory, List<String> failureMessages) {
        if(creditEntry.isEmpty()){
            log.error("Cannot find credit entry with customerId: {}", payment.getCustomerId());
            failureMessages.add("Cannot find credit entry with customerId: " + payment.getCustomerId());
        }else if(payment.getPrice().isGreaterThan(creditEntry.get().getTotalCreditAmount())){
            log.error("Customer with id: {} doesn't have enough money in " +
                    "credit for payment", payment.getCustomerId());
            failureMessages.add("Customer with id: " + payment.getCustomerId() + "doesn't have enough money in credit for payment");
        }
        if(failureMessages.isEmpty()){
            creditEntry.get().subtractCreditAmount(payment.getPrice());
            creditHistory.initiateCreditHistory(payment.getCustomerId(), payment.getPrice(), TransactionType.DEBIT);
        }
    }

    private void addCreditEntry(Payment payment, CreditEntry creditEntry, CreditHistory creditHistory) {
        // if payment record and creditEntry are exist
        creditEntry.addCreditAmount(payment.getPrice());
        creditHistory.initiateCreditHistory(payment.getCustomerId(), payment.getPrice(), TransactionType.CREDIT);
    }
}


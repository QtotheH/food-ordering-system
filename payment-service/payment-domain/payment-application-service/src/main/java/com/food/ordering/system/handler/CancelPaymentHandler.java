package com.food.ordering.system.handler;

import com.food.ordering.system.dto.PaymentRequest;
import com.food.ordering.system.entity.CreditEntry;
import com.food.ordering.system.entity.CreditHistory;
import com.food.ordering.system.entity.Payment;
import com.food.ordering.system.event.PaymentEvent;
import com.food.ordering.system.exception.PaymentApplicationServiceException;
import com.food.ordering.system.mapper.PaymentDataMapper;
import com.food.ordering.system.ports.output.repository.CreditEntryRepository;
import com.food.ordering.system.ports.output.repository.CreditHistoryRepository;
import com.food.ordering.system.ports.output.repository.PaymentRepository;
import com.food.ordering.system.service.PaymentDomainService;
import com.food.ordering.system.valueobject.TransactionType;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class CancelPaymentHandler {
    private final PaymentDomainService paymentDomainService;
    private final PaymentDataMapper mapper;
    private final PaymentRepository paymentRepository;
    private final CreditEntryRepository creditEntryRepository;
    private final CreditHistoryRepository creditHistoryRepository;

    public CancelPaymentHandler(PaymentDomainService paymentDomainService, PaymentDataMapper mapper, PaymentRepository paymentRepository, CreditEntryRepository creditEntryRepository, CreditHistoryRepository creditHistoryRepository) {
        this.paymentDomainService = paymentDomainService;
        this.mapper = mapper;
        this.paymentRepository = paymentRepository;
        this.creditEntryRepository = creditEntryRepository;
        this.creditHistoryRepository = creditHistoryRepository;
    }

    @Transactional
    public PaymentEvent cancelPayment(PaymentRequest paymentRequest) {
//        log.info("Receive payment rollback event for order id: {}",
//                paymentRequest.getOrderId());

        Optional<Payment> paymentResponse =
                paymentRepository.findByOrderId(paymentRequest.getOrderId());

        // Không tìm thấy payment có order id phù hợp
        if(paymentResponse.isEmpty()) {
    //            log.error("Payment with order id {} could not be found!",
    //                    paymentRequest.getOrderId());
            throw new PaymentApplicationServiceException("Payment with order " +
                    "id " + paymentRequest.getOrderId() + "could not be found" +
                    ".");
        }

        Payment payment = paymentResponse.get();
        CreditEntry creditEntry = getCreditEntry(payment.getCustomerId());
        List<String> failureMessage = new ArrayList<>();

        PaymentEvent paymentEvent =
                paymentDomainService.validateAndCancelPayment(payment,
                        creditEntry, failureMessage);

        persistDbObjects(payment, failureMessage, creditEntry, TransactionType.CREDIT);

        return paymentEvent;
    }

    private void persistDbObjects(Payment payment, List<String> failureMessages, CreditEntry creditEntry, TransactionType transactionType) {
        paymentRepository.save(payment);
        if(failureMessages.isEmpty()){
            creditEntryRepository.save(creditEntry);
            creditHistoryRepository.save(CreditHistory.builder()
                    .customerId(payment.getCustomerId())
                    .amount(payment.getPrice())
                    .transactionType(transactionType)
                    .build());
        }
    }

    private CreditEntry getCreditEntry(UUID customerId) {
        Optional<CreditEntry> creditEntry = creditEntryRepository.findByCustomerId(customerId);
        if (creditEntry.isEmpty()) {
//            log.error("Could not find credit entry for customer: {}", customerId);
            throw new PaymentApplicationServiceException("Could not find credit entry for customer: " +
                    customerId);
        }
        return creditEntry.get();
    }
}

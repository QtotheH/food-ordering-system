package com.food.ordering.system.handler;

import com.food.ordering.system.dto.PaymentRequest;
import com.food.ordering.system.entity.CreditEntry;
import com.food.ordering.system.entity.CreditHistory;
import com.food.ordering.system.entity.Payment;
import com.food.ordering.system.event.PaymentEvent;
import com.food.ordering.system.mapper.PaymentDataMapper;
import com.food.ordering.system.ports.output.repository.CreditEntryRepository;
import com.food.ordering.system.ports.output.repository.CreditHistoryRepository;
import com.food.ordering.system.ports.output.repository.PaymentRepository;
import com.food.ordering.system.service.PaymentDomainService;
import com.food.ordering.system.valueobject.TransactionType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Nhận PaymentRequest từ input port (impl) -> Map từ PaymentRequest (DTO)
// sang Payment (enitity) -> Gọi PaymentDomainService để xử lý logic -> Lưu
// kết quả qua repository -> fire event qua output port (publisher)
@Service
public class CompletePaymentHandler {
    private final PaymentDomainService paymentDomainService;
    private final PaymentDataMapper mapper;
    private final PaymentRepository paymentRepository;
    private final CreditEntryRepository creditEntryRepository;
    private final CreditHistoryRepository creditHistoryRepository;

    public CompletePaymentHandler(PaymentDomainService paymentDomainService,
                                  PaymentDataMapper mapper,
                                  PaymentRepository paymentRepository,
                                  CreditEntryRepository creditEntryRepository,
                                  CreditHistoryRepository creditHistoryRepository) {
        this.paymentDomainService = paymentDomainService;
        this.mapper = mapper;
        this.paymentRepository = paymentRepository;
        this.creditEntryRepository = creditEntryRepository;
        this.creditHistoryRepository = creditHistoryRepository;
    }

    @Transactional
    public PaymentEvent completePayment(PaymentRequest paymentRequest){
//        log.info("Received payment complete event for orderId: {}", paymentRequest.getOrderId());
        // DTO -> Entity
        Payment payment = mapper.paymentRequestToPayment(paymentRequest);

        List<String> failureMessages = new ArrayList<>();
        Optional<CreditEntry> creditEntry = creditEntryRepository.findByCustomerId(payment.getCustomerId());

        PaymentEvent paymentEvent = paymentDomainService.validateAndInitiatePayment(payment, creditEntry, failureMessages);

        // persist to database
        persistDbObjects(payment, creditEntry, TransactionType.DEBIT, failureMessages);

        return paymentEvent;
    }

    private void persistDbObjects(Payment payment, Optional<CreditEntry> creditEntry, TransactionType transactionType, List<String> failureMessages) {
        paymentRepository.save(payment);
        if(creditEntry.isPresent() && !failureMessages.isEmpty()) {
            creditEntryRepository.save(creditEntry.get());
            creditHistoryRepository.save(CreditHistory.builder()
                    .customerId(payment.getCustomerId())
                    .amount(payment.getPrice())
                    .transactionType(transactionType)
                    .build());
        }
    }

}


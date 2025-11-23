package com.food.ordering.system.payment.service.domain.handler;

import com.food.ordering.system.payment.service.domain.dto.PaymentRequest;
import com.food.ordering.system.payment.service.domain.entity.CreditEntry;
import com.food.ordering.system.payment.service.domain.entity.CreditHistory;
import com.food.ordering.system.payment.service.domain.entity.Payment;
import com.food.ordering.system.payment.service.domain.event.PaymentEvent;
import com.food.ordering.system.payment.service.domain.mapper.PaymentDataMapper;
import com.food.ordering.system.payment.service.domain.outbox.model.PaymentResponseEventMessage;
import com.food.ordering.system.payment.service.domain.ports.output.repository.CreditEntryRepository;
import com.food.ordering.system.payment.service.domain.ports.output.repository.CreditHistoryRepository;
import com.food.ordering.system.payment.service.domain.ports.output.repository.OrderOutboxRepository;
import com.food.ordering.system.payment.service.domain.ports.output.repository.PaymentRepository;
import com.food.ordering.system.payment.service.domain.service.PaymentDomainService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

// Nhận PaymentRequest từ input port (impl) -> Map từ PaymentRequest (DTO)
// sang Payment (enitity) -> Gọi PaymentDomainService để xử lý logic -> Lưu
// kết quả qua repository -> fire event qua output port (publisher)
@Service
public class CompletePaymentHandler {
    private final PaymentDomainService service;
    private final PaymentDataMapper mapper;
    private final PaymentRepository paymentRepository;
    private final CreditEntryRepository creditEntryRepository;
    private final CreditHistoryRepository creditHistoryRepository;
    private final OrderOutboxRepository outboxRepository;

    public CompletePaymentHandler(PaymentDomainService service,
                                  PaymentDataMapper mapper,
                                  PaymentRepository paymentRepository,
                                  CreditEntryRepository creditEntryRepository,
                                  CreditHistoryRepository creditHistoryRepository, OrderOutboxRepository outboxRepository) {
        this.service = service;
        this.mapper = mapper;
        this.paymentRepository = paymentRepository;
        this.creditEntryRepository = creditEntryRepository;
        this.creditHistoryRepository = creditHistoryRepository;
        this.outboxRepository = outboxRepository;
    }

    @Transactional
    public void completePayment(PaymentRequest paymentRequest){
//        log.info("Received payment complete event for orderId: {}", paymentRequest.getOrderId());
        // DTO -> Entity
        Payment payment = mapper.paymentRequestToPayment(paymentRequest);

        Optional<CreditEntry> creditEntry = creditEntryRepository.findByCustomerId(paymentRequest.getCustomerId());
        CreditHistory creditHistory = new CreditHistory();
        PaymentEvent event = service.validateAndInitiatePayment(payment, creditEntry, creditHistory);
        PaymentResponseEventMessage message = mapper.paymentEventToPaymentResponseEventMessage(event);

        // persist to database
        persistDbObjects(payment, creditEntry, creditHistory, event.getFailureMessage());
        outboxRepository.save(message);
    }

    private void persistDbObjects(Payment payment, Optional<CreditEntry> creditEntry, CreditHistory creditHistory, List<String> failureMessages) {
        paymentRepository.save(payment);
        if(creditEntry.isPresent() && failureMessages.isEmpty()) {
            creditEntryRepository.save(creditEntry.get());
            creditHistoryRepository.save(creditHistory);
        }
    }

}


package com.food.ordering.system.payment.service.domain.handler;

import com.food.ordering.system.payment.service.domain.dto.PaymentRequest;
import com.food.ordering.system.payment.service.domain.entity.CreditEntry;
import com.food.ordering.system.payment.service.domain.entity.CreditHistory;
import com.food.ordering.system.payment.service.domain.entity.Payment;
import com.food.ordering.system.payment.service.domain.event.PaymentEvent;
import com.food.ordering.system.payment.service.domain.exception.PaymentNotFoundException;
import com.food.ordering.system.payment.service.domain.mapper.PaymentDataMapper;
import com.food.ordering.system.payment.service.domain.outbox.model.PaymentResponseEventMessage;
import com.food.ordering.system.payment.service.domain.ports.output.repository.CreditEntryRepository;
import com.food.ordering.system.payment.service.domain.ports.output.repository.CreditHistoryRepository;
import com.food.ordering.system.payment.service.domain.ports.output.repository.OrderOutboxRepository;
import com.food.ordering.system.payment.service.domain.ports.output.repository.PaymentRepository;
import com.food.ordering.system.payment.service.domain.service.PaymentDomainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class CancelPaymentHandler {
    private final PaymentDataMapper mapper;
    private final PaymentDomainService service;
    private final PaymentRepository paymentRepository;
    private final CreditEntryRepository creditEntryRepository;
    private final CreditHistoryRepository creditHistoryRepository;
    private final OrderOutboxRepository outboxRepository;

    public CancelPaymentHandler(PaymentDataMapper mapper,
                                PaymentDomainService service,
                                PaymentRepository paymentRepository,
                                CreditEntryRepository creditEntryRepository,
                                CreditHistoryRepository creditHistoryRepository,
                                OrderOutboxRepository outboxRepository) {
        this.mapper = mapper;
        this.service = service;
        this.paymentRepository = paymentRepository;
        this.creditEntryRepository = creditEntryRepository;
        this.creditHistoryRepository = creditHistoryRepository;
        this.outboxRepository = outboxRepository;
    }

    @Transactional
    public void cancelPayment(PaymentRequest paymentRequest) {
        log.info("Receive payment rollback event for order id: {}",
                paymentRequest.getOrderId());

        Payment payment = paymentRepository.findByOrderId(paymentRequest.getOrderId())
                        .orElseThrow(
                                ()-> new PaymentNotFoundException("Payment with order " +
                                        "id " + paymentRequest.getOrderId() + "could not be found" +
                                        ".")
                        );

        CreditEntry creditEntry = creditEntryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(
                        ()-> new PaymentNotFoundException("Could not find credit entry for customer: " +
                                payment.getCustomerId())
                );;

        CreditHistory creditHistory = new CreditHistory();
        PaymentEvent event =
                service.validateAndCancelPayment(payment,
                        creditEntry, creditHistory);
        PaymentResponseEventMessage message = mapper.paymentEventToPaymentResponseEventMessage(event);

        persistDbObjects(payment, creditEntry, creditHistory);
        outboxRepository.save(message);
    }

    private void persistDbObjects(Payment payment, CreditEntry creditEntry, CreditHistory creditHistory) {
        paymentRepository.save(payment);
        creditEntryRepository.save(creditEntry);
        creditHistoryRepository.save(creditHistory);
    }
}

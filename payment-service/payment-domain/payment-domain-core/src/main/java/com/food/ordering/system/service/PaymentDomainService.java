package com.food.ordering.system.service;

import com.food.ordering.system.entity.CreditEntry;
import com.food.ordering.system.entity.Payment;
import com.food.ordering.system.event.PaymentEvent;

import java.util.List;

public interface PaymentDomainService {
    PaymentEvent validateAndInitiatePayment(Payment payment,
                                            CreditEntry creditEntry,
                                            List<String> failureMessages);

    PaymentEvent validateAndCancelPayment(Payment payment,
                                          CreditEntry creditEntry,
                                          List<String> failureMessages);
}

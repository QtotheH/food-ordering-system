package com.food.ordering.system.service;

import com.food.ordering.system.entity.CreditEntry;
import com.food.ordering.system.entity.CreditHistory;
import com.food.ordering.system.entity.Payment;
import com.food.ordering.system.event.PaymentEvent;
import org.springframework.lang.Nullable;

import java.util.List;
import java.util.Optional;

public interface PaymentDomainService {
    PaymentEvent validateAndInitiatePayment(Payment payment,
                                            Optional<CreditEntry> creditEntry,
                                            CreditHistory creditHistory);

    PaymentEvent validateAndCancelPayment(Payment payment,
                                          CreditEntry creditEntry,
                                          CreditHistory creditHistory);
}

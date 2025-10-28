package com.food.ordering.system.ports.output.repository;

import com.food.ordering.system.entity.CreditEntry;

import java.util.Optional;
import java.util.UUID;

public interface CreditEntryRepository {
    CreditEntry save(CreditEntry creditEntry);

    // DB -> return optional chứa object đó; còn không -> return Optional.empty()
    // Lấy object .get()
    Optional<CreditEntry> findByCustomerId(UUID customerId);
}

package com.food.ordering.system.adapter;

import com.food.ordering.system.entity.CreditEntry;
import com.food.ordering.system.entity.CreditEntryEntity;
import com.food.ordering.system.mapper.CreditEntryDataAccessMapper;
import com.food.ordering.system.ports.output.repository.CreditEntryRepository;
import com.food.ordering.system.repository.CreditEntryJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class CreditEntryRepositoryImpl implements CreditEntryRepository {
    private final CreditEntryDataAccessMapper mapper;
    private final CreditEntryJpaRepository creditEntryJpaRepository;

    public CreditEntryRepositoryImpl(CreditEntryDataAccessMapper mapper, CreditEntryJpaRepository creditEntryJpaRepository) {
        this.mapper = mapper;
        this.creditEntryJpaRepository = creditEntryJpaRepository;
    }


    @Override
    public CreditEntry save(CreditEntry creditEntry) {
        CreditEntryEntity creditEntryEntity =
                mapper.creditEntryToCreditEntryEntity(creditEntry);
        CreditEntryEntity savedCreditEntry =
                creditEntryJpaRepository.save(creditEntryEntity);
        return mapper.creditEntryEntityToCreditEntry(savedCreditEntry);
    }

    @Override
    public Optional<CreditEntry> findByCustomerId(UUID customerId) {
        return creditEntryJpaRepository.findByCustomerId(customerId)
                .map(mapper::creditEntryEntityToCreditEntry);
    }
}


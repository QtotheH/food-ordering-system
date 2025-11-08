package com.food.ordering.system.mapper;

import com.food.ordering.system.entity.CreditHistory;
import com.food.ordering.system.entity.CreditHistoryEntity;
import com.food.ordering.system.valueobject.Money;
import org.springframework.stereotype.Component;

@Component
public class CreditHistoryDataAccessMapper {
    public CreditHistory creditHistoryEntityToCreditHistory(CreditHistoryEntity creditHistoryEntity) {
        return CreditHistory.builder()
                .creditHistoryId(creditHistoryEntity.getId())
                .customerId(creditHistoryEntity.getCustomerId())
                .amount(new Money(creditHistoryEntity.getAmount()))
                .transactionType(creditHistoryEntity.getType())
                .build();
    }

    public CreditHistoryEntity creditHistoryToCreditHistoryEntity(CreditHistory creditHistory) {
        return CreditHistoryEntity.builder()
                .id(creditHistory.getCreditHistoryId())
                .customerId(creditHistory.getCustomerId())
                .amount(creditHistory.getAmount().getAmount())
                .type(creditHistory.getTransactionType())
                .build();
    }
}

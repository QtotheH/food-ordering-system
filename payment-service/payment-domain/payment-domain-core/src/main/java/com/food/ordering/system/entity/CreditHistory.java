package com.food.ordering.system.entity;

import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.TransactionType;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditHistory {
    private UUID creditHistoryId;
    private UUID customerId;
    private Money amount;
    private TransactionType transactionType;

    public void initiateCreditHistory(UUID customerId, Money amount, TransactionType transactionType){
        creditHistoryId = UUID.randomUUID();
        this.customerId = customerId;
        this.amount = amount;
        this.transactionType = transactionType;
    }
}

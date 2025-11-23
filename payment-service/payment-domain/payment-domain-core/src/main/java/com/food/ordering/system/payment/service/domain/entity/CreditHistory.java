package com.food.ordering.system.payment.service.domain.entity;

import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.payment.service.domain.valueobject.TransactionType;
import lombok.Getter;

import java.util.UUID;

@Getter
public class CreditHistory {
    private UUID creditHistoryId;
    private UUID customerId;
    private Money amount;
    private TransactionType transactionType;

    public CreditHistory(){}

    private CreditHistory(Builder builder) {
        this.creditHistoryId = builder.creditHistoryId;
        this.customerId = builder.customerId;
        this.amount = builder.amount;
        this.transactionType = builder.transactionType;
    }

    public void initiateCreditHistory(UUID customerId, Money amount, TransactionType transactionType){
        creditHistoryId = UUID.randomUUID();
        this.customerId = customerId;
        this.amount = amount;
        this.transactionType = transactionType;
    }

    /* ======== BUILDER ======== */

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private UUID creditHistoryId;
        private UUID customerId;
        private Money amount;
        private TransactionType transactionType;

        public Builder creditHistoryId(UUID creditHistoryId) {
            this.creditHistoryId = creditHistoryId;
            return this;
        }

        public Builder customerId(UUID customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder amount(Money amount) {
            this.amount = amount;
            return this;
        }

        public Builder transactionType(TransactionType transactionType) {
            this.transactionType = transactionType;
            return this;
        }

        public CreditHistory build() {
            return new CreditHistory(this);
        }
    }
}

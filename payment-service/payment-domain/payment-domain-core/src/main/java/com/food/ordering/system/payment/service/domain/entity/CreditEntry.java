package com.food.ordering.system.payment.service.domain.entity;

import com.food.ordering.system.valueobject.Money;
import lombok.Getter;

import java.util.UUID;

@Getter
public class CreditEntry {
    private UUID creditEntryId;
    private final UUID customerId;
    private Money totalCreditAmount;

    private CreditEntry(Builder builder) {
        this.creditEntryId = builder.creditEntryId;
        this.customerId = builder.customerId;
        this.totalCreditAmount = builder.totalCreditAmount;
    }

    public void addCreditAmount(Money amount) {
        totalCreditAmount = totalCreditAmount.add(amount);
    }

    public void subtractCreditAmount(Money amount) {
        totalCreditAmount = totalCreditAmount.subtract(amount);
    }

    /* ================= BUILDER ================= */

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private UUID creditEntryId;
        private UUID customerId;
        private Money totalCreditAmount;

        public Builder creditEntryId(UUID creditEntryId) {
            this.creditEntryId = creditEntryId;
            return this;
        }

        public Builder customerId(UUID customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder totalCreditAmount(Money totalCreditAmount) {
            this.totalCreditAmount = totalCreditAmount;
            return this;
        }

        public CreditEntry build() {
            return new CreditEntry(this);
        }
    }
}

package com.food.ordering.system.order.service.domain.valueobject;

import com.food.ordering.system.order.service.domain.exception.OrderDomainException;
import lombok.Getter;

import java.util.UUID;

@Getter
public class DeliveryAddress {
    // immutable
    private final String street;
    private final String postalCode;
    private final String city;

    // mutable
    private UUID id;

    private DeliveryAddress(Builder builder) {
        this.street = builder.street;
        this.postalCode = builder.postalCode;
        this.city = builder.city;
        this.id = builder.id;
    }

    public static Builder Builder(){
        return new Builder();
    }

    public void validateDeliveryAddress() throws OrderDomainException {
        if(street == null || street.isEmpty())
            throw new OrderDomainException("Street cannot be null or empty");

        if(city == null || city.isEmpty())
            throw new OrderDomainException("City cannot be null or empty");

        if(postalCode == null || postalCode.isEmpty())
            throw new OrderDomainException("Postal code must has 5 number");
    }

    /* ================= BUILDER ================= */

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String street;
        private String postalCode;
        private String city;
        private UUID id;

        public Builder street(String street) {
            this.street = street;
            return this;
        }

        public Builder postalCode(String postalCode) {
            this.postalCode = postalCode;
            return this;
        }

        public Builder city(String city) {
            this.city = city;
            return this;
        }

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public DeliveryAddress build() {
            return new DeliveryAddress(this);
        }
    }
}

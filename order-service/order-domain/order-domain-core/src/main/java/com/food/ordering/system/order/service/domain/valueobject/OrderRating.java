package com.food.ordering.system.order.service.domain.valueobject;

import lombok.Getter;

@Getter
public class OrderRating {
    public final int star;
    public final String comment;

    private OrderRating(Builder builder) {
        this.star = builder.star;
        this.comment = builder.comment;
    }


    public boolean validateRating(){
        // The star must be from 1 - 5
        return star >= 1 && star <=5;
    }

    /* ================= BUILDER ================= */

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private int star;
        private String comment;

        public Builder star(int star) {
            this.star = star;
            return this;
        }

        public Builder comment(String comment) {
            this.comment = comment;
            return this;
        }

        public OrderRating build() {
            return new OrderRating(this);
        }
    }
}

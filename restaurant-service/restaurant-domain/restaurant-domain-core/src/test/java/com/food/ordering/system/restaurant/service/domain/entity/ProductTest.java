package com.food.ordering.system.restaurant.service.domain.entity;

import com.food.ordering.system.valueobject.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EntityProductTest")
class ProductTest {

    private Money money(String value) {
        return new Money(new BigDecimal(value));
    }


    // ======================= isNameValid() ==========================

    @Test
    @DisplayName("isNameValid: rỗng -> false ; có ký tự -> true")
    void isNameValid_cases() {
        Product emptyName = Product.builder()
                .id(UUID.randomUUID())
                .name("   ") // Blank
                .quantity(5)
                .price(money("20000"))
                .restaurantId(UUID.randomUUID())
                .build();

        Product validName = Product.builder()
                .id(UUID.randomUUID())
                .name("Phở bò")
                .quantity(5)
                .price(money("20000"))
                .restaurantId(UUID.randomUUID())
                .build();

        assertFalse(emptyName.isNameValid());
        assertTrue(validName.isNameValid());
    }

    // ======================= isQuantityValid() ======================

    @Test
    @DisplayName("isQuantityValid: quantity <= 0 -> false, > 0 -> true")
    void isQuantityValid_cases() {
        Product zero = Product.builder()
                .id(UUID.randomUUID())
                .name("Gỏi cuốn")
                .quantity(0)
                .price(money("10000"))
                .restaurantId(UUID.randomUUID())
                .build();

        Product negative = Product.builder()
                .id(UUID.randomUUID())
                .name("Gỏi")
                .quantity(-3)
                .price(money("10000"))
                .restaurantId(UUID.randomUUID())
                .build();

        Product positive = Product.builder()
                .id(UUID.randomUUID())
                .name("Gỏi")
                .quantity(3)
                .price(money("10000"))
                .restaurantId(UUID.randomUUID())
                .build();

        assertFalse(zero.isQuantityValid());
        assertFalse(negative.isQuantityValid());
        assertTrue(positive.isQuantityValid());
    }

    // ======================= isPriceValid() =========================

    @Test
    @DisplayName("isPriceValid: null -> false, <= 0 -> false, > 0 -> true")
    void isPriceValid_cases() {
        Product nullPrice = Product.builder()
                .id(UUID.randomUUID())
                .name("Mì")
                .quantity(3)
                .price(null)
                .restaurantId(UUID.randomUUID())
                .build();

        Product zeroPrice = Product.builder()
                .id(UUID.randomUUID())
                .name("Mì")
                .quantity(3)
                .price(money("0"))
                .restaurantId(UUID.randomUUID())
                .build();

        Product negativePrice = Product.builder()
                .id(UUID.randomUUID())
                .name("Mì")
                .quantity(3)
                .price(money("-5000"))
                .restaurantId(UUID.randomUUID())
                .build();

        Product positivePrice = Product.builder()
                .id(UUID.randomUUID())
                .name("Mì")
                .quantity(3)
                .price(money("20000"))
                .restaurantId(UUID.randomUUID())
                .build();

        assertFalse(nullPrice.isPriceValid());
        assertFalse(zeroPrice.isPriceValid());
        assertFalse(negativePrice.isPriceValid());
        assertTrue(positivePrice.isPriceValid());
    }
}

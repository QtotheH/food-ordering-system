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
    @DisplayName("isNameValid: product name rỗng")
    void isNameValid_caseFalse() {
        Product emptyName = Product.builder()
                .id(UUID.randomUUID())
                .name("   ") // Blank
                .quantity(5)
                .price(money("20000"))
                .restaurantId(UUID.randomUUID())
                .build();

        assertFalse(emptyName.isNameValid());
    }

    @Test
    @DisplayName("isNameValid: product name rỗng")
    void isNameValid_caseTrue() {
        Product validName = Product.builder()
                .id(UUID.randomUUID())
                .name("Phở bò")
                .quantity(5)
                .price(money("20000"))
                .restaurantId(UUID.randomUUID())
                .build();

        assertTrue(validName.isNameValid());
    }

    // ======================= isQuantityValid() ======================

    @Test
    @DisplayName("isQuantityValid: Quantity hợp lệ")
    void isQuantityValid_caseTrue() {

        Product positive = Product.builder()
                .id(UUID.randomUUID())
                .name("Gỏi")
                .quantity(3)
                .price(money("10000"))
                .restaurantId(UUID.randomUUID())
                .build();

        assertTrue(positive.isQuantityValid());
    }
    @Test
    @DisplayName("isQuantityValid: quantity < 0")
    void isQuantityValid_casesQuantityLessThanZero() {

        Product negative = Product.builder()
                .id(UUID.randomUUID())
                .name("Gỏi")
                .quantity(-3)
                .price(money("10000"))
                .restaurantId(UUID.randomUUID())
                .build();

        assertFalse(negative.isQuantityValid());
    }
    @Test
    @DisplayName("isQuantityValid: quantity = 0")
    void isQuantityValid_casesQuantityEqualToZero() {
        Product zero = Product.builder()
                .id(UUID.randomUUID())
                .name("Gỏi cuốn")
                .quantity(0)
                .price(money("10000"))
                .restaurantId(UUID.randomUUID())
                .build();

        assertFalse(zero.isQuantityValid());
    }

    // ======================= isPriceValid() =========================

    @Test
    @DisplayName("isPriceValid: Price hợp lệ")
    void isPriceValid_casesTrue() {

        Product positivePrice = Product.builder()
                .id(UUID.randomUUID())
                .name("Mì")
                .quantity(3)
                .price(money("20000"))
                .restaurantId(UUID.randomUUID())
                .build();

        assertTrue(positivePrice.isPriceValid());
    }

    @Test
    @DisplayName("isPriceValid: nullPrice")
    void isPriceValid_casesnullPrice() {
        Product nullPrice = Product.builder()
                .id(UUID.randomUUID())
                .name("Mì")
                .quantity(3)
                .price(null)
                .restaurantId(UUID.randomUUID())
                .build();


        assertFalse(nullPrice.isPriceValid());
    }

    @Test
    @DisplayName("isPriceValid: zeroPrice")
    void isPriceValid_caseszeroPrice() {

        Product zeroPrice = Product.builder()
                .id(UUID.randomUUID())
                .name("Mì")
                .quantity(3)
                .price(money("0"))
                .restaurantId(UUID.randomUUID())
                .build();

        assertFalse(zeroPrice.isPriceValid());
    }

    @Test
    @DisplayName("isPriceValid: negativePrice")
    void isPriceValid_casesnegativePrice() {

        Product negativePrice = Product.builder()
                .id(UUID.randomUUID())
                .name("Mì")
                .quantity(3)
                .price(money("-5000"))
                .restaurantId(UUID.randomUUID())
                .build();

        assertFalse(negativePrice.isPriceValid());
    }}

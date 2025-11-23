package com.food.ordering.system.restaurant.service.domain.entity;

import com.food.ordering.system.restaurant.service.domain.exception.RestaurantDomainException;
import com.food.ordering.system.restaurant.service.domain.exception.RestaurantNotFoundException;
import com.food.ordering.system.valueobject.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EntityRestaurantTest")
class RestaurantTest {

    // helper method
    private Product createValidProduct(String name, int quantity, BigDecimal price) {
        return Product.builder()
                .id(UUID.randomUUID())
                .name(name)
                .quantity(quantity)
                .price(new Money(price))
                .build();
    }

    // ============================================================
    // =============== initializeAndValidateProduct() ==============
    // ============================================================

    @Test
    @DisplayName("Thành công: initialize + validate tất cả product hợp lệ")
    void initializeAndValidateProduct_success() {
        Product p1 = createValidProduct("Cơm tấm", 10, new BigDecimal("20000"));
        Product p2 = createValidProduct("Hủ tiếu", 5, new BigDecimal("30000"));

        Restaurant restaurant = Restaurant.builder()
                .name("AHihi Restaurant")
                .products(new ArrayList<>(List.of(p1, p2)))
                .build();

        assertDoesNotThrow(() ->
                restaurant.initializeAndValidateProduct(restaurant.getProducts()));
    }

    @Test
    @DisplayName("Lỗi: tên product rỗng → Name must not be empty")
    void initializeAndValidateProduct_invalidName() {
        Product p = createValidProduct("", 10, new BigDecimal("20000"));

        Restaurant restaurant = Restaurant.builder()
                .name("A")
                .products(List.of(p))
                .build();

        RestaurantDomainException ex = assertThrows(RestaurantDomainException.class,
                () -> restaurant.initializeAndValidateProduct(restaurant.getProducts()));

        assertEquals("Name must not be empty", ex.getMessage());
    }

    @Test
    @DisplayName("Lỗi: quantity <= 0 → Quantity must be greater than 0")
    void initializeAndValidateProduct_invalidQuantity() {
        Product p = createValidProduct("Phở bò", 0, new BigDecimal("20000"));

        Restaurant restaurant = Restaurant.builder()
                .name("A")
                .products(List.of(p))
                .build();

        RestaurantDomainException ex = assertThrows(RestaurantDomainException.class,
                () -> restaurant.initializeAndValidateProduct(restaurant.getProducts()));

        assertEquals("Quantity must be greater than 0", ex.getMessage());
    }

    @Test
    @DisplayName("Lỗi: price <= 0 → Product price must be greater than 0")
    void initializeAndValidateProduct_invalidPrice() {
        Product p = createValidProduct("Bún bò", 5, BigDecimal.ZERO);

        Restaurant restaurant = Restaurant.builder()
                .name("A")
                .products(List.of(p))
                .build();

        RestaurantDomainException ex = assertThrows(RestaurantDomainException.class,
                () -> restaurant.initializeAndValidateProduct(restaurant.getProducts()));

        assertEquals("Product price must be greater than 0", ex.getMessage());
    }

    // ============================================================
    // ===================== updateMenuItem() ======================
    // ============================================================

    @Test
    @DisplayName("Thành công: update thành công product trong menu")
    void updateMenuItem_success() {
        Product original = createValidProduct("Cơm gà", 5, new BigDecimal("20000"));

        Restaurant restaurant = Restaurant.builder()
                .name("A")
                .products(List.of(original))
                .build();

        // Product mới để update
        Product updated = Product.builder()
                .id(original.getId())
                .name("Cơm gà xối mỡ")
                .quantity(8)
                .price(new Money(new BigDecimal("25000")))
                .build();

        assertDoesNotThrow(() ->
                restaurant.updateMenuItem(updated));

        assertEquals("Cơm gà xối mỡ", original.getName());
        assertEquals(8, original.getQuantity());
        assertEquals(new BigDecimal("25000"), original.getPrice().getAmount());
    }

    @Test
    @DisplayName("Lỗi: không tìm thấy product id → RestaurantNotFoundException")
    void updateMenuItem_notFound() {
        Product p1 = createValidProduct("Bún cá", 10, new BigDecimal("20000"));

        Restaurant restaurant = Restaurant.builder()
                .name("A")
                .products(List.of(p1))
                .build();

        Product wrong = createValidProduct("Gỏi cuốn", 5, new BigDecimal("15000"));

        RestaurantNotFoundException ex = assertThrows(RestaurantNotFoundException.class,
                () -> restaurant.updateMenuItem(wrong));

        assertTrue(ex.getMessage().contains("Cannot find product with id"));
    }

    @Test
    @DisplayName("Lỗi: update product nhưng dữ liệu mới sai → RestaurantDomainException")
    void updateMenuItem_invalidUpdate() {
        Product original = createValidProduct("Mì quảng", 3, new BigDecimal("25000"));

        Restaurant restaurant = Restaurant.builder()
                .name("A")
                .products(List.of(original))
                .build();

        Product invalidUpdate = Product.builder()
                .id(original.getId())
                .name("")              // ❌ Tên rỗng
                .quantity(3)
                .price(new Money(new BigDecimal("25000")))
                .build();

        RestaurantDomainException ex = assertThrows(RestaurantDomainException.class,
                () -> restaurant.updateMenuItem(invalidUpdate));

        assertEquals("Name must not be empty", ex.getMessage());
    }
}


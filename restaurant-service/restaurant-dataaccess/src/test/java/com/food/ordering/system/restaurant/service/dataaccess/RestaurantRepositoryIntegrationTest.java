package com.food.ordering.system.restaurant.service.dataaccess;

import com.food.ordering.system.restaurant.service.dataaccess.entity.ProductEntity;
import com.food.ordering.system.restaurant.service.dataaccess.entity.RestaurantEntity;
import com.food.ordering.system.restaurant.service.dataaccess.repository.RestaurantJpaRepository;
import com.food.ordering.system.valueobject.OrderApprovalStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
// Chỉ định package quét để tránh lỗi "No beans found"
@EnableJpaRepositories(basePackageClasses = RestaurantJpaRepository.class)
@EntityScan(
        basePackageClasses = {
                RestaurantEntity.class,
                ProductEntity.class,
                OrderApprovalStatus.class
        }
)
public class RestaurantRepositoryIntegrationTest {
    @org.springframework.boot.autoconfigure.SpringBootApplication
    static class TestConfiguration {
    }

    @Container
    static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:15-alpine")
            .withInitScript("init-schema.sql");

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgresContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgresContainer::getUsername);
        registry.add("spring.datasource.password", postgresContainer::getPassword);
    }

    @Autowired
    private RestaurantJpaRepository restaurantJpaRepository;

    @BeforeEach
    void cleanUp() {
        restaurantJpaRepository.deleteAll();
    }

    @Test
    void shouldSaveAndRetrieveRestaurantWithProducts() {
        // --- Arrange ---
        UUID restaurantId = UUID.randomUUID();

        // Tạo Restaurant
        RestaurantEntity restaurant = RestaurantEntity.builder()
                .id(restaurantId)
                .name("Tasty Restaurant")
                .products(new ArrayList<>()) // Init list rỗng để tránh NullPointer
                .build();

        // Tạo Products
        ProductEntity product1 = ProductEntity.builder()
                .id(UUID.randomUUID())
                .name("Pizza")
                .price(new BigDecimal("12.50"))
                .quantity(100)
                .restaurant(restaurant)
                .build();

        ProductEntity product2 = ProductEntity.builder()
                .id(UUID.randomUUID())
                .name("Coke")
                .price(new BigDecimal("2.00"))
                .quantity(50)
                .restaurant(restaurant)
                .build();

        // Thêm Products vào Restaurant (OneToMany)
        restaurant.getProducts().add(product1);
        restaurant.getProducts().add(product2);

        // --- Act ---
        restaurantJpaRepository.saveAndFlush(restaurant);

        // --- Assert ---
        Optional<RestaurantEntity> foundRestaurantOpt = restaurantJpaRepository.findById(restaurantId);

        assertThat(foundRestaurantOpt).isPresent();
        RestaurantEntity foundRestaurant = foundRestaurantOpt.get();

        assertThat(foundRestaurant.getId()).isEqualTo(restaurantId);
        assertThat(foundRestaurant.getName()).isEqualTo("Tasty Restaurant");

        // Kiểm tra danh sách sản phẩm được load lên
        assertThat(foundRestaurant.getProducts()).hasSize(2);
        assertThat(foundRestaurant.getProducts())
                .extracting(ProductEntity::getName)
                .containsExactlyInAnyOrder("Pizza", "Coke");
    }

    @Test
    void shouldUpdateRestaurantInformationSuccessfully() {
        // --- Arrange ---
        UUID restaurantId = UUID.randomUUID();
        RestaurantEntity restaurant = RestaurantEntity.builder()
                .id(restaurantId)
                .name("Old Name Restaurant")
                .products(new ArrayList<>())
                .build();
        restaurantJpaRepository.saveAndFlush(restaurant);

        // --- Act ---
        // Tìm lại
        RestaurantEntity foundRestaurant = restaurantJpaRepository.findById(restaurantId).get();
        // Cập nhật
        foundRestaurant.setName("New Name Restaurant");
        // Lưu (Hibernate sẽ tự detect dirty checking và update)
        restaurantJpaRepository.saveAndFlush(foundRestaurant);

        // --- Assert ---
        RestaurantEntity updatedRestaurant = restaurantJpaRepository.findById(restaurantId).get();
        assertThat(updatedRestaurant.getName()).isEqualTo("New Name Restaurant");
    }

    @Test
    void shouldUpdateProductDetailsInsideRestaurantSuccessfully() {
        // --- Arrange ---
        UUID restaurantId = UUID.randomUUID();
        RestaurantEntity restaurant = RestaurantEntity.builder()
                .id(restaurantId)
                .name("Pizza Hut")
                .products(new ArrayList<>())
                .build();

        ProductEntity product = ProductEntity.builder()
                .id(UUID.randomUUID())
                .name("Old Pizza")
                .price(new BigDecimal("10.00"))
                .quantity(5)
                .restaurant(restaurant)
                .build();

        restaurant.getProducts().add(product);
        restaurantJpaRepository.saveAndFlush(restaurant);

        // --- Act ---
        RestaurantEntity fetchedRestaurant = restaurantJpaRepository.findById(restaurantId).get();
        ProductEntity productToUpdate = fetchedRestaurant.getProducts().get(0);

        // Cập nhật giá và tên
        productToUpdate.setName("Premium Pizza");
        productToUpdate.setPrice(new BigDecimal("20.00"));

        restaurantJpaRepository.saveAndFlush(fetchedRestaurant);

        // --- Assert ---
        RestaurantEntity finalRestaurant = restaurantJpaRepository.findById(restaurantId).get();
        ProductEntity updatedProduct = finalRestaurant.getProducts().get(0);

        assertThat(updatedProduct.getName()).isEqualTo("Premium Pizza");
        assertThat(updatedProduct.getPrice()).isEqualByComparingTo(new BigDecimal("20.00"));
    }

    @Test
    void shouldAddNewProductToRestaurantSuccessfully() {
        // --- Arrange ---
        UUID restaurantId = UUID.randomUUID();
        RestaurantEntity restaurant = RestaurantEntity.builder()
                .id(restaurantId)
                .name("KFC")
                .products(new ArrayList<>()) // List rỗng ban đầu
                .build();
        restaurantJpaRepository.saveAndFlush(restaurant);

        // --- Act ---
        RestaurantEntity fetchedRestaurant = restaurantJpaRepository.findById(restaurantId).get();

        ProductEntity newProduct = ProductEntity.builder()
                .id(UUID.randomUUID())
                .name("Fried Chicken")
                .price(new BigDecimal("5.00"))
                .quantity(50)
                .restaurant(fetchedRestaurant)
                .build();

        fetchedRestaurant.getProducts().add(newProduct);
        restaurantJpaRepository.saveAndFlush(fetchedRestaurant);

        // --- Assert ---
        RestaurantEntity finalRestaurant = restaurantJpaRepository.findById(restaurantId).get();

        assertThat(finalRestaurant.getProducts()).hasSize(1);
        assertThat(finalRestaurant.getProducts().get(0).getName()).isEqualTo("Fried Chicken");
    }

    @Test
    void shouldDeleteProduct_WhenRemovedFromList() {
        // --- Arrange ---
        // Tạo sẵn data: 1 nhà hàng có 2 món
        UUID restaurantId = UUID.randomUUID();
        RestaurantEntity restaurant = RestaurantEntity.builder()
                .id(restaurantId)
                .name("Burger King")
                .products(new ArrayList<>())
                .build();

        ProductEntity p1 = ProductEntity.builder().id(UUID.randomUUID()).name("Burger").price(BigDecimal.TEN).quantity(10).restaurant(restaurant).build();
        ProductEntity p2 = ProductEntity.builder().id(UUID.randomUUID()).name("Fries").price(BigDecimal.ONE).quantity(20).restaurant(restaurant).build();

        restaurant.getProducts().addAll(List.of(p1, p2));
        restaurantJpaRepository.saveAndFlush(restaurant);

        // --- Act ---
        // Load lại từ DB
        RestaurantEntity loadedRestaurant = restaurantJpaRepository.findById(restaurantId).get();

        // Xóa món "Fries" khỏi danh sách
        loadedRestaurant.getProducts().removeIf(p -> p.getName().equals("Fries"));

        // Lưu lại
        restaurantJpaRepository.saveAndFlush(loadedRestaurant);

        // --- Assert ---
        // Load lại lần nữa để kiểm tra DB
        RestaurantEntity finalRestaurant = restaurantJpaRepository.findById(restaurantId).get();

        assertThat(finalRestaurant.getProducts()).hasSize(1);
        assertThat(finalRestaurant.getProducts().get(0).getName()).isEqualTo("Burger");

        // (Optional) Có thể inject ProductRepository để kiểm tra xem Fries còn trong bảng product không
        // assertThat(productRepository.findById(p2.getId())).isEmpty();
    }

    @Test
    void shouldReturnEmpty_WhenRestaurantNotFound() {
        Optional<RestaurantEntity> res = restaurantJpaRepository.findById(UUID.randomUUID());
        assertThat(res).isEmpty();
    }
}
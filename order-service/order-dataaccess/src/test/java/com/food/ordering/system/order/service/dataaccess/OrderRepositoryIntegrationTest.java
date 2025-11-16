package com.food.ordering.system.order.service.dataaccess;

import com.food.ordering.system.order.service.dataaccess.entity.OrderAddressEntity;
import com.food.ordering.system.order.service.dataaccess.entity.OrderEntity;
import com.food.ordering.system.order.service.dataaccess.repository.OrderJpaRepository;
import com.food.ordering.system.valueobject.OrderStatus;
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
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

// Chỉ cho Spring biết nơi quét Repository
@EnableJpaRepositories(basePackageClasses = OrderJpaRepository.class)
// Chỉ cho Spring biết nơi quét Entity
@EntityScan(basePackages = {
        "com.food.ordering.system.order.service.dataaccess.entity", // Package chứa OrderEntity
        "com.food.ordering.system.valueobject" // Package chứa OrderStatus (@Embeddable)
})
// Báo cho JUnit 5 biết là chúng ta dùng Testcontainers
@Testcontainers
// Đây là một "Slice Test", chỉ nạp các Bean liên quan đến JPA
@DataJpaTest
// Ngăn Spring Boot thay thế DataSource của ta bằng H2 (in-memory)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class OrderRepositoryIntegrationTest {
    /*
     * Đây là "cấu hình giả" để Spring biết đây là một ứng dụng Spring Boot hợp lệ.
     * Nó đóng vai trò thay thế cho file "...Application.java" bị thiếu trong module này.
     */
    @org.springframework.boot.autoconfigure.SpringBootApplication
    static class TestConfiguration {
    }
    // Khai báo Container sẽ chạy.
    // Dùng "postgres:15-alpine" cho nhẹ. 'static' để container này dùng chung cho mọi test.
    // Nếu có warning thì kệ nó nha, tại vì đã có @TestContainer và @Container quản lý vòng đời của postgresContainer r
    @Container
    static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:15-alpine")
            .withInitScript("init-schema.sql");
    // Cập nhật "động" cấu hình Spring
    // Sau khi container khởi động, ta lấy JDBC URL, username, password của nó
    // và "báo" cho Spring biết để Spring kết nối vào.
    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgresContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgresContainer::getUsername);
        registry.add("spring.datasource.password", postgresContainer::getPassword);
    }

    // Tiêm (Inject) Repository cần test.
    // Spring sẽ tự tạo Bean này vì có @DataJpaTest
    @Autowired
    private OrderJpaRepository orderJpaRepository;

    @BeforeEach
    void cleanup() {
        // Xóa hết data trước mỗi lần test
        orderJpaRepository.deleteAll();
    }

    @Test
    void shouldSaveAndRetrieveOrder() {
        // Arrange
        UUID orderId = UUID.randomUUID();
        OrderEntity newOrder = OrderEntity.builder()
                .id(orderId)
                .restaurantId(UUID.randomUUID())
                .customerId(UUID.randomUUID())
                .trackingId(UUID.randomUUID())
                .price(new BigDecimal("199.99"))
                .orderStatus(OrderStatus.PENDING)
                .createdAt(ZonedDateTime.now())
                .build();

        OrderAddressEntity address = OrderAddressEntity.builder()
                // không cần .id() ở đây.
                // @MapsId sẽ tự động lấy ID từ trường 'order' bên dưới.
                .street("123 Test Street")
                .postalCode("10000")
                .city("Test City")
                .order(newOrder)                  // <-- Gán đối tượng 'cha'
                .build();

        newOrder.setAddress(address);

        // Act
        // Lưu và flush để đảm bảo data được đẩy xuống DB ngay lập tức
        orderJpaRepository.saveAndFlush(newOrder);

        // Assert
        Optional<OrderEntity> foundOrderOpt = orderJpaRepository.findById(orderId);

        assertThat(foundOrderOpt).isPresent();
        OrderEntity foundOrder = foundOrderOpt.get();

        assertThat(foundOrder.getId()).isEqualTo(orderId);
        assertThat(foundOrder.getOrderStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(foundOrder.getPrice()).isEqualByComparingTo(new BigDecimal("199.99"));
    }

    @Test
    void shouldFindOrderByTrackingId() {
        // Arrange
        UUID trackingId = UUID.randomUUID();
        OrderEntity newOrder = OrderEntity.builder()
                .id(UUID.randomUUID())
                .restaurantId(UUID.randomUUID())
                .customerId(UUID.randomUUID())
                .trackingId(trackingId)
                .price(new BigDecimal("50.00"))
                .orderStatus(OrderStatus.PAID)
                .createdAt(ZonedDateTime.now())
                .build();

        OrderAddressEntity address = OrderAddressEntity.builder()
                // KHÔNG cần .id() ở đây.
                // @MapsId sẽ tự động lấy ID từ trường 'order' bên dưới.
                .street("123 Test Street")         // Phải cung cấp giá trị
                .postalCode("10000")              // Phải cung cấp giá trị
                .city("Test City")                // Phải cung cấp giá trị
                .order(newOrder)                  // <-- Gán đối tượng 'cha'
                .build();

        newOrder.setAddress(address);
        orderJpaRepository.save(newOrder);

        // Act
        Optional<OrderEntity> foundOrderOpt = orderJpaRepository.findByTrackingId(trackingId);

        // Assert
        assertThat(foundOrderOpt).isPresent();
        assertThat(foundOrderOpt.get().getTrackingId()).isEqualTo(trackingId);
    }
}
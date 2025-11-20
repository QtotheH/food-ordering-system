package com.food.ordering.system.order.service.dataaccess;

import com.food.ordering.system.order.service.dataaccess.entity.OrderAddressEntity;
import com.food.ordering.system.order.service.dataaccess.entity.OrderEntity;
import com.food.ordering.system.order.service.dataaccess.entity.OrderRatingEntity;
import com.food.ordering.system.order.service.dataaccess.repository.OrderJpaRepository;
import com.food.ordering.system.valueobject.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
     // Đây là "cấu hình giả" để Spring biết đây là một ứng dụng Spring Boot hợp lệ.
     // Nó đóng vai trò thay thế cho file "...Application.java" bị thiếu trong module này.
    @org.springframework.boot.autoconfigure.SpringBootApplication
    static class TestConfiguration {
    }

    // Khai báo Container sẽ chạy.
    // Dùng "postgres:15-alpine" cho nhẹ. static để container này dùng chung cho mọi test.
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

    // Tiêm (Inject) Repository cần test, ở đây là OrderJpaRepository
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
        OrderEntity newOrder = createOrder(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("199.99"),
                OrderStatus.PENDING
        );

        // Act
        orderJpaRepository.save(newOrder);
        UUID orderId = newOrder.getId();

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
        UUID trackingId = UUID.randomUUID();
        // Arrange
        OrderEntity newOrder = createOrder(
                UUID.randomUUID(),
                trackingId,
                new BigDecimal("50.00"),
                OrderStatus.PAID
        );
        orderJpaRepository.save(newOrder);

        // Act
        Optional<OrderEntity> foundOrderOpt = orderJpaRepository.findByTrackingId(trackingId);

        // Assert
        assertThat(foundOrderOpt).isPresent();
        assertThat(foundOrderOpt.get().getTrackingId()).isEqualTo(trackingId);
    }

    @Test
    void shouldFindOrdersByCustomerId() {
        // Arrange
        UUID customer1 = UUID.randomUUID();
        UUID customer2 = UUID.randomUUID();

        // Tạo 2 đơn cho customer 1
        orderJpaRepository.save(createOrder(customer1, UUID.randomUUID(), new BigDecimal("100.00"), OrderStatus.PAID));
        orderJpaRepository.save(createOrder(customer1, UUID.randomUUID(), new BigDecimal("200.00"), OrderStatus.PAID));

        // Tạo 1 đơn cho customer 2 (để làm nhiễu)
        orderJpaRepository.save(createOrder(customer2, UUID.randomUUID(), new BigDecimal("300.00"), OrderStatus.PAID));

        // Act
        List<OrderEntity> orders = orderJpaRepository.findByCustomerId(customer1);

        // Assert
        assertThat(orders).hasSize(2);
        assertThat(orders.get(0).getCustomerId()).isEqualTo(customer1);
        assertThat(orders.get(1).getCustomerId()).isEqualTo(customer1);
    }

    @Test
    void shouldThrowException_WhenSavingDuplicateTrackingId() {
        // Arrange
        UUID trackingId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        // Lưu đơn hàng đầu tiên thành công
        // Ở đây phải dùng saveAndFlush để ép DB phải lưu ngay entity xuống DB
        orderJpaRepository.saveAndFlush(createOrder(customerId, trackingId, new BigDecimal("100.00"), OrderStatus.PAID));

        // Tạo đơn hàng thứ hai có CÙNG trackingId
        OrderEntity duplicateOrder = createOrder(customerId, trackingId, new BigDecimal("200.00"), OrderStatus.PENDING);

        // Act & Assert
        // Mong đợi ném ra lỗi DataIntegrityViolationException (Lỗi vi phạm ràng buộc DB)
        assertThrows(
                DataIntegrityViolationException.class,
                () -> {
                    orderJpaRepository.saveAndFlush(duplicateOrder);
                }
        );
    }

    @Test
    void shouldCalculateOrderStatistics() {
        // Arrange
        UUID customerId = UUID.randomUUID();

        // Đơn 1: APPROVED - 100$
        orderJpaRepository.save(createOrder(customerId, UUID.randomUUID(), new BigDecimal("100.00"), OrderStatus.APPROVED));

        // Đơn 2: APPROVED - 200$
        orderJpaRepository.save(createOrder(customerId, UUID.randomUUID(), new BigDecimal("200.00"), OrderStatus.APPROVED));

        // Đơn 3: CANCELLED - 500$ (Không nên được tính vào doanh thu)
        orderJpaRepository.save(createOrder(customerId, UUID.randomUUID(), new BigDecimal("500.00"), OrderStatus.CANCELLED));

        // Act & Assert

        // 1. Test getTotalOrders (Đếm tổng)
        long totalOrders = orderJpaRepository.getTotalOrders();
        assertThat(totalOrders).isEqualTo(3); // Tổng cộng 3 đơn trong DB

        // 2. Test calculateTotalRevenue (Chỉ tính APPROVED: 100 + 200 = 300)
        BigDecimal totalRevenue = orderJpaRepository.calculateTotalRevenue();
        assertThat(totalRevenue).isEqualByComparingTo(new BigDecimal("300.00"));

        // 3. Test calculateAvgOrderValue (Trung bình APPROVED: (100 + 200) / 2 = 150)
        BigDecimal avgRevenue = orderJpaRepository.calculateAvgOrderValue();
        assertThat(avgRevenue).isEqualByComparingTo(new BigDecimal("150.00"));
    }
    @Test
    void shouldUpdateRatingByTrackingId() {
        // Arrange: Tạo và lưu một đơn hàng (chưa có Rating)
        UUID trackingId = UUID.randomUUID();
        OrderEntity order = createOrder(UUID.randomUUID(), trackingId, new BigDecimal("100.00"), OrderStatus.PAID);
        orderJpaRepository.save(order);

        // Act: Tìm đơn hàng và thêm Rating
        // 1. Tìm đơn hàng bằng Tracking ID
        Optional<OrderEntity> foundOrderOpt = orderJpaRepository.findByTrackingId(trackingId);
        assertThat(foundOrderOpt).isPresent();
        OrderEntity foundOrder = foundOrderOpt.get();

        // 2. Tạo đối tượng Rating
        OrderRatingEntity newRating = OrderRatingEntity.builder()
                .star(5)
                .comment("Excellent service! Food was hot.")
                .build();

        // 3. Gán Rating vào Order (dùng helper method setRating hoặc gán thủ công)
        newRating.setOrder(foundOrder);
        newRating.setId(foundOrder.getId()); // Quan trọng vì @MapsId
        foundOrder.setRating(newRating);

        // 4. Lưu lại Order (Cascade sẽ tự động lưu Rating)
        orderJpaRepository.saveAndFlush(foundOrder);

        // Assert: Kiểm tra xem Rating đã được lưu chưa
        Optional<OrderEntity> updatedOrderOpt = orderJpaRepository.findByTrackingId(trackingId);

        assertThat(updatedOrderOpt).isPresent();
        OrderEntity updatedOrder = updatedOrderOpt.get();

        assertThat(updatedOrder.getRating()).isNotNull();
        assertThat(updatedOrder.getRating().getStar()).isEqualTo(5);
        assertThat(updatedOrder.getRating().getComment()).isEqualTo("Excellent service! Food was hot.");
        // Kiểm tra ID của rating phải trùng ID của Order
        assertThat(updatedOrder.getRating().getId()).isEqualTo(updatedOrder.getId());
    }


    // Hàm helper để tạo nhanh một Order Entity
    private OrderEntity createOrder(UUID customerId, UUID trackingId, BigDecimal price, OrderStatus status) {
        OrderEntity order = OrderEntity.builder()
                .id(UUID.randomUUID())
                .customerId(customerId)
                .restaurantId(UUID.randomUUID())
                .trackingId(trackingId)
                .price(price)
                .orderStatus(status)
                .failureMessages("None")
                .createdAt(ZonedDateTime.now())
                .build();

        OrderAddressEntity address = OrderAddressEntity.builder()
                .street("Street " + UUID.randomUUID().toString().substring(0, 5))
                .postalCode("10000")
                .city("City")
                .order(order)
                .build();

        order.setAddress(address);

        return order;
    }
}
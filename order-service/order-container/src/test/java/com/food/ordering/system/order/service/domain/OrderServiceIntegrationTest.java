package com.food.ordering.system.order.service.domain;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.ordering.system.order.service.dataaccess.entity.OrderEntity;
import com.food.ordering.system.order.service.dataaccess.repository.OrderJpaRepository;
import com.food.ordering.system.order.service.domain.dto.Address;
import com.food.ordering.system.order.service.domain.dto.Item;
import com.food.ordering.system.order.service.domain.dto.create.CreateOrderCommand;
import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc // Tự động cấu hình MockMvc để gọi API
@Testcontainers
public class OrderServiceIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Container
    static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:15-alpine")
            .withInitScript("init-schema.sql"); // Tái sử dụng file script tạo schema và ENUM

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgresContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgresContainer::getUsername);
        registry.add("spring.datasource.password", postgresContainer::getPassword);
    }

    @Autowired
    private ObjectMapper objectMapper; // Chuyển Object -> JSON

    @Autowired
    private OrderJpaRepository orderJpaRepository; // Để verify dữ liệu trong DB

    @Test
    void shouldCreateOrderSuccessfully() throws Exception {
        // --- ARRANGE (Chuẩn bị dữ liệu) ---
        UUID customerId = UUID.randomUUID();
        UUID restaurantId = UUID.randomUUID();
        BigDecimal price = new BigDecimal("200.00");

        // 1. Tạo DTO Input (Giả sử cấu trúc DTO của bạn như này)
        CreateOrderCommand createOrderCommand = CreateOrderCommand.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .price(price)
                .address(Address.builder()
                        .street("Nguyen Hue")
                        .postalCode("70000")
                        .city("Ho Chi Minh")
                        .build())
                .items(java.util.List.of(
                        Item.builder()
                                .productId(UUID.randomUUID())
                                .quantity(1)
                                .price(new BigDecimal("100.00"))
                                .subTotal(new BigDecimal("100.00"))
                                .build(),
                        Item.builder()
                                .productId(UUID.randomUUID())
                                .quantity(2)
                                .price(new BigDecimal("50.00"))
                                .subTotal(new BigDecimal("100.00"))
                                .build()
                ))
                .build();

        // Lưu ý: Nếu logic Domain của bạn có kiểm tra Customer/Restaurant tồn tại trong DB
        // Bạn PHẢI insert Customer và Restaurant giả vào DB ở đây trước
        // customerRepository.save(new CustomerEntity(customerId, ...));
        // restaurantRepository.save(new RestaurantEntity(restaurantId, ...));

        // --- ACT (Thực thi gọi API) ---
        String jsonRequest = objectMapper.writeValueAsString(createOrderCommand);

        MvcResult result = mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated()) // Mong đợi HTTP 201 Created
                .andReturn();

        // --- ASSERT (Kiểm tra kết quả) ---

        // 1. Lấy Tracking ID từ response (Giả sử API trả về class CreateOrderResponse có field trackingId)
        String responseBody = result.getResponse().getContentAsString();
        // Ví dụ parse response để lấy trackingId (tùy thuộc vào DTO response của bạn)
        // CreateOrderResponse response = objectMapper.readValue(responseBody, CreateOrderResponse.class);
        // UUID trackingId = response.getTrackingId();

        // 2. QUAN TRỌNG NHẤT: Kiểm tra Database xem Order đã được lưu chưa
        List<OrderEntity> orders = orderJpaRepository.findByCustomerId(customerId);

        assertThat(orders).isNotEmpty();
        OrderEntity savedOrder = orders.get(0);

        assertThat(savedOrder.getCustomerId()).isEqualTo(customerId);
        assertThat(savedOrder.getRestaurantId()).isEqualTo(restaurantId);
        assertThat(savedOrder.getPrice()).isEqualByComparingTo(price);
        assertThat(savedOrder.getOrderStatus()).isEqualTo(OrderStatus.PENDING); // Trạng thái ban đầu phải là PENDING

        // Kiểm tra Address được lưu đúng
        assertThat(savedOrder.getAddress()).isNotNull();
        assertThat(savedOrder.getAddress().getCity()).isEqualTo("Ho Chi Minh");
    }
}

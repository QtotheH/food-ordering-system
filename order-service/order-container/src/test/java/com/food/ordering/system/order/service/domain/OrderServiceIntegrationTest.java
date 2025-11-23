package com.food.ordering.system.order.service.domain;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.ordering.system.order.service.container.OrderServiceApplication;
import com.food.ordering.system.order.service.dataaccess.entity.OrderAddressEntity;
import com.food.ordering.system.order.service.dataaccess.entity.OrderEntity;
import com.food.ordering.system.order.service.dataaccess.repository.OrderJpaRepository;
import com.food.ordering.system.order.service.domain.dto.Address;
import com.food.ordering.system.order.service.domain.dto.Item;
import com.food.ordering.system.order.service.domain.dto.create.CreateOrderCommand;
import com.food.ordering.system.order.service.domain.dto.create.CreateOrderResponse;
import com.food.ordering.system.order.service.domain.dto.rating.RateOrderCommand;
import com.food.ordering.system.order.service.domain.dto.rating.Rating;
import com.food.ordering.system.valueobject.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        classes = OrderServiceApplication.class
)
@AutoConfigureMockMvc // Tự động cấu hình MockMvc để gọi API
@Testcontainers
public class OrderServiceIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Container
    static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:15-alpine")
            .withInitScript("init-schema.sql");

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgresContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgresContainer::getUsername);
        registry.add("spring.datasource.password", postgresContainer::getPassword);
    }

    @Container
    static KafkaContainer kafkaContainer = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.4.0"));

    @Autowired
    private ObjectMapper objectMapper; // Chuyển Object -> JSON

    @Autowired
    private OrderJpaRepository orderJpaRepository;

    @BeforeEach
    void cleanUp() {
        // Xóa sạch dữ liệu bảng Orders
        // Để đảm bảo mỗi bài test chạy trên một DB trống
        orderJpaRepository.deleteAll();
    }
    @Test
    void shouldCreateOrderSuccessfully() throws Exception {
        //---Arrange---
        UUID customerId = UUID.randomUUID();
        UUID restaurantId = UUID.randomUUID();
        BigDecimal price = new BigDecimal("200.00");

        //Tạo DTO Input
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

        //---Act---
        String jsonRequest = objectMapper.writeValueAsString(createOrderCommand);

        MvcResult result = mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated()) // Mong đợi HTTP 201 Created
                .andReturn();

        //---Assert---

        // Lấy tracking ID từ response
        String responseBody = result.getResponse().getContentAsString();
        CreateOrderResponse response = objectMapper.readValue(responseBody, CreateOrderResponse.class);
        UUID trackingId = response.getOrderTrackingId();
        assertThat(trackingId).isNotNull();

        // Kiểm tra Database xem Order đã được lưu chưa
        Optional<OrderEntity> savedOrderOpt = orderJpaRepository.findByTrackingId(trackingId);
        assertThat(savedOrderOpt).isPresent();
        OrderEntity savedOrder = savedOrderOpt.get();

        //Kiểm tra các trường trong Order
        assertThat(savedOrder.getCustomerId()).isEqualTo(customerId);
        assertThat(savedOrder.getRestaurantId()).isEqualTo(restaurantId);
        assertThat(savedOrder.getPrice()).isEqualByComparingTo(price);
        assertThat(savedOrder.getOrderStatus()).isEqualTo(OrderStatus.PENDING); // Trạng thái ban đầu phải là PENDING
        assertThat(savedOrder.getAddress()).isNotNull();
        assertThat(savedOrder.getAddress().getCity()).isEqualTo("Ho Chi Minh");
    }

    @Test
    void shouldReturnBadRequest_WhenCreateOrderWithInvalidPrice() throws Exception {
        //---Arrange ---
        Item item = Item.builder()
                .productId(UUID.randomUUID())
                .quantity(1)
                .price(new BigDecimal("-100.00"))
                .subTotal(new BigDecimal("-100.00"))
                .build();

        CreateOrderCommand invalidCommand = CreateOrderCommand.builder()
                .customerId(UUID.randomUUID())
                .restaurantId(UUID.randomUUID())
                .price(new BigDecimal("-100.00"))
                .address(Address.builder()
                        .street("Street")
                        .postalCode("10000")
                        .city("City")
                        .build())
                .items(List.of(item))
                .build();

        String jsonRequest = objectMapper.writeValueAsString(invalidCommand);

        //---Act---
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                //---Assert---
                .andExpect(status().isBadRequest()) // Mong đợi 400 Bad Request
                // Kiểm tra xem message lỗi có nhắc đến field bị sai không
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldGetOrderHistoryByCustomerIdSuccessfully() throws Exception {
        //---Arrange---
        UUID customerId = UUID.randomUUID();

        // Tạo data của các order
        OrderEntity order1 = createOrderEntity(customerId, new BigDecimal("100.0"), OrderStatus.PAID);
        OrderEntity order2 = createOrderEntity(customerId, new BigDecimal("150.0"), OrderStatus.PAID);

        // Lưu data xuống DB
        orderJpaRepository.saveAllAndFlush(List.of(order1, order2));

        //---Act---
        mockMvc.perform(
                get("/orders?customerId="+customerId)
                .contentType(MediaType.APPLICATION_JSON)
        //---Assert---
                // Đảm bảo status là OK
                )
                .andExpect(status().isOk())
                // Đảm bảo tổng số element trả về là 2
                .andExpect(jsonPath("$", hasSize(2)))
                // Đảm bảo chính xác các thông tin có trong các order
                // Order1
                .andExpect(jsonPath("$[0].price").value(100.0))
                .andExpect(jsonPath("$[0].trackingId").isNotEmpty())
                .andExpect(jsonPath("$[0].orderStatus").value("PAID"))
                // Order2
                .andExpect(jsonPath("$[1].price").value(150.00))
                .andExpect(jsonPath("$[0].trackingId").isNotEmpty())
                .andExpect(jsonPath("$[0].orderStatus").value("PAID"));
    }

    @Test
    void shouldGetStatisticSuccessfully() throws Exception {
        //---Arrange---
        // Tạo data cho các order
        OrderEntity order1 = createOrderEntity(UUID.randomUUID(), new BigDecimal("100.0"), OrderStatus.APPROVED);
        OrderEntity order2 = createOrderEntity(UUID.randomUUID(), new BigDecimal("150.0"), OrderStatus.APPROVED);
        OrderEntity order3 = createOrderEntity(UUID.randomUUID(), new BigDecimal("200.0"), OrderStatus.APPROVED);

        List<OrderEntity> orders = List.of(order1, order2, order3);

        // Lưu xuống Db
        orderJpaRepository.saveAllAndFlush(orders);

        // Lấy ra tổng và trung bình
        BigDecimal total = new BigDecimal("0.00");
        BigDecimal avg;
        for(OrderEntity o: orders) {
            total = total.add(o.getPrice());
        }
        BigDecimal count = BigDecimal.valueOf(orders.size());
        avg = total.divide(count, 2, RoundingMode.HALF_UP);

        //---Act---
        mockMvc.perform(get("/orders/statistics")
                    .contentType(MediaType.APPLICATION_JSON)
                )
        //---Assert---
                // Status phải là OK
                .andExpect(status().isOk())
                // totalOrders phải bằng tổng số element trong list data test
                .andExpect(jsonPath("$.totalOrders").value(orders.size()))
                // tổng doanh thu
                .andExpect(jsonPath("$.totalRevenue").value(total.doubleValue()))
                // trung bình
                .andExpect(jsonPath("$.avgOrderValue").value(avg.doubleValue()));
    }

    @Test
    void shouldRateOrderSuccessfully() throws Exception {
        //---Arrange---
        UUID customerId = UUID.randomUUID();
        UUID trackingId = UUID.randomUUID();

        // Tạo và lưu một đơn hàng (chưa có rating)
        OrderEntity order = createOrderEntity(customerId, new BigDecimal("100.00"), OrderStatus.APPROVED);
        order.setTrackingId(trackingId); // Gán đúng trackingId mình muốn test
        orderJpaRepository.saveAndFlush(order);

        Rating ratingDto = Rating.builder()
                .star(5)
                .comment("Amazing food!")
                .build();

        RateOrderCommand rateOrderCommand = RateOrderCommand.builder()
                .trackingId(trackingId)
                .rating(ratingDto)
                .build();

        //---Act---
        String jsonRequest = objectMapper.writeValueAsString(rateOrderCommand);

        mockMvc.perform(post("/orders/rate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))

                //---Assert---
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.trackingId").value(trackingId.toString()))
                .andExpect(jsonPath("$.rating.star").value(5))
                .andExpect(jsonPath("$.message").value("Rating successfully"));

        // Kiểm tra xem rating đã thực sự được lưu vào DB chưa
        Optional<OrderEntity> orderInDbOpt = orderJpaRepository.findByTrackingId(trackingId);
        assertThat(orderInDbOpt).isPresent();
        OrderEntity orderInDb = orderInDbOpt.get();

        // Kiểm tra Rating Entity
        assertThat(orderInDb.getRating()).isNotNull();
        assertThat(orderInDb.getRating().getStar()).isEqualTo(5);
        assertThat(orderInDb.getRating().getComment()).isEqualTo("Amazing food!");

        // Kiểm tra khóa chính (ID rating phải trùng ID order)
        assertThat(orderInDb.getRating().getId()).isEqualTo(orderInDb.getId());
    }

    @Test
    void shouldReturnNotFound_WhenRateNonExistentOrder() throws Exception {
        //---Arrange---
        UUID nonExistentTrackingId = UUID.randomUUID(); // ID ngẫu nhiên chưa lưu DB

        Rating ratingDto = Rating.builder()
                .star(5)
                .comment("Fake review")
                .build();

        RateOrderCommand command = RateOrderCommand.builder()
                .trackingId(nonExistentTrackingId)
                .rating(ratingDto)
                .build();

        String jsonRequest = objectMapper.writeValueAsString(command);

        //---Act---
        mockMvc.perform(post("/orders/rate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                //---Assert---
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cannot find order with tracking_id" + nonExistentTrackingId));
    }

    // Helper method để tạo Order nhanh
    private OrderEntity createOrderEntity(UUID customerId, BigDecimal price, OrderStatus orderStatus) {
        OrderEntity order = OrderEntity.builder()
                .id(UUID.randomUUID())
                .customerId(customerId)
                .restaurantId(UUID.randomUUID())
                .trackingId(UUID.randomUUID())
                .price(price)
                .orderStatus(orderStatus)
                .failureMessages("None")
                .createdAt(ZonedDateTime.now())
                .build();

        // Tạo Address bắt buộc (vì quan hệ OneToOne không được null)
        OrderAddressEntity address = OrderAddressEntity.builder()
                .street("Test Street")
                .postalCode("10000")
                .city("Test City")
                .order(order)
                .build();
        order.setAddress(address);

        // Tạo Items (nếu cần thiết cho response)

        return order;
    }
}

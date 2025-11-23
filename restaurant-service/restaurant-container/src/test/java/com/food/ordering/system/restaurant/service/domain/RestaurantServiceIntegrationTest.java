package com.food.ordering.system.restaurant.service.domain;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.ordering.system.restaurant.service.container.RestaurantServiceApplication;
import com.food.ordering.system.restaurant.service.dataaccess.entity.ProductEntity;
import com.food.ordering.system.restaurant.service.dataaccess.entity.RestaurantEntity;
import com.food.ordering.system.restaurant.service.dataaccess.repository.RestaurantJpaRepository;
import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.create.MenuItem; // <-- Class tôi đang giả định
import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        classes = RestaurantServiceApplication.class
)
@AutoConfigureMockMvc
@Testcontainers
@Transactional
public class RestaurantServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RestaurantJpaRepository restaurantRepository;

    @Container
    static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:15-alpine")
            .withInitScript("init-schema.sql");

    @Container
    static KafkaContainer kafkaContainer = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.4.0"));

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgresContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgresContainer::getUsername);
        registry.add("spring.datasource.password", postgresContainer::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.kafka.bootstrap-servers", kafkaContainer::getBootstrapServers);
    }

    @BeforeEach
    void cleanUp() {
        restaurantRepository.deleteAll();
    }

    @Test
    void shouldCreateMenuItemSuccessfully() throws Exception {
        // --- Arrange ---
        UUID restaurantId = UUID.randomUUID();

        // Tạo Restaurant giả trong DB trước
        RestaurantEntity restaurantEntity = RestaurantEntity.builder()
                .id(restaurantId)
                .name("Test Restaurant")
                .products(new ArrayList<>())
                .build();
        restaurantRepository.saveAndFlush(restaurantEntity);

        // Tạo Command với danh sách món ăn
        MenuItem item1 = MenuItem.builder()
                .name("Pizza Pepperoni")
                .price(new BigDecimal("150.00"))
                .quantity(100)
                .build();

        MenuItem item2 = MenuItem.builder()
                .name("Coca Cola")
                .price(new BigDecimal("20.00"))
                .quantity(200)
                .build();

        CreateMenuItemCommand command = CreateMenuItemCommand.builder()
                .restaurantId(restaurantId)
                .menuItems(List.of(item1, item2))
                .build();

        String jsonRequest = objectMapper.writeValueAsString(command);

        // --- Act ---
        mockMvc.perform(post("/restaurants/menu_item")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))

                // --- Assert ---
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.restaurantId").value(restaurantId.toString()))
                // Kiểm tra response trả về có chứa danh sách items đã tạo không
                .andExpect(jsonPath("$.menuItems", hasSize(2)));

        // --- Verify DB ---
        Optional<RestaurantEntity> updatedRestaurantOpt = restaurantRepository.findById(restaurantId);
        assertThat(updatedRestaurantOpt).isPresent();

        List<ProductEntity> products = updatedRestaurantOpt.get().getProducts();
        assertThat(products).hasSize(2);
        // Kiểm tra chi tiết một món để chắc chắn mapping đúng
        assertThat(products).anyMatch(p -> p.getName().equals("Pizza Pepperoni")
                && p.getPrice().compareTo(new BigDecimal("150.00")) == 0);
    }

    @Test
    void shouldReturnBadRequest_WhenCreateWithInvalidData() throws Exception {
        // --- Arrange ---
        UUID restaurantId = UUID.randomUUID();
        RestaurantEntity restaurantEntity = RestaurantEntity.builder()
                .id(restaurantId)
                .name("Test Restaurant")
                .products(new ArrayList<>())
                .build();
        restaurantRepository.saveAndFlush(restaurantEntity);

        // Giá tiền âm, Tên để trống
        CreateMenuItemCommand invalidCommand = CreateMenuItemCommand.builder()
                .restaurantId(restaurantId)
                .menuItems(List.of(
                        MenuItem.builder()
                                .name("") // Tên rỗng
                                .price(new BigDecimal("-10.00")) // Giá âm
                                .quantity(-1) // Số lượng âm
                                .build()
                ))
                .build();

        String jsonRequest = objectMapper.writeValueAsString(invalidCommand);

        // --- Act & Assert ---
        mockMvc.perform(post("/restaurants/menu_item")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldUpdateMenuItemSuccessfully() throws Exception {
        // --- Arrange ---
        UUID restaurantId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        // Tạo Restaurant và 1 Product có sẵn trong DB
        RestaurantEntity restaurant = RestaurantEntity.builder()
                .id(restaurantId)
                .name("Burger King")
                .products(new ArrayList<>())
                .build();

        ProductEntity product = ProductEntity.builder()
                .id(productId)
                .name("Old Burger")
                .price(new BigDecimal("50.00"))
                .quantity(10)
                .restaurant(restaurant)
                .build();

        restaurant.getProducts().add(product);
        restaurantRepository.saveAndFlush(restaurant);

        // Tạo Command Update
        UpdateMenuItemCommand updateCommand = UpdateMenuItemCommand.builder()
                .id(productId) // ID phải khớp với path variable
                .restaurantId(restaurantId)
                .name("New Super Burger")
                .price(new BigDecimal("99.99"))
                .quantity(50)
                .build();

        String jsonRequest = objectMapper.writeValueAsString(updateCommand);

        // --- Act ---
        mockMvc.perform(put("/restaurants/menu_item/{id}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Super Burger"))
                .andExpect(jsonPath("$.price").value(99.99));

        // --- Verify DB ---
        // Lấy lại từ DB để chắc chắn dữ liệu đã đổi
        // Tìm restaurant trước rồi lấy list product của nó
        RestaurantEntity restaurantInDb = restaurantRepository.findById(restaurantId).get();
        ProductEntity updatedProduct = restaurantInDb.getProducts().get(0);

        assertThat(updatedProduct.getId()).isEqualTo(productId);
        assertThat(updatedProduct.getName()).isEqualTo("New Super Burger");
        assertThat(updatedProduct.getPrice()).isEqualByComparingTo(new BigDecimal("99.99"));
        assertThat(updatedProduct.getQuantity()).isEqualTo(50);
    }

    @Test
    void shouldReturnNotFound_WhenUpdateNonExistentItem() throws Exception {
        // --- Arrange ---
        UUID randomProductId = UUID.randomUUID();
        UUID randomRestaurantId = UUID.randomUUID();

        UpdateMenuItemCommand command = UpdateMenuItemCommand.builder()
                .id(randomProductId)
                .restaurantId(randomRestaurantId)
                .name("Ghost Item")
                .price(BigDecimal.TEN)
                .quantity(10)
                .build();

        String jsonRequest = objectMapper.writeValueAsString(command);

        // --- Act & Assert ---
        mockMvc.perform(put("/restaurants/menu_item/{id}", randomProductId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound()) // Mong đợi 404 Not Found
                .andExpect(jsonPath("$.message").value("Cannot find restaurant with id: " + randomRestaurantId));
    }

    @Test
    void shouldReturnBadRequest_WhenIdMismatch() throws Exception {
        // --- Arrange ---
        UUID urlId = UUID.randomUUID();
        UUID bodyId = UUID.randomUUID();

        UpdateMenuItemCommand command = UpdateMenuItemCommand.builder()
                .id(bodyId)
                .restaurantId(UUID.randomUUID())
                .name("Item")
                .price(BigDecimal.TEN)
                .quantity(10)
                .build();

        String jsonRequest = objectMapper.writeValueAsString(command);

        // --- Act & Assert ---
        mockMvc.perform(put("/restaurants/menu_item/{id}", urlId) // URL ID
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest()); //
    }
}
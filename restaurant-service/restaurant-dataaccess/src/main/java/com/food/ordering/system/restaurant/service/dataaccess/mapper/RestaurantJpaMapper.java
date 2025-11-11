package com.food.ordering.system.restaurant.service.dataaccess.mapper;

import com.food.ordering.system.restaurant.service.dataaccess.entity.ProductEntity;
import com.food.ordering.system.restaurant.service.dataaccess.entity.RestaurantEntity;
import com.food.ordering.system.restaurant.service.domain.entity.Product;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import com.food.ordering.system.valueobject.Money;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class RestaurantJpaMapper {
    public Restaurant restaurantEntityToRestaurant(RestaurantEntity restaurantEntity){
        return Restaurant.builder()
                .id(restaurantEntity.getId())
                .name(restaurantEntity.getName())
                .products(productEntitiesToProducts(restaurantEntity.getProducts()))
                .build();
    }

    public RestaurantEntity restaurantToRestaurantEntity(Restaurant restaurant){
        RestaurantEntity restaurantEntity = RestaurantEntity.builder()
                .id(restaurant.getId())
                .name(restaurant.getName())
                .products(productsToProductEntities(restaurant.getProducts()))
                .build();

        // bidirectional relationship
        restaurantEntity.getProducts().forEach(productEntity -> productEntity.setRestaurant(restaurantEntity));
        return restaurantEntity;
    }

    private List<ProductEntity> productsToProductEntities(List<Product> products){
        return products.stream().map(
                product -> ProductEntity.builder()
                        .id(product.getId())
                        .name(product.getName())
                        .price(product.getPrice().getAmount())
                        .quantity(product.getQuantity())
                        .build())
                .collect(Collectors.toList());
    }

    private List<Product> productEntitiesToProducts(List<ProductEntity> productEntities){
        return productEntities.stream().map(
                productEntity -> Product.builder()
                        .id(productEntity.getId())
                        .restaurantId(productEntity.getRestaurant().getId())
                        .price(new Money(productEntity.getPrice()))
                        .name(productEntity.getName())
                        .quantity(productEntity.getQuantity())
                        .build())
                .collect(Collectors.toList());
    }
}

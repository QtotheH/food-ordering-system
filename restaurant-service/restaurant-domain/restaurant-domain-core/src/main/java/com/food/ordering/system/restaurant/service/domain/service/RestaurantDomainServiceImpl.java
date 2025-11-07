package com.food.ordering.system.restaurant.service.domain.service;

import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import com.food.ordering.system.restaurant.service.domain.entity.Product;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovalEvent;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovedEvent;
import com.food.ordering.system.restaurant.service.domain.event.OrderRejectedEvent;
import com.food.ordering.system.restaurant.service.domain.valueobject.OrderItem;
import com.food.ordering.system.valueobject.OrderApprovalStatus;
import com.food.ordering.system.valueobject.PaymentStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RestaurantDomainServiceImpl implements RestaurantDomainService{
    @Override
    public OrderApprovalEvent validateAndInitiateOrderApproval(OrderApproval orderApproval,
                                                               Optional<Restaurant> restaurant,
                                                               List<String> failureMessages){
        orderApproval.initiateOrderApproval();
        // check if creditEntry exists
        if(restaurant.isEmpty()){
            failureMessages.add("Could not find restaurant with restaurant id: " + orderApproval.getRestaurantId());
        } else{
            validateAndUpdateStockQuantity(orderApproval, restaurant, failureMessages);
        }

        // Nếu không xảy ra lỗi nào
        if(failureMessages.isEmpty()) {
            log.info("Order approval is initiated for order id {}", orderApproval.getOrderId());
            // Cập nhật trạng thái OrderApproval
            orderApproval.setOrderApprovalStatus(OrderApprovalStatus.APPROVED);
            // Trả về OrderApprovedEvent
            return new OrderApprovedEvent(orderApproval, ZonedDateTime.now());
        } else {
            // Trả về FAILED nếu không hợp lệ
            log.info("Order approval initiation is failed for order id {}",
                    orderApproval.getOrderId());
            orderApproval.setOrderApprovalStatus(OrderApprovalStatus.REJECTED);
            return new OrderRejectedEvent(orderApproval,
                    ZonedDateTime.now(), failureMessages);
        }
    }

    private void validateAndUpdateStockQuantity(OrderApproval orderApproval, Optional<Restaurant> restaurant, List<String> failureMessages) {
        if(restaurant.isPresent()){
            List<OrderItem> orderItems = orderApproval.getItems();
            List<Product> products = restaurant.get().getProducts();

            for(OrderItem item : orderItems){
                Product matchedProduct = products.stream()
                        .filter(p -> p.getId().equals(item.getProductId()))
                        .findFirst()
                        .orElse(null);

                if(matchedProduct == null)
                    failureMessages.add("Cannot find product with product id: "+item.getProductId());
                else if(matchedProduct.getQuantity() < item.getQuantity())
                    failureMessages.add("Stock quantity is not enough!");
                else{
                    int updatedStockQuantity = matchedProduct.getQuantity() - item.getQuantity();
                    matchedProduct.setQuantity(updatedStockQuantity);
                }
            }
        }
    }
}

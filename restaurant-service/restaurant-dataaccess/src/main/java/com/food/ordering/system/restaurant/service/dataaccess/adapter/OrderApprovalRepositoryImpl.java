package com.food.ordering.system.restaurant.service.dataaccess.adapter;

import com.food.ordering.system.restaurant.service.dataaccess.entity.OrderApprovalEntity;
import com.food.ordering.system.restaurant.service.dataaccess.mapper.OrderApprovalJpaMapper;
import com.food.ordering.system.restaurant.service.dataaccess.repository.OrderApprovalJpaRepository;
import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import org.springframework.stereotype.Repository;

@Repository
public class OrderApprovalRepositoryImpl implements com.food.ordering.system.restaurant.service.domain.ports.output.repository.OrderApprovalRepository {
    private final OrderApprovalJpaRepository repository;
    private final OrderApprovalJpaMapper mapper;

    public OrderApprovalRepositoryImpl(OrderApprovalJpaRepository repository, OrderApprovalJpaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public OrderApproval save(OrderApproval orderApproval) {
        OrderApprovalEntity orderApprovalEntity = mapper.orderApprovalToOrderApprovalEntity(orderApproval);
        OrderApprovalEntity savedOrderApprovalEntitty = repository.save(orderApprovalEntity);
        return mapper.orderApprovalEntityToOrderApproval(savedOrderApprovalEntitty);
    }
}

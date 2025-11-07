package com.food.ordering.system.restaurant.service.dataaccess.adapter;

import com.food.ordering.system.restaurant.service.dataaccess.entity1.OrderApprovalEntity;
import com.food.ordering.system.restaurant.service.dataaccess.mapper.OrderApprovalJpaMapper;
import com.food.ordering.system.restaurant.service.dataaccess.repository.OrderApprovalRepository;
import com.food.ordering.system.restaurant.service.domain.entity1.OrderApproval;

public class OrderApprovalRepositoryImpl implements com.food.ordering.system.restaurant.service.domain.ports.output.repository.OrderApprovalRepository {
    private final OrderApprovalRepository repository;
    private final OrderApprovalJpaMapper mapper;

    public OrderApprovalRepositoryImpl(OrderApprovalRepository repository, OrderApprovalJpaMapper mapper) {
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

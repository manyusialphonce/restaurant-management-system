package com.restaurant.management.service;

import com.restaurant.management.dto.request.OrderRequest;
import com.restaurant.management.dto.request.OrderStatusUpdateRequest;
import com.restaurant.management.dto.response.OrderResponse;

import java.util.List;

public interface OrderService {
    List<OrderResponse> getAll();
    List<OrderResponse> getForCurrentCustomer();
    OrderResponse getById(Long id);
    OrderResponse create(OrderRequest request);
    OrderResponse updateStatus(Long id, OrderStatusUpdateRequest request);
    void delete(Long id);
}

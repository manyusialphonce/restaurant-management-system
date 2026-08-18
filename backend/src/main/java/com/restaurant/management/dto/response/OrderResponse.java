package com.restaurant.management.dto.response;

import com.restaurant.management.entity.Order;
import com.restaurant.management.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class OrderResponse {

    private Long id;
    private CustomerSummaryResponse customer;
    private TableResponse table;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private List<OrderItemResponse> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public OrderResponse(Order order) {
        this.id = order.getId();
        this.customer = new CustomerSummaryResponse(order.getCustomer());
        this.table = order.getTable() != null ? new TableResponse(order.getTable()) : null;
        this.status = order.getStatus();
        this.totalAmount = order.getTotalAmount();
        this.items = order.getItems().stream().map(OrderItemResponse::new).collect(Collectors.toList());
        this.createdAt = order.getCreatedAt();
        this.updatedAt = order.getUpdatedAt();
    }

    public Long getId() {
        return id;
    }

    public CustomerSummaryResponse getCustomer() {
        return customer;
    }

    public TableResponse getTable() {
        return table;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public List<OrderItemResponse> getItems() {
        return items;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}

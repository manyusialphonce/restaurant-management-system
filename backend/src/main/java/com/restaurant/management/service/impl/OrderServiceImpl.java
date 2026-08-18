package com.restaurant.management.service.impl;

import com.restaurant.management.dto.request.OrderItemRequest;
import com.restaurant.management.dto.request.OrderRequest;
import com.restaurant.management.dto.request.OrderStatusUpdateRequest;
import com.restaurant.management.dto.response.OrderResponse;
import com.restaurant.management.entity.Customer;
import com.restaurant.management.entity.MenuItem;
import com.restaurant.management.entity.Order;
import com.restaurant.management.entity.OrderItem;
import com.restaurant.management.entity.RestaurantTable;
import com.restaurant.management.entity.User;
import com.restaurant.management.exception.BadRequestException;
import com.restaurant.management.exception.ResourceNotFoundException;
import com.restaurant.management.repository.CustomerRepository;
import com.restaurant.management.repository.MenuItemRepository;
import com.restaurant.management.repository.OrderRepository;
import com.restaurant.management.repository.RestaurantTableRepository;
import com.restaurant.management.repository.UserRepository;
import com.restaurant.management.security.SecurityUtils;
import com.restaurant.management.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Owns the order creation workflow: resolves the customer, table and each
 * requested menu item, then builds the {@link Order} aggregate through its
 * own {@code addItem} method so the total is always consistent.
 */
@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantTableRepository tableRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;

    public OrderServiceImpl(OrderRepository orderRepository, CustomerRepository customerRepository,
                             RestaurantTableRepository tableRepository, MenuItemRepository menuItemRepository,
                             UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
        this.menuItemRepository = menuItemRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAll() {
        return orderRepository.findAll().stream().map(OrderResponse::new).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getForCurrentCustomer() {
        Customer customer = currentCustomer();
        return orderRepository.findByCustomerId(customer.getId()).stream()
                .map(OrderResponse::new).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        return new OrderResponse(findEntity(id));
    }

    @Override
    public OrderResponse create(OrderRequest request) {
        Customer customer = request.getCustomerId() != null
                ? findCustomer(request.getCustomerId())
                : currentCustomer();

        RestaurantTable table = null;
        if (request.getTableId() != null) {
            table = tableRepository.findById(request.getTableId())
                    .orElseThrow(() -> ResourceNotFoundException.of("Table", request.getTableId()));
        }

        Order order = new Order(customer, table);
        for (OrderItemRequest itemRequest : request.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemRequest.getMenuItemId())
                    .orElseThrow(() -> ResourceNotFoundException.of("Menu item", itemRequest.getMenuItemId()));
            if (!menuItem.isAvailable()) {
                throw new BadRequestException("Menu item is not available: " + menuItem.getName());
            }
            order.addItem(new OrderItem(menuItem, itemRequest.getQuantity()));
        }

        return new OrderResponse(orderRepository.save(order));
    }

    @Override
    public OrderResponse updateStatus(Long id, OrderStatusUpdateRequest request) {
        Order order = findEntity(id);
        order.setStatus(request.getStatus());
        return new OrderResponse(orderRepository.save(order));
    }

    @Override
    public void delete(Long id) {
        orderRepository.delete(findEntity(id));
    }

    private Order findEntity(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", id));
    }

    private Customer findCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Customer", id));
    }

    private Customer currentCustomer() {
        User user = userRepository.findByUsername(SecurityUtils.getCurrentUsername())
                .orElseThrow(() -> ResourceNotFoundException.of("User", SecurityUtils.getCurrentUsername()));
        if (!(user instanceof Customer customer)) {
            throw new BadRequestException("Only customer accounts can perform this action");
        }
        return customer;
    }
}

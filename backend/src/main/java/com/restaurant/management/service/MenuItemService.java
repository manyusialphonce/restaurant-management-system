package com.restaurant.management.service;

import com.restaurant.management.dto.request.MenuItemRequest;
import com.restaurant.management.dto.response.MenuItemResponse;

import java.util.List;

public interface MenuItemService {
    List<MenuItemResponse> getAll();
    List<MenuItemResponse> getAvailable();
    MenuItemResponse getById(Long id);
    MenuItemResponse create(MenuItemRequest request);
    MenuItemResponse update(Long id, MenuItemRequest request);
    void delete(Long id);
}

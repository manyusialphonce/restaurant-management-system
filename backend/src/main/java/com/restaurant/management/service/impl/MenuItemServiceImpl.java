package com.restaurant.management.service.impl;

import com.restaurant.management.dto.request.MenuItemRequest;
import com.restaurant.management.dto.response.MenuItemResponse;
import com.restaurant.management.entity.Category;
import com.restaurant.management.entity.MenuItem;
import com.restaurant.management.exception.ResourceNotFoundException;
import com.restaurant.management.repository.CategoryRepository;
import com.restaurant.management.repository.MenuItemRepository;
import com.restaurant.management.service.MenuItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MenuItemServiceImpl implements MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final CategoryRepository categoryRepository;

    public MenuItemServiceImpl(MenuItemRepository menuItemRepository, CategoryRepository categoryRepository) {
        this.menuItemRepository = menuItemRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getAll() {
        return menuItemRepository.findAll().stream().map(MenuItemResponse::new).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getAvailable() {
        return menuItemRepository.findByAvailableTrue().stream().map(MenuItemResponse::new).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MenuItemResponse getById(Long id) {
        return new MenuItemResponse(findEntity(id));
    }

    @Override
    public MenuItemResponse create(MenuItemRequest request) {
        Category category = findCategory(request.getCategoryId());
        MenuItem item = new MenuItem(request.getName(), request.getDescription(), request.getPrice(),
                request.getImageUrl(), request.isAvailable(), category);
        return new MenuItemResponse(menuItemRepository.save(item));
    }

    @Override
    public MenuItemResponse update(Long id, MenuItemRequest request) {
        MenuItem item = findEntity(id);
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setImageUrl(request.getImageUrl());
        item.setAvailable(request.isAvailable());
        item.setCategory(findCategory(request.getCategoryId()));
        return new MenuItemResponse(menuItemRepository.save(item));
    }

    @Override
    public void delete(Long id) {
        menuItemRepository.delete(findEntity(id));
    }

    private MenuItem findEntity(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Menu item", id));
    }

    private Category findCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> ResourceNotFoundException.of("Category", categoryId));
    }
}

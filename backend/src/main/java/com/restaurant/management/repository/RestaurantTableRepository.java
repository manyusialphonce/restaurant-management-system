package com.restaurant.management.repository;

import com.restaurant.management.entity.RestaurantTable;
import com.restaurant.management.entity.TableStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    List<RestaurantTable> findByStatus(TableStatus status);
    boolean existsByTableNumber(Integer tableNumber);
}

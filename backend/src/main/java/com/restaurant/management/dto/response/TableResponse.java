package com.restaurant.management.dto.response;

import com.restaurant.management.entity.RestaurantTable;
import com.restaurant.management.entity.TableStatus;

public class TableResponse {

    private Long id;
    private Integer tableNumber;
    private Integer capacity;
    private TableStatus status;

    public TableResponse(RestaurantTable table) {
        this.id = table.getId();
        this.tableNumber = table.getTableNumber();
        this.capacity = table.getCapacity();
        this.status = table.getStatus();
    }

    public Long getId() {
        return id;
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public TableStatus getStatus() {
        return status;
    }
}

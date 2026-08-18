package com.restaurant.management.dto.request;

import com.restaurant.management.entity.TableStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class TableRequest {

    @NotNull @Positive(message = "Table number must be positive")
    private Integer tableNumber;

    @NotNull @Positive(message = "Capacity must be positive")
    private Integer capacity;

    private TableStatus status;

    public TableRequest() {
    }

    public Integer getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public TableStatus getStatus() {
        return status;
    }

    public void setStatus(TableStatus status) {
        this.status = status;
    }
}

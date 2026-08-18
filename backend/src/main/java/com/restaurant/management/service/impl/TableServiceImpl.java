package com.restaurant.management.service.impl;

import com.restaurant.management.dto.request.TableRequest;
import com.restaurant.management.dto.response.TableResponse;
import com.restaurant.management.entity.RestaurantTable;
import com.restaurant.management.entity.TableStatus;
import com.restaurant.management.exception.DuplicateResourceException;
import com.restaurant.management.exception.ResourceNotFoundException;
import com.restaurant.management.repository.RestaurantTableRepository;
import com.restaurant.management.service.TableService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TableServiceImpl implements TableService {

    private final RestaurantTableRepository tableRepository;

    public TableServiceImpl(RestaurantTableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TableResponse> getAll() {
        return tableRepository.findAll().stream().map(TableResponse::new).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TableResponse getById(Long id) {
        return new TableResponse(findEntity(id));
    }

    @Override
    public TableResponse create(TableRequest request) {
        if (tableRepository.existsByTableNumber(request.getTableNumber())) {
            throw new DuplicateResourceException("Table number already exists: " + request.getTableNumber());
        }
        RestaurantTable table = new RestaurantTable(request.getTableNumber(), request.getCapacity(),
                request.getStatus() != null ? request.getStatus() : TableStatus.AVAILABLE);
        return new TableResponse(tableRepository.save(table));
    }

    @Override
    public TableResponse update(Long id, TableRequest request) {
        RestaurantTable table = findEntity(id);
        table.setTableNumber(request.getTableNumber());
        table.setCapacity(request.getCapacity());
        if (request.getStatus() != null) {
            table.setStatus(request.getStatus());
        }
        return new TableResponse(tableRepository.save(table));
    }

    @Override
    public void delete(Long id) {
        tableRepository.delete(findEntity(id));
    }

    private RestaurantTable findEntity(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Table", id));
    }
}

package com.restaurant.management.service;

import com.restaurant.management.dto.request.TableRequest;
import com.restaurant.management.dto.response.TableResponse;

import java.util.List;

public interface TableService {
    List<TableResponse> getAll();
    TableResponse getById(Long id);
    TableResponse create(TableRequest request);
    TableResponse update(Long id, TableRequest request);
    void delete(Long id);
}

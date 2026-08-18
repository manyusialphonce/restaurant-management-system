package com.restaurant.management.service;

import com.restaurant.management.dto.request.ReservationRequest;
import com.restaurant.management.dto.request.ReservationStatusUpdateRequest;
import com.restaurant.management.dto.response.ReservationResponse;

import java.util.List;

public interface ReservationService {
    List<ReservationResponse> getAll();
    List<ReservationResponse> getForCurrentCustomer();
    ReservationResponse getById(Long id);
    ReservationResponse create(ReservationRequest request);
    ReservationResponse updateStatus(Long id, ReservationStatusUpdateRequest request);
    void delete(Long id);
}

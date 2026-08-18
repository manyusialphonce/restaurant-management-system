package com.restaurant.management.service.impl;

import com.restaurant.management.dto.request.ReservationRequest;
import com.restaurant.management.dto.request.ReservationStatusUpdateRequest;
import com.restaurant.management.dto.response.ReservationResponse;
import com.restaurant.management.entity.Customer;
import com.restaurant.management.entity.Reservation;
import com.restaurant.management.entity.RestaurantTable;
import com.restaurant.management.entity.User;
import com.restaurant.management.exception.BadRequestException;
import com.restaurant.management.exception.ResourceNotFoundException;
import com.restaurant.management.repository.CustomerRepository;
import com.restaurant.management.repository.ReservationRepository;
import com.restaurant.management.repository.RestaurantTableRepository;
import com.restaurant.management.repository.UserRepository;
import com.restaurant.management.security.SecurityUtils;
import com.restaurant.management.service.ReservationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantTableRepository tableRepository;
    private final UserRepository userRepository;

    public ReservationServiceImpl(ReservationRepository reservationRepository, CustomerRepository customerRepository,
                                   RestaurantTableRepository tableRepository, UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getAll() {
        return reservationRepository.findAll().stream().map(ReservationResponse::new).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getForCurrentCustomer() {
        Customer customer = currentCustomer();
        return reservationRepository.findByCustomerId(customer.getId()).stream()
                .map(ReservationResponse::new).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse getById(Long id) {
        return new ReservationResponse(findEntity(id));
    }

    @Override
    public ReservationResponse create(ReservationRequest request) {
        Customer customer = request.getCustomerId() != null
                ? findCustomer(request.getCustomerId())
                : currentCustomer();

        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> ResourceNotFoundException.of("Table", request.getTableId()));

        if (table.getCapacity() < request.getNumberOfGuests()) {
            throw new BadRequestException("Table capacity (" + table.getCapacity()
                    + ") is smaller than the number of guests (" + request.getNumberOfGuests() + ")");
        }

        Reservation reservation = new Reservation(customer, table, request.getReservationTime(),
                request.getNumberOfGuests(), request.getNotes());
        return new ReservationResponse(reservationRepository.save(reservation));
    }

    @Override
    public ReservationResponse updateStatus(Long id, ReservationStatusUpdateRequest request) {
        Reservation reservation = findEntity(id);
        reservation.setStatus(request.getStatus());
        return new ReservationResponse(reservationRepository.save(reservation));
    }

    @Override
    public void delete(Long id) {
        reservationRepository.delete(findEntity(id));
    }

    private Reservation findEntity(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Reservation", id));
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

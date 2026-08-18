package com.restaurant.management.dto.response;

import com.restaurant.management.entity.Reservation;
import com.restaurant.management.entity.ReservationStatus;

import java.time.LocalDateTime;

public class ReservationResponse {

    private Long id;
    private CustomerSummaryResponse customer;
    private TableResponse table;
    private LocalDateTime reservationTime;
    private Integer numberOfGuests;
    private ReservationStatus status;
    private String notes;
    private LocalDateTime createdAt;

    public ReservationResponse(Reservation reservation) {
        this.id = reservation.getId();
        this.customer = new CustomerSummaryResponse(reservation.getCustomer());
        this.table = new TableResponse(reservation.getTable());
        this.reservationTime = reservation.getReservationTime();
        this.numberOfGuests = reservation.getNumberOfGuests();
        this.status = reservation.getStatus();
        this.notes = reservation.getNotes();
        this.createdAt = reservation.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public CustomerSummaryResponse getCustomer() {
        return customer;
    }

    public TableResponse getTable() {
        return table;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

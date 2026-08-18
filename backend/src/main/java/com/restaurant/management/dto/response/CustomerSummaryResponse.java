package com.restaurant.management.dto.response;

import com.restaurant.management.entity.Customer;

public class CustomerSummaryResponse {

    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private int loyaltyPoints;

    public CustomerSummaryResponse(Customer customer) {
        this.id = customer.getId();
        this.fullName = customer.getFullName();
        this.email = customer.getEmail();
        this.phone = customer.getPhone();
        this.loyaltyPoints = customer.getLoyaltyPoints();
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }
}

package com.restaurant.management.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/**
 * A customer account. Extends {@link User} (inheritance) and overrides
 * {@link #describe()} (polymorphism) to provide customer-specific behaviour.
 */
@Entity
@Table(name = "customers")
@PrimaryKeyJoinColumn(name = "user_id")
public class Customer extends User {

    @Column(name = "loyalty_points", nullable = false)
    private int loyaltyPoints = 0;

    @Column(length = 255)
    private String address;

    public Customer() {
        super();
    }

    public Customer(String fullName, String email, String phone, String username, String password, String address) {
        super(fullName, email, phone, username, password, Role.CUSTOMER);
        this.address = address;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    /** Loyalty points can only accumulate through this controlled method. */
    public void addLoyaltyPoints(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Points to add cannot be negative");
        }
        this.loyaltyPoints += points;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String describe() {
        return "Customer: " + getFullName() + " (loyalty points: " + loyaltyPoints + ")";
    }
}

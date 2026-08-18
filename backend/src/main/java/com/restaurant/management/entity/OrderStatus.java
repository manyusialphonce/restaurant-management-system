package com.restaurant.management.entity;

/** Lifecycle status of an {@link Order}. */
public enum OrderStatus {
    PENDING,
    PREPARING,
    READY,
    SERVED,
    PAID,
    CANCELLED
}

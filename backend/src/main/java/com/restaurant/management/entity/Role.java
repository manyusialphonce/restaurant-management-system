package com.restaurant.management.entity;

/**
 * Security role used by Spring Security to grant authorities.
 * ADMIN  - full access, manages menu/tables/employees
 * STAFF  - manages orders and reservations (Employee subtype)
 * CUSTOMER - places orders and reservations (Customer subtype)
 */
public enum Role {
    ADMIN,
    STAFF,
    CUSTOMER
}

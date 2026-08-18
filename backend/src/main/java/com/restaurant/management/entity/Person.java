package com.restaurant.management.entity;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

import java.time.LocalDateTime;

/**
 * Base class for any human participant in the system (a {@link User}, which
 * is in turn specialised into {@link Customer} and {@link Employee}).
 *
 * Marked as {@code @MappedSuperclass} rather than {@code @Entity} so its
 * fields are inlined into the table of the first concrete/root entity
 * ({@link User}) rather than creating a table of its own. This class exists
 * purely to demonstrate OOP inheritance and to keep person-level fields
 * (encapsulated behind getters/setters) out of the subclasses.
 */
@MappedSuperclass
public abstract class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @Column(name = "full_name", nullable = false, length = 120)
    protected String fullName;

    @Column(nullable = false, unique = true, length = 150)
    protected String email;

    @Column(length = 20)
    protected String phone;

    @Column(name = "created_at", nullable = false, updatable = false)
    protected LocalDateTime createdAt;

    protected Person() {
        // Required by JPA
    }

    protected Person(String fullName, String email, String phone) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    // ---------- Encapsulation: controlled access via getters/setters ----------

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be blank");
        }
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("A valid email is required");
        }
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Every concrete subclass must describe itself; forces polymorphic
     * behaviour (method overriding) across the hierarchy.
     */
    public abstract String describe();
}

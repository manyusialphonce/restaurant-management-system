package com.restaurant.management.service.impl;

import com.restaurant.management.dto.request.LoginRequest;
import com.restaurant.management.dto.request.RegisterCustomerRequest;
import com.restaurant.management.dto.request.RegisterEmployeeRequest;
import com.restaurant.management.dto.response.JwtResponse;
import com.restaurant.management.entity.Customer;
import com.restaurant.management.entity.Employee;
import com.restaurant.management.entity.EmployeePosition;
import com.restaurant.management.entity.User;
import com.restaurant.management.exception.DuplicateResourceException;
import com.restaurant.management.repository.UserRepository;
import com.restaurant.management.security.JwtUtils;
import com.restaurant.management.security.UserDetailsImpl;
import com.restaurant.management.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Handles login and registration. Registration creates a {@link Customer} or
 * {@link Employee} (both subclasses of {@link User}, demonstrating
 * polymorphism: both are persisted through the same {@link UserRepository}).
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder,
                            AuthenticationManager authenticationManager, JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
    }

    @Override
    public JwtResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        String token = jwtUtils.generateToken(authentication);
        UserDetailsImpl principal = (UserDetailsImpl) authentication.getPrincipal();
        User user = userRepository.findByUsername(principal.getUsername())
                .orElseThrow(() -> new IllegalStateException("Authenticated user could not be reloaded"));

        return toJwtResponse(token, user);
    }

    @Override
    @Transactional
    public JwtResponse registerCustomer(RegisterCustomerRequest request) {
        validateUniqueness(request.getUsername(), request.getEmail());

        Customer customer = new Customer(
                request.getFullName(),
                request.getEmail(),
                request.getPhone(),
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                request.getAddress());

        userRepository.save(customer);
        String token = jwtUtils.generateTokenForUsername(customer.getUsername());
        return toJwtResponse(token, customer);
    }

    @Override
    @Transactional
    public JwtResponse registerEmployee(RegisterEmployeeRequest request) {
        validateUniqueness(request.getUsername(), request.getEmail());

        EmployeePosition position = request.getPosition();
        Employee employee = new Employee(
                request.getFullName(),
                request.getEmail(),
                request.getPhone(),
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                position,
                request.getSalary(),
                LocalDate.now());

        userRepository.save(employee);
        String token = jwtUtils.generateTokenForUsername(employee.getUsername());
        return toJwtResponse(token, employee);
    }

    private void validateUniqueness(String username, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username already taken: " + username);
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already registered: " + email);
        }
    }

    private JwtResponse toJwtResponse(String token, User user) {
        return new JwtResponse(token, user.getId(), user.getUsername(), user.getFullName(), user.getRole().name());
    }
}

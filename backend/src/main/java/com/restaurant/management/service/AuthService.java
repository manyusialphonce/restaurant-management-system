package com.restaurant.management.service;

import com.restaurant.management.dto.request.LoginRequest;
import com.restaurant.management.dto.request.RegisterCustomerRequest;
import com.restaurant.management.dto.request.RegisterEmployeeRequest;
import com.restaurant.management.dto.response.JwtResponse;

public interface AuthService {
    JwtResponse login(LoginRequest request);
    JwtResponse registerCustomer(RegisterCustomerRequest request);
    JwtResponse registerEmployee(RegisterEmployeeRequest request);
}

package com.restaurant.management;

import com.restaurant.management.entity.Customer;
import com.restaurant.management.entity.Employee;
import com.restaurant.management.entity.EmployeePosition;
import com.restaurant.management.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entry point of the Restaurant Management System backend.
 *
 * Starts an embedded Tomcat server, connects to PostgreSQL using the
 * settings in application.properties, and serves both the REST API (under
 * /api/**) and the built React frontend (from src/main/resources/static)
 * on the same port.
 */
@SpringBootApplication
public class RestaurantManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestaurantManagementApplication.class, args);
    }

    /**
     * Creates a default "admin" login account (plus one demo staff member
     * and one demo customer) the very first time the app runs against an
     * empty database, so there is always a way to log in and start adding
     * real data from the React app afterwards.
     *
     * Passwords are hashed with the same {@link PasswordEncoder} bean used
     * for normal registration — nothing is ever stored in plain text, and
     * no password hash needs to be hard-coded into a SQL seed file.
     *
     * Default credentials:
     *   admin     / admin123     (ADMIN)
     *   waiter1   / staff123     (STAFF)
     *   jane.doe  / customer123  (CUSTOMER)
     */
    @Bean
    public CommandLineRunner seedDefaultAccounts(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                Employee admin = new Employee(
                        "System Administrator", "admin@restaurant.com", "+255700000001",
                        "admin", passwordEncoder.encode("admin123"),
                        EmployeePosition.MANAGER, new BigDecimal("1500000.00"), LocalDate.now());
                userRepository.save(admin);

                Employee waiter = new Employee(
                        "Amina Waiter", "amina.waiter@restaurant.com", "+255700000002",
                        "waiter1", passwordEncoder.encode("staff123"),
                        EmployeePosition.WAITER, new BigDecimal("500000.00"), LocalDate.now());
                userRepository.save(waiter);

                Customer customer = new Customer(
                        "Jane Doe", "jane.doe@example.com", "+255711000001",
                        "jane.doe", passwordEncoder.encode("customer123"),
                        "12 Uhuru Street, Dar es Salaam");
                userRepository.save(customer);

                System.out.println("==================================================================");
                System.out.println(" Seeded default accounts (change these passwords after first login):");
                System.out.println("   Admin    -> username: admin     / password: admin123");
                System.out.println("   Staff    -> username: waiter1   / password: staff123");
                System.out.println("   Customer -> username: jane.doe  / password: customer123");
                System.out.println("==================================================================");
            }
        };
    }
}

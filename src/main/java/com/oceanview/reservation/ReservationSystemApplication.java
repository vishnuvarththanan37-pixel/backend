package com.oceanview.reservation;

import com.oceanview.reservation.dao.UserDAO;
import com.oceanview.reservation.model.User;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class ReservationSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReservationSystemApplication.class, args);
    }

    /**
     * Seed a default admin user if it doesn't exist.
     * email: admin@gmail.com
     * password: Admin123@
     */
    @Bean
    public CommandLineRunner seedAdmin(UserDAO userDAO, PasswordEncoder passwordEncoder) {
        return args -> {
            String adminEmail = "admin@gmail.com";
            if (!userDAO.existsByEmail(adminEmail)) {
                User admin = new User();
                admin.setName("System Admin");
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode("Admin123@"));
                // Keep within @Size(max = 15) constraint on contactNumber
                admin.setContactNumber("+10000000000");
                admin.setAddress("Ocean View Resort HQ");
                admin.setRole(User.Role.admin);
                admin.setAccountLocked(false);
                admin.setFailedLoginAttempts(0);
                userDAO.save(admin);
                System.out.println("[INIT] Seeded default admin user: " + adminEmail);
            }
        };
    }
}


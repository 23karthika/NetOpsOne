package com.netopsone.user_service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.netopsone.user_service.model.User;
import com.netopsone.user_service.repository.UserRepo;

@SpringBootApplication
@EnableDiscoveryClient
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner init(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepo.findByEmail("superadmin@netops.com") == null) {
                User superAdmin = new User();
                superAdmin.setName("Super Admin");
                superAdmin.setEmail("superadmin@netops.com");
                superAdmin.setPassword(passwordEncoder.encode("superadmin123"));
                superAdmin.setRole(User.Role.ADMIN);
                superAdmin.setStatus(User.Status.ACTIVE);
                superAdmin.setPhone("9999999999");
                userRepo.save(superAdmin);
                System.out.println("Default Super Admin created — email: superadmin@netops.com / password: superadmin123");
            } else {
                System.out.println("Super Admin already exists, skipping.");
            }
        };
    }
}
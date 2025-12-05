package com.capgemini.classicmodelbusiness.config;

import com.capgemini.classicmodelbusiness.entity.User;
import com.capgemini.classicmodelbusiness.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner init(UserService userService) {
        return args -> {
            if (userService.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword("admin123");
                admin.setRoles(Set.of("ROLE_ADMIN"));
                userService.register(admin);
            }
            if (userService.findByUsername("employee").isEmpty()) {
                User emp = new User();
                emp.setUsername("employee");
                emp.setPassword("employee123");
                emp.setRoles(Set.of("ROLE_EMPLOYEE"));
                userService.register(emp);
            }
            if (userService.findByUsername("user").isEmpty()) {
                User user = new User();
                user.setUsername("user");
                user.setPassword("user123");
                user.setRoles(Set.of("ROLE_USER"));
                userService.register(user);
            }
        };
    }
}


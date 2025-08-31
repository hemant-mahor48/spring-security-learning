package com.example.springsecurity.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "Welcome to Spring Security Learning Project! " +
               "This is a basic Spring Boot application with Spring Security dependency. " +
               "Available endpoints: /api/users, /api/products";
    }

    @GetMapping("/public")
    public String publicEndpoint() {
        return "This is a public endpoint accessible to everyone.";
    }

    @GetMapping("/admin")
    public String adminEndpoint() {
        return "This is an admin endpoint that will be secured with Spring Security.";
    }

    @GetMapping("/user")
    public String userEndpoint() {
        return "This is a user endpoint that will be secured with Spring Security.";
    }
}
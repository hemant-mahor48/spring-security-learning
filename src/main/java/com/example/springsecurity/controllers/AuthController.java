package com.example.springsecurity.controllers;

import com.example.springsecurity.entities.LoginRequest;
import com.example.springsecurity.entities.LoginResponse;
import com.example.springsecurity.entities.UserRequest;
import com.example.springsecurity.services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@RequestBody @Valid LoginRequest loginRequest){
        return ResponseEntity.ok(authService.loginUser(loginRequest));
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody @Valid UserRequest userRequest){
        Long userId = authService.registerUser(userRequest);
        return ResponseEntity.ok("Successfully registered user with userId : " + userId);
    }
}

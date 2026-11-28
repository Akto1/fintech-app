package com.example.fintech_app.controllers;

import com.example.fintech_app.DTO.UserLoginRequest;
import com.example.fintech_app.DTO.UserRegister;
import com.example.fintech_app.DTO.UserResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.example.fintech_app.services.UserService;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class UserController {

    private final UserService service;
    @PostMapping("/register")
    public  UserResponseDTO createUser(@Valid @RequestBody UserRegister user){
    return service.createUser(user);
    }

    @PostMapping("/login")
    public String login(@Valid @RequestBody UserLoginRequest user) {
        return service.login(user);
    }

    @GetMapping("/myprofile")
    public String aboutMe(Principal principal){
        String email = principal.getName();
        return service.aboutMe(email);

    }
}

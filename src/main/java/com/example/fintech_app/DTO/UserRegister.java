package com.example.fintech_app.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRegister(
      @NotBlank  String username,
      @NotBlank  String phoneNumber,
      @NotBlank @Email String email,
      @Size(min = 6,max = 15) String password)
{}

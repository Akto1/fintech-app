package com.example.fintech_app.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserLoginRequest(
        @Email @NotBlank String email,
        @Size(min = 6,max = 15) String password
) {
}

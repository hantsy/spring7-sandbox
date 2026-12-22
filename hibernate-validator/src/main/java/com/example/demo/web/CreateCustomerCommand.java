package com.example.demo.web;

import com.example.demo.validation.UniqueEmail;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateCustomerCommand(
        @NotBlank String name,
        @NotBlank @Email @UniqueEmail String email
) {
}

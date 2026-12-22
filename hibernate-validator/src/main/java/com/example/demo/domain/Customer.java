package com.example.demo.domain;

import java.util.UUID;

public record Customer(UUID id, String name, String email) {

    public static Customer of(String name, String email) {
        return new Customer(UUID.randomUUID(), name, email);
    }
}

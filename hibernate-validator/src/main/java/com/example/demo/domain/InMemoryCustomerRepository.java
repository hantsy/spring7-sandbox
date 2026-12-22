package com.example.demo.domain;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryCustomerRepository implements CustomerRepository {

    private final Map<UUID, Customer> customers = new ConcurrentHashMap<>();

    @Override
    public boolean existsByEmail(String email) {
        return this.customers.values().stream()
                .anyMatch(customer -> customer.email().equalsIgnoreCase(email));
    }

    @Override
    public Customer save(Customer customer) {
        this.customers.put(customer.id(), customer);
        return customer;
    }

    @Override
    public Optional<Customer> findById(UUID id) {
        return Optional.ofNullable(this.customers.get(id));
    }

    @Override
    public List<Customer> findAll() {
        return List.copyOf(this.customers.values());
    }

    @Override
    public void deleteAll() {
        this.customers.clear();
    }
}

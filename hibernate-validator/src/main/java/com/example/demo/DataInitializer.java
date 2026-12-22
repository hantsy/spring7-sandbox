package com.example.demo;

import com.example.demo.domain.Customer;
import com.example.demo.domain.CustomerRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CustomerRepository customers;

    public DataInitializer(CustomerRepository customers) {
        this.customers = customers;
    }

    @PostConstruct
    public void init() {
        var saved = this.customers.save(Customer.of("Hantsy Bai", "hantsy@example.com"));
        log.debug("seeded customer: {}", saved);
    }
}

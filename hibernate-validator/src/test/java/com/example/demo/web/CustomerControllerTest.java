package com.example.demo.web;

import com.example.demo.AppConfig;
import com.example.demo.JacksonJsonMapperConfig;
import com.example.demo.domain.Customer;
import com.example.demo.domain.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

/**
 * @author hantsy
 */
@SpringJUnitWebConfig(classes = {AppConfig.class, WebConfig.class, JacksonJsonMapperConfig.class})
public class CustomerControllerTest {

    @Autowired
    WebApplicationContext ctx;

    @Autowired
    CustomerRepository customers;

    MockMvc rest;

    @BeforeEach
    public void setup() {
        this.customers.deleteAll();
        this.customers.save(Customer.of("Hantsy Bai", "hantsy@example.com"));
        this.rest = webAppContextSetup(ctx)
                .addDispatcherServletCustomizer(s -> s.setEnableLoggingRequestDetails(true))
                .build();
    }

    @Test
    public void getAllCustomers() throws Exception {
        this.rest.perform(get("/customers").accept(MediaType.APPLICATION_JSON))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.size()", equalTo(1)),
                        jsonPath("$[0].email", equalTo("hantsy@example.com"))
                );
    }

    @Test
    public void createCustomer() throws Exception {
        this.rest.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Jane Doe","email":"jane@example.com"}
                                """))
                .andExpectAll(
                        status().isCreated(),
                        header().string("Location", containsString("/customers/"))
                );
    }

    @Test
    public void createCustomer_whenBodyInvalid() throws Exception {
        this.rest.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_PROBLEM_JSON)
                        .content("""
                                {"name":"","email":"not-an-email"}
                                """))
                .andExpectAll(
                        status().isBadRequest(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.status", equalTo(400)),
                        jsonPath("$.title", equalTo("Bad Request"))
                );
    }

    @Test
    public void createCustomer_whenEmailAlreadyRegistered() throws Exception {
        this.rest.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_PROBLEM_JSON)
                        .content("""
                                {"name":"Another Hantsy","email":"hantsy@example.com"}
                                """))
                .andExpectAll(
                        status().isBadRequest(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.status", equalTo(400))
                );
    }

    @Test
    public void getCustomer_whenNotFound() throws Exception {
        var customerId = UUID.randomUUID();

        this.rest.perform(get("/customers/{id}", customerId)
                        .accept(MediaType.APPLICATION_JSON, MediaType.APPLICATION_PROBLEM_JSON))
                .andExpectAll(
                        status().isNotFound(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.status", equalTo(404)),
                        jsonPath("$.title", equalTo("Not Found"))
                );
    }
}

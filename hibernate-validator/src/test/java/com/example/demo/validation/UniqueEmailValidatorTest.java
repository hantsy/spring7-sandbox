package com.example.demo.validation;

import com.example.demo.AppConfig;
import com.example.demo.JacksonJsonMapperConfig;
import com.example.demo.domain.Customer;
import com.example.demo.domain.CustomerRepository;
import com.example.demo.web.WebConfig;
import jakarta.validation.Validator;
import org.hibernate.validator.HibernateValidatorFactory;
import org.hibernate.validator.bean.BeanRetrieval;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author hantsy
 */
@SpringJUnitWebConfig(classes = {AppConfig.class, WebConfig.class, JacksonJsonMapperConfig.class})
public class UniqueEmailValidatorTest {

    @Autowired
    CustomerRepository customers;

    @Autowired
    Validator validator;

    @BeforeEach
    public void setup() {
        this.customers.deleteAll();
        this.customers.save(Customer.of("Hantsy Bai", "hantsy@example.com"));
    }

    @Test
    public void beanProviderResolvesCustomerRepositoryFromSpring() {
        var resolved = this.validator.unwrap(HibernateValidatorFactory.class)
                .getBeanResolver()
                .resolve(CustomerRepository.class, BeanRetrieval.BEAN)
                .get();

        assertThat(resolved).isSameAs(this.customers);
    }

    @Test
    public void uniqueEmailRejectsRegisteredAddress() {
        var violations = this.validator.validate(new CreateCustomerForm("Jane Doe", "hantsy@example.com"));

        assertThat(violations)
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("email");
    }

    @Test
    public void uniqueEmailAcceptsUnusedAddress() {
        var violations = this.validator.validate(new CreateCustomerForm("Jane Doe", "jane@example.com"));

        assertThat(violations).isEmpty();
    }

    record CreateCustomerForm(String name, @UniqueEmail String email) {
    }
}

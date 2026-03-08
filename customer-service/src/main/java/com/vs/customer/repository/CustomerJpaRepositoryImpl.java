package com.vs.customer.repository;

import com.vs.customer.dto.CustomerDTO;
import com.vs.customer.dto.CustomersDTO;
import com.vs.customer.exception.CustomerNotFoundException;
import com.vs.customer.model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Profile("local")  // Only use this repository in local profile
@Primary  // Make this the primary CustomerRepository implementation in local profile
public class CustomerJpaRepositoryImpl implements CustomerRepository {

    private final CustomerJpaRepository jpaRepository;

    @Autowired
    public CustomerJpaRepositoryImpl(@Lazy CustomerJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public CustomersDTO findAll() throws Throwable {
        CustomersDTO retVal = new CustomersDTO();
        for (Customer customer : jpaRepository.findAll()) {
            retVal.addCustomer(mapToDTO(customer));
        }
        return retVal;
    }

    @Override
    public CustomerDTO find(String id) throws Throwable {
        Optional<Customer> customer = jpaRepository.findById(id);
        if (customer.isPresent()) {
            return mapToDTO(customer.get());
        } else {
            throw new CustomerNotFoundException("Customer with Id '" + id + "' Not Found");
        }
    }

    @Override
    public CustomerDTO create(CustomerDTO customerDTO) throws Throwable {
        Customer customer = mapToEntity(customerDTO);
        customer = jpaRepository.save(customer);
        return mapToDTO(customer);
    }

    @Override
    public CustomerDTO update(CustomerDTO customerDTO) throws Throwable {
        Customer customer = mapToEntity(customerDTO);
        customer = jpaRepository.save(customer);
        return mapToDTO(customer);
    }

    @Override
    public int delete(String id) throws Throwable {
        if (jpaRepository.existsById(id)) {
            jpaRepository.deleteById(id);
            return 1;
        }
        return 0;
    }

    private CustomerDTO mapToDTO(Customer customer) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getCustomerId());
        dto.setCustomerName(customer.getCustomerName());
        dto.setEmail(customer.getEmail());
        dto.setPassword(customer.getPassword());
        dto.setPhone(customer.getPhone());
        dto.setAddress(customer.getAddress());
        return dto;
    }

    private Customer mapToEntity(CustomerDTO dto) {
        Customer customer = new Customer();
        customer.setCustomerId(dto.getId());
        customer.setCustomerName(dto.getCustomerName());
        customer.setEmail(dto.getEmail());
        customer.setPassword(dto.getPassword());
        customer.setPhone(dto.getPhone());
        customer.setAddress(dto.getAddress());
        return customer;
    }
}

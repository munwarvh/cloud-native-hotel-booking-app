package com.vs.customer.repository;

import com.vs.customer.dto.CustomerDTO;
import com.vs.customer.dto.CustomersDTO;

public interface CustomerRepository {

    CustomersDTO findAll() throws Throwable;

    CustomerDTO find(String id) throws Throwable;

    CustomerDTO create(CustomerDTO customer) throws Throwable;

    CustomerDTO update(CustomerDTO customer) throws Throwable;

    int delete(String id) throws Throwable;
}


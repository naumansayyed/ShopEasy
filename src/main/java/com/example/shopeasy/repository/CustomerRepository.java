package com.example.shopeasy.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.shopeasy.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long>{

}

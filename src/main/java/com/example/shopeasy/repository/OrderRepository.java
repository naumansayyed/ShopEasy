package com.example.shopeasy.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.shopeasy.entity.CustomerOrder;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long>{

	List<CustomerOrder> findByCustomerId(Long customerId);
}

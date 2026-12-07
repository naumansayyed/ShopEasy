package com.example.shopeasy.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.shopeasy.entity.CartItem;
import java.util.List;


public interface CartRepository extends JpaRepository<CartItem, Long> {
        List<CartItem> findByCustomerId(Long customerId);
}

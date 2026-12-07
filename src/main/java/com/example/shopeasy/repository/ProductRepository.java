package com.example.shopeasy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.shopeasy.entity.Product;
import java.util.List;


public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByNameContainingIgnoreCase (String name);
    List<Product> findByCategoryIgnoreCase (String category);
    List<Product> findByPriceBetween(double minPrice, double maxPrice);
    List<Product> findByStockGreaterThan(int stock);

}

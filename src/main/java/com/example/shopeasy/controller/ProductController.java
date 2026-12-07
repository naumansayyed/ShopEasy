package com.example.shopeasy.controller;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.example.shopeasy.dto.ProductRequest;
import com.example.shopeasy.dto.ProductResponse;
import com.example.shopeasy.entity.Product;
import com.example.shopeasy.exception.ProductNotFoundException;
import com.example.shopeasy.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductRepository productRepository;
	
	public ProductController(ProductRepository productRepository) {
		  this.productRepository = productRepository;
	   }
	
	@GetMapping("/sort")
	public List<Product> sortProducts(@RequestParam(defaultValue = "asc") String order) {
		
		Sort.Direction direction;
		
				 if(order.equalsIgnoreCase("desc")) {
					 
					 direction = Sort.Direction.DESC;
				 
				 } else {
					
					 direction = Sort.Direction.ASC;
				 }
				 
		 return productRepository.findAll(Sort.by(direction, "price"));
	}
	
	@GetMapping("/page-sort")
	public Page<Product> getProductsWithPaginationAndSorting(
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "2") int size,
	        @RequestParam(defaultValue = "asc") String order) {

	    Sort.Direction direction =
	            order.equalsIgnoreCase("desc")
	            ? Sort.Direction.DESC
	            : Sort.Direction.ASC;

	    Pageable pageable = PageRequest.of(
	            page, size, Sort.by(direction, "price"));

	    return productRepository.findAll(pageable);
	}
	
	@GetMapping("/page")
	public Page<Product> getProductsWithPagination (
			  @RequestParam(defaultValue = "0") int page,
			  @RequestParam(defaultValue = "5") int size) {
		
		Pageable pageable = PageRequest.of(page, size);
		
				return productRepository.findAll(pageable);
	}
	
	@GetMapping("/available")
	public List<Product> getAvailableProducts() {
		return productRepository.findByStockGreaterThan(0);
		
	}
	
	@GetMapping("/price")
	public List<Product> getProductByPrice(@RequestParam double min,
			                               @RequestParam double max) {
			return productRepository.findByPriceBetween(min, max);	
	}
	
	@GetMapping("/category")
	public List<Product> getProductByCategory(@RequestParam String name) {
		return productRepository.findByCategoryIgnoreCase(name);
		
	}
	
	@GetMapping("/search")
	public List<Product> searchProducts(@RequestParam String name) {
		return productRepository.findByNameContainingIgnoreCase(name);
		
	}
	
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteProduct(@PathVariable Long id) {
		if(!productRepository.existsById(id)) {
			throw new ProductNotFoundException("Product not found");	
		}	
		productRepository.deleteById(id);
	}
	
	@PutMapping("/{id}")
	public Product updateProduct(@PathVariable Long id,@Valid @RequestBody ProductRequest request) {
		 
		Product product = productRepository.findById(id)
				       .orElseThrow(() -> new ProductNotFoundException("Product not found"));
		  
		  product.setName(request.getName());
		  product.setDescription(request.getDescription());
		  product.setPrice(request.getPrice());
		  product.setCategory(request.getCategory());
		  product.setStock(request.getStock());
		  product.setImageUrl(request.getImageUrl());
		  
		  return productRepository.save(product);
	}
	
	@GetMapping
	public List<ProductResponse> getAllProducts() {
		return productRepository.findAll()
				                  .stream()
				                  .map(product -> new ProductResponse (
				                	  product.getId(),
				                	  product.getName(), 
				                	  product.getPrice(),
				                	  product.getCategory(),
				                	  product.getStock(),
				                	  product.getDescription(),
				                	  product.getImageUrl()))
				                  .collect(Collectors.toList());
	   }
	
	@GetMapping("/{id}")
	public Product getProductById(@PathVariable Long id) {

	    return productRepository.findById(id)
	            .orElseThrow(() ->
	                new ProductNotFoundException("Product not found"));
	}
	
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Product addProduct(@Valid @RequestBody ProductRequest request) {
		
		Product product = new Product();
		
		product.setName(request.getName());
		product.setPrice(request.getPrice());
		product.setStock(request.getStock());
		product.setDescription(request.getDescription());
		product.setCategory(request.getCategory());
		product.setImageUrl(request.getImageUrl());
		
		    return productRepository.save(product);
	   }	
	}

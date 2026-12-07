package com.example.shopeasy.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.shopeasy.entity.CartItem;
import com.example.shopeasy.exception.CartItemNotFoundException;
import com.example.shopeasy.exception.CustomerNotFoundException;
import com.example.shopeasy.exception.ProductNotFoundException;
import com.example.shopeasy.repository.CartRepository;
import com.example.shopeasy.repository.CustomerRepository;
import com.example.shopeasy.repository.ProductRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart")
public class CartController {

	private final CartRepository cartRepository;
	private final CustomerRepository customerRepository;
	private final ProductRepository productRepository;
	
	@PostMapping
	 public CartItem addToCart(@Valid @RequestBody CartItem cartItem) {
		
		if(!customerRepository.existsById(cartItem.getCustomerId())) {
			throw new CustomerNotFoundException("Customer not found");
		}
		
		if(!productRepository.existsById(cartItem.getProductId())) {
			throw new ProductNotFoundException("Product not found");
		}
        return cartRepository.save(cartItem);
    }

    @GetMapping("/{customerId}")
    public List<CartItem> getCustomerCart(
            @PathVariable Long customerId) {
        return cartRepository.findByCustomerId(customerId);
    }
    
    @PutMapping("/{id}")
    public CartItem updateCartItem(@PathVariable Long id,@Valid @RequestBody CartItem updatedItem) {
    	             CartItem item = cartRepository.findById(id)
    	            		 .orElseThrow(() -> new CartItemNotFoundException("Cart item not found"));
    	             item.setQuantity(updatedItem.getQuantity());
    	             return cartRepository.save(item);
    }
    
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCartItem(@PathVariable Long id) {
    	       if(!cartRepository.existsById(id)) {
    	    	      throw new CartItemNotFoundException("Cart item not found");
    	    }
    	       cartRepository.deleteById(id);
    }
    
    public CartController ( 
    	           CartRepository cartRepository,
    	           CustomerRepository customerRepository,
    	           ProductRepository productRepository) {
    	           
    	           this.cartRepository = cartRepository;
    	           this.customerRepository = customerRepository;
    	           this.productRepository = productRepository;
    }
}


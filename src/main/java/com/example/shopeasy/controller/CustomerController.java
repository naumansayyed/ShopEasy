package com.example.shopeasy.controller;

import com.example.shopeasy.entity.Customer;
import com.example.shopeasy.exception.CustomerNotFoundException;
import com.example.shopeasy.repository.CustomerRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @PostMapping
    public Customer addCustomer(@Valid @RequestBody Customer customer) {
        return customerRepository.save(customer);
    }

    @GetMapping("/{id}")
    public Customer getCustomersById(@PathVariable Long id) {
        return customerRepository.findById(id)
        		.orElseThrow(() -> new CustomerNotFoundException("Customer Not Found"));
    }
    
    @PutMapping("/{id}")
    public Customer updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody Customer updatedCustomer) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                    new CustomerNotFoundException("Customer Not Found"));

        customer.setName(updatedCustomer.getName());
        customer.setEmail(updatedCustomer.getEmail());
        customer.setPhone(updatedCustomer.getPhone());

        return customerRepository.save(customer);
    }
    
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCsutomer(@PathVariable Long id) {
    	  
    	if(!customerRepository.existsById(id)) {
    		throw new CustomerNotFoundException("Customer not found");
    	}
    	 customerRepository.deleteById(id);
    }
    
    @GetMapping
    public List<Customer> getAllCustomers() {
    	return customerRepository.findAll();
    }
}
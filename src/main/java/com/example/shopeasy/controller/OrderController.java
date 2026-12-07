package com.example.shopeasy.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import com.example.shopeasy.entity.CartItem;
import com.example.shopeasy.entity.CustomerOrder;
import com.example.shopeasy.entity.OrderItem;
import com.example.shopeasy.entity.Product;
import com.example.shopeasy.exception.CustomerNotFoundException;
import com.example.shopeasy.repository.CartRepository;
import com.example.shopeasy.repository.CustomerRepository;
import com.example.shopeasy.repository.OrderRepository;
import com.example.shopeasy.repository.ProductRepository;

	@RestController
	@RequestMapping("/api/orders")
	public class OrderController {

	    private final OrderRepository orderRepository;
	    private final CustomerRepository customerRepository;
	    private final CartRepository cartRepository;
	    private final ProductRepository productRepository;

	    public OrderController( 
	    	    OrderRepository orderRepository,
	        	CustomerRepository customerRepository,
	        	CartRepository cartRepository,
	        	ProductRepository productRepository) {
	    	
	    	   this.orderRepository = orderRepository;
	    	   this.customerRepository = customerRepository;
	    	   this.cartRepository = cartRepository;
	    	   this.productRepository = productRepository;
	    
	    } 

	    @PostMapping
	    @ResponseStatus(HttpStatus.CREATED)
	    @Transactional
	    public CustomerOrder placeOrder(@RequestBody CustomerOrder order) {

	    	 if(!customerRepository.existsById(order.getCustomerId())) {
	    		 throw new CustomerNotFoundException("Customer not found");
	    	 }
	    	 
	    	 List <CartItem> cartItems = cartRepository.findByCustomerId(order.getCustomerId());
	    	 
	    	    if(cartItems.isEmpty()) {
	    	    	  throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Cart is empty");
	    	    }
	    	    
	    	    double total = 0;
	    	    
	    	    for(CartItem item: cartItems) {
	    	    	
	    	    Product product = productRepository.findById(item.getProductId())
	    	    	.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found"));
	    	    
	    	    if(item.getQuantity() <= 0) {
	    	    	      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid cart quantity");
	    	    }
	    	    
	    	    if(product.getStock() < item.getQuantity()) {
	    	    	      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Insufficient product stock");
	    	    }
	    	    total += product.getPrice() * item.getQuantity(); 
	     }
	    	    for(CartItem item : cartItems) {
	    	    	Product product = productRepository.findById(item.getProductId())
	    	    	 .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found"));
	    	         product.setStock(product.getStock() - item.getQuantity());
	    	          productRepository.save(product);
	    	    }
	    	     String paymentMethod = order.getPaymentMethod();
	    	     
	    	        if(paymentMethod == null ||
	    	        		!List.of("COD", "UPI").contains(paymentMethod.trim().toUpperCase())) {
	    	        	throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
	    	        			                  "Invalid Payment Method. Choose COD or UPI.");
	    	        }
	    	    order.setPaymentMethod(paymentMethod.trim().toUpperCase());
	    	    order.setTotalAmount(total);
	    	    order.setStatus("PLACED");
	        order.setOrderDate(LocalDateTime.now());
	        
	        for (CartItem item : cartItems) {

	            Product product = productRepository.findById(item.getProductId())
	                .orElseThrow(() -> new ResponseStatusException(
	                    HttpStatus.NOT_FOUND, "Product not found"));

	            OrderItem orderItem = new OrderItem();

	            orderItem.setProductId(item.getProductId());
	            orderItem.setQuantity(item.getQuantity());
	            orderItem.setPrice(product.getPrice());

	            order.addItem(orderItem);
	        }
	        	
	        CustomerOrder savedOrder = orderRepository.save(order);

	        cartRepository.deleteAll(cartItems);

	        return savedOrder;
	}

	    @GetMapping
	    public List<CustomerOrder> getAllOrders() {
	        return orderRepository.findAll();
	    }

	    @GetMapping("/{id}")
	    public CustomerOrder getOrderById(@PathVariable Long id) {
	        return orderRepository.findById(id)
	                .orElseThrow(() -> new ResponseStatusException(
	                        HttpStatus.NOT_FOUND, "Order not found"));
	    }
	    
	    @GetMapping("/customer/{customerId}")
	    public List<CustomerOrder> getOrderByCustomer(@PathVariable  Long customerId) {
	    	         if(!customerRepository.existsById(customerId)) {
	    	        	 throw new CustomerNotFoundException("Customer not found");
	    	         }
					 return orderRepository.findByCustomerId(customerId);
	       }
	    
	    @PutMapping("/{id}/status")
	    public CustomerOrder updateOrderStatus(
	            @PathVariable Long id,
	            @RequestParam String status) {

	        CustomerOrder order = orderRepository.findById(id)
	                .orElseThrow(() -> new ResponseStatusException(
	                        HttpStatus.NOT_FOUND, "Order not found"));

	        String newStatus = status.trim().toUpperCase();
	        String currentStatus = order.getStatus();

	        if ("PLACED".equals(currentStatus)
	                && "SHIPPED".equals(newStatus)) {

	            order.setStatus(newStatus);

	        } else if ("SHIPPED".equals(currentStatus)
	                && "DELIVERED".equals(newStatus)) {

	            order.setStatus(newStatus);

	        } else {
	            throw new ResponseStatusException(
	                    HttpStatus.BAD_REQUEST,
	                    "Invalid order status transition");
	        }

	        return orderRepository.save(order);
	    }  
	    
	    @PutMapping("/{id}/cancel")
	    @Transactional
	    public CustomerOrder cancelOrder(@PathVariable Long id) {
	    	  CustomerOrder order = orderRepository.findById(id)
	    			  .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
	            
	    	          if(!"PLACED".equalsIgnoreCase(order.getStatus())) {
	    	        	  throw new ResponseStatusException(
	    	        			  HttpStatus.BAD_REQUEST, "Only placed orders can be cancelled");
	    	          }
	    	          
	    	          for(OrderItem item: order.getItems()) {
	    	        	  Product product = productRepository.findById(item.getProductId())
	    	        			  .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
	    	        	  
	    	        	    product.setStock(product.getStock() + item.getQuantity());
	    	        	    productRepository.save(product);
	    	          }
	    	          order.setStatus("CANCELLED");
					  return orderRepository.save(order);
	       }
	}

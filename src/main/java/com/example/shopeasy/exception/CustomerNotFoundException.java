package com.example.shopeasy.exception;

import com.example.shopeasy.entity.Customer;

public class CustomerNotFoundException extends RuntimeException{
  
	public CustomerNotFoundException(String message) {
		super(message);
	}
}

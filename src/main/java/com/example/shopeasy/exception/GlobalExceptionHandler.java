package com.example.shopeasy.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ProductNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	
	public String handleProductNotFound(ProductNotFoundException e) {
	
		return e.getMessage();
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public String handleValidationError(
	        MethodArgumentNotValidException ex) {

	    return ex.getBindingResult()
	             .getFieldErrors()
	             .get(0)
	             .getDefaultMessage();
	}
	
	@ExceptionHandler(CustomerNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String handleCustomerNotFound(CustomerNotFoundException e) {
		return e.getMessage();
		
	}
	
	@ExceptionHandler(CartItemNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String handleCartItemNotFound(CartItemNotFoundException e) {
		return e.getMessage();	
	}
	
	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<String> handleResponseStatusException(
			    ResponseStatusException e) {
					return ResponseEntity
							.status(e.getStatusCode())
							.body(e.getReason());
		
	}
}

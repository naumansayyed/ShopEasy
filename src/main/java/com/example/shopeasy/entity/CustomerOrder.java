package com.example.shopeasy.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class CustomerOrder {
 
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY) 
	 
	private Long id;
	private Long customerId;
	private double totalAmount;
	private 	String status;
	private String paymentMethod;
	private LocalDateTime orderDate;
	 
	 public CustomerOrder() {	 
	 }

	 public Long getId() {
	        return id;
	    }
	   
	 public Long getCustomerId() {
		 return customerId;
	 }
	 
	 public void setCustomerId(Long customerId) {
		 this.customerId = customerId;
	 }

	 public double getTotalAmount() {
		 return totalAmount;
	 }

	 public void setTotalAmount(double totalAmount) {
		 this.totalAmount = totalAmount;
	 }

	 public String getStatus() {
		 return status;
	 }

	 public void setStatus(String status) {
		 this.status = status;
	 }

	 public LocalDateTime getOrderDate() {
		 return orderDate;
	 }

	 public void setOrderDate(LocalDateTime orderDate) {
		 this.orderDate = orderDate;
	 }
	 
	 @OneToMany(mappedBy = "order",
			 cascade = jakarta.persistence.CascadeType.ALL,
			 orphanRemoval = true)
	 private List<OrderItem> items = new ArrayList<>();

	 public List<OrderItem> getItems() {
		return items; 
	 }
	 
	 public void setItems(List<OrderItem> items) {
		 this.items = items;
	 }
      
	 public void addItem(OrderItem item) {
		 items.add(item);
		 item.setOrder(this);
		 
	 }
	 
	 public String getPaymentMethod() {
		 return paymentMethod;
	 }

	 public void setPaymentMethod(String paymentMethod) {
		 this.paymentMethod = paymentMethod;
	        }
	 }

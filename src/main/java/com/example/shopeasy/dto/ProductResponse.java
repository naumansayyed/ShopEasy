package com.example.shopeasy.dto;

public class ProductResponse {

    private Long id;
    private String name;
    private double price;
    private String category;
    private int stock;
    private String description;
    private String imageUrl;

    public ProductResponse(Long id, String name,
            double price, String category, int stock, String description, String imageUrl) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.stock = stock;
        this.description = description;
        this.imageUrl = imageUrl;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public int getStock() {
        return stock;
    }

	public String getDescription() {
		return description;
	}

	public String getImageUrl() {
		return imageUrl;
	}
}

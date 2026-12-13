package com.sandeeprsuthar.ajt.unit5.model;

import java.io.Serializable;

/**
 * P05 - Product JavaBean for the catalogue.
 *
 * @author sandeeprsuthar
 */
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String category;
    private double price;
    private int stock;
    private String description;

    public Product() { }

    public Product(int id, String name, String category, double price, int stock, String description) {
        this.id = id; this.name = name; this.category = category; this.price = price; this.stock = stock; this.description = description;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isInStock() { return stock > 0; }
    public double getPriceWithGst() { return Math.round(price * 1.18 * 100) / 100.0; }
}

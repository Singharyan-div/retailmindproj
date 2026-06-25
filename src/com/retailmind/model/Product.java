package com.retailmind.model;

public class Product {
    private int id;
    private String name;
    private double price;
    private String category;
    private int stockLevel;
    private int popularity; // Number of units sold

    public Product(int id, String name, double price, String category, int stockLevel, int popularity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.stockLevel = stockLevel;
        this.popularity = popularity;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getStockLevel() { return stockLevel; }
    public void setStockLevel(int stockLevel) { this.stockLevel = stockLevel; }

    public int getPopularity() { return popularity; }
    public void setPopularity(int popularity) { this.popularity = popularity; }

    @Override
    public String toString() {
        return String.format("Product[ID=%d, Name='%s', Price=$%.2f, Category='%s', Stock=%d, Popularity=%d]",
                id, name, price, category, stockLevel, popularity);
    }
}

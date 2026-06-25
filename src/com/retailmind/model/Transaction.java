package com.retailmind.model;

public class Transaction {
    private int id;
    private int productId;
    private int quantity;
    private double revenue;
    private int hour; // 0 to 23 (represented daily sales time)

    public Transaction(int id, int productId, int quantity, double revenue, int hour) {
        this.id = id;
        this.productId = productId;
        this.quantity = quantity;
        this.revenue = revenue;
        this.hour = hour;
    }

    public int getId() { return id; }
    public int getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public double getRevenue() { return revenue; }
    public int getHour() { return hour; }

    @Override
    public String toString() {
        return String.format("Transaction[ID=%d, ProductID=%d, Qty=%d, Revenue=$%.2f, Hour=%d:00]",
                id, productId, quantity, revenue, hour);
    }
}

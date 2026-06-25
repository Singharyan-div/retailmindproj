package com.retailmind.util;

import com.retailmind.model.Product;
import com.retailmind.model.Transaction;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CSVHelper {
    private static final String DATA_DIR = "data";
    private static final String PRODUCTS_CSV = DATA_DIR + "/products.csv";
    private static final String TRANSACTIONS_CSV = DATA_DIR + "/transactions.csv";

    static {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public static List<Product> loadProducts() {
        List<Product> products = new ArrayList<>();
        File file = new File(PRODUCTS_CSV);

        if (!file.exists()) {
            products = getMockProducts();
            saveProducts(products);
            return products;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            br.readLine(); // Skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = parseCsvLine(line);
                if (parts.length >= 6) {
                    int id = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();
                    double price = Double.parseDouble(parts[2].trim());
                    String category = parts[3].trim();
                    int stock = Integer.parseInt(parts[4].trim());
                    int popularity = Integer.parseInt(parts[5].trim());
                    products.add(new Product(id, name, price, category, stock, popularity));
                }
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to load products from CSV: " + e.getMessage());
        }
        return products;
    }

    public static void saveProducts(List<Product> products) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(PRODUCTS_CSV))) {
            bw.write("id,name,price,category,stockLevel,popularity");
            bw.newLine();
            for (Product p : products) {
                bw.write(String.format("%d,%s,%.2f,%s,%d,%d",
                        p.getId(),
                        escapeCsvField(p.getName()),
                        p.getPrice(),
                        escapeCsvField(p.getCategory()),
                        p.getStockLevel(),
                        p.getPopularity()
                ));
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to save products to CSV: " + e.getMessage());
        }
    }

    public static List<Transaction> loadTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        File file = new File(TRANSACTIONS_CSV);

        if (!file.exists()) {
            transactions = getMockTransactions();
            saveTransactions(transactions);
            return transactions;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            br.readLine(); // Skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = parseCsvLine(line);
                if (parts.length >= 5) {
                    int id = Integer.parseInt(parts[0].trim());
                    int productId = Integer.parseInt(parts[1].trim());
                    int quantity = Integer.parseInt(parts[2].trim());
                    double revenue = Double.parseDouble(parts[3].trim());
                    int hour = Integer.parseInt(parts[4].trim());
                    transactions.add(new Transaction(id, productId, quantity, revenue, hour));
                }
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to load transactions from CSV: " + e.getMessage());
        }
        return transactions;
    }

    public static void saveTransactions(List<Transaction> transactions) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(TRANSACTIONS_CSV))) {
            bw.write("id,productId,quantity,revenue,hour");
            bw.newLine();
            for (Transaction t : transactions) {
                bw.write(String.format("%d,%d,%d,%.2f,%d",
                        t.getId(),
                        t.getProductId(),
                        t.getQuantity(),
                        t.getRevenue(),
                        t.getHour()
                ));
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to save transactions to CSV: " + e.getMessage());
        }
    }

    private static String[] parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        result.add(sb.toString());
        return result.toArray(new String[0]);
    }

    private static String escapeCsvField(String field) {
        if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }

    private static List<Product> getMockProducts() {
        List<Product> list = new ArrayList<>();
        list.add(new Product(101, "Elite Laptop", 799.99, "Electronics", 15, 80));
        list.add(new Product(105, "Wireless Headphones", 99.99, "Accessories", 50, 95));
        list.add(new Product(102, "Pro Smartphone", 599.99, "Electronics", 30, 120));
        list.add(new Product(104, "Fast Charger USB-C", 19.99, "Accessories", 120, 40));
        list.add(new Product(103, "Smart Watch V4", 199.99, "Electronics", 25, 75));
        return list;
    }

    private static List<Transaction> getMockTransactions() {
        List<Transaction> list = new ArrayList<>();
        list.add(new Transaction(1, 101, 2, 1599.98, 10));
        list.add(new Transaction(2, 102, 1, 599.99, 11));
        list.add(new Transaction(3, 105, 5, 499.95, 14));
        list.add(new Transaction(4, 104, 10, 199.90, 16));
        list.add(new Transaction(5, 103, 3, 599.97, 19));
        return list;
    }
}

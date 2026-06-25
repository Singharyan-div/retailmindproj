package com.retailmind.dsa.greedy_dp;

import com.retailmind.model.Product;
import java.util.ArrayList;
import java.util.List;

public class Knapsack01 {
    public static class StockItem {
        public Product product;
        public int weight; // in kg
        public double profit; // in $

        public StockItem(Product product, int weight, double profit) {
            this.product = product;
            this.weight = weight;
            this.profit = profit;
        }
    }

    public static class StockingResult {
        public double maxProfit;
        public List<Product> selectedProducts;

        public StockingResult(double maxProfit, List<Product> selectedProducts) {
            this.maxProfit = maxProfit;
            this.selectedProducts = selectedProducts;
        }
    }

    public static StockingResult optimizeStocking(List<StockItem> items, int capacity) {
        int n = items.size();
        if (n == 0 || capacity == 0) {
            return new StockingResult(0.0, new ArrayList<>());
        }

        // DP table storing max profit for subproblems
        double[][] dp = new double[n + 1][capacity + 1];

        // Fill the DP table
        for (int i = 1; i <= n; i++) {
            StockItem item = items.get(i - 1);
            for (int w = 0; w <= capacity; w++) {
                if (item.weight <= w) {
                    dp[i][w] = Math.max(dp[i - 1][w], dp[i - 1][w - item.weight] + item.profit);
                } else {
                    dp[i][w] = dp[i - 1][w];
                }
            }
        }

        // Backtrack to find the selected items
        List<Product> selected = new ArrayList<>();
        double resProfit = dp[n][capacity];
        int w = capacity;
        for (int i = n; i > 0 && resProfit > 0; i--) {
            // If the value comes from dp[i-1][w], it means the item was not selected.
            // Otherwise, it was selected.
            if (dp[i][w] != dp[i - 1][w]) {
                StockItem item = items.get(i - 1);
                selected.add(item.product);
                resProfit -= item.profit;
                w -= item.weight;
            }
        }

        return new StockingResult(dp[n][capacity], selected);
    }
}

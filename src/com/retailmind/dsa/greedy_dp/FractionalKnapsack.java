package com.retailmind.dsa.greedy_dp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FractionalKnapsack {
    public static class Item {
        public String name;
        public double value;
        public double weight;

        public Item(String name, double value, double weight) {
            this.name = name;
            this.value = value;
            this.weight = weight;
        }

        public double getDensity() {
            return value / weight;
        }
    }

    public static class KnapsackResult {
        public double totalValue;
        public List<String> details;

        public KnapsackResult(double totalValue, List<String> details) {
            this.totalValue = totalValue;
            this.details = details;
        }
    }

    public static KnapsackResult optimizeShelfSpace(List<Item> items, double capacity) {
        // Sort items by density descending
        List<Item> sortedItems = new ArrayList<>(items);
        Collections.sort(sortedItems, (a, b) -> Double.compare(b.getDensity(), a.getDensity()));

        double currentWeight = 0.0;
        double totalValue = 0.0;
        List<String> details = new ArrayList<>();

        for (Item item : sortedItems) {
            if (currentWeight >= capacity) break;

            double remaining = capacity - currentWeight;
            if (item.weight <= remaining) {
                // Take the whole item
                currentWeight += item.weight;
                totalValue += item.value;
                details.add(String.format("Took 100%% of %s (Weight: %.1f kg, Value: $%.2f)", item.name, item.weight, item.value));
            } else {
                // Take a fraction of the item
                double fraction = remaining / item.weight;
                double takenValue = item.value * fraction;
                totalValue += takenValue;
                currentWeight += remaining;
                details.add(String.format("Took %.1f%% of %s (Weight: %.1f kg / %.1f kg, Value: $%.2f)", 
                        fraction * 100, item.name, remaining, item.weight, takenValue));
                break; // Knapsack is full
            }
        }

        return new KnapsackResult(totalValue, details);
    }
}

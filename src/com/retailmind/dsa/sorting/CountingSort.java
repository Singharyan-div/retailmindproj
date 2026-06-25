package com.retailmind.dsa.sorting;

import com.retailmind.model.Product;
import java.util.ArrayList;
import java.util.List;

public class CountingSort {
    public static void sort(List<Product> products) {
        if (products == null || products.size() < 2) return;

        // Find the maximum and minimum popularity (sales frequency)
        int max = products.get(0).getPopularity();
        int min = products.get(0).getPopularity();
        for (Product p : products) {
            if (p.getPopularity() > max) max = p.getPopularity();
            if (p.getPopularity() < min) min = p.getPopularity();
        }

        int range = max - min + 1;
        int[] count = new int[range];
        Product[] output = new Product[products.size()];

        // Store count of each popularity
        for (Product p : products) {
            count[p.getPopularity() - min]++;
        }

        // Change count[i] so that count[i] now contains actual position of this popularity
        // We do this to sort in DESCENDING order of popularity (sales frequency)
        for (int i = range - 2; i >= 0; i--) {
            count[i] += count[i + 1];
        }

        // Build the output array
        for (int i = products.size() - 1; i >= 0; i--) {
            Product p = products.get(i);
            int pos = count[p.getPopularity() - min] - 1;
            output[pos] = p;
            count[p.getPopularity() - min]--;
        }

        // Copy the output array to products list
        for (int i = 0; i < products.size(); i++) {
            products.set(i, output[i]);
        }
    }
}

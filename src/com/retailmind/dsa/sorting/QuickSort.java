package com.retailmind.dsa.sorting;

import com.retailmind.model.Product;
import java.util.List;

public class QuickSort {
    public static void sort(List<Product> products) {
        if (products.size() < 2) return;
        quickSort(products, 0, products.size() - 1);
    }

    private static void quickSort(List<Product> list, int low, int high) {
        if (low < high) {
            int pi = partition(list, low, high);
            quickSort(list, low, pi - 1);
            quickSort(list, pi + 1, high);
        }
    }

    private static int partition(List<Product> list, int low, int high) {
        // Pivot selection: middle element to avoid worst-case on sorted lists
        int mid = low + (high - low) / 2;
        swap(list, mid, high);

        Product pivot = list.get(high);
        int i = (low - 1);

        // Sorting in descending order of popularity
        for (int j = low; j < high; j++) {
            if (list.get(j).getPopularity() >= pivot.getPopularity()) {
                i++;
                swap(list, i, j);
            }
        }

        swap(list, i + 1, high);
        return i + 1;
    }

    private static void swap(List<Product> list, int i, int j) {
        Product temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }
}

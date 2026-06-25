package com.retailmind.dsa.sorting;

import com.retailmind.model.Product;
import java.util.List;

public class HeapSort {
    /**
     * Sorts products by price.
     * @param products The list of products to sort.
     * @param ascending True for lowest-to-highest (ascending), false for highest-to-lowest (descending).
     */
    public static void sort(List<Product> products, boolean ascending) {
        int n = products.size();
        if (n < 2) return;

        // Build heap (rearrange array)
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(products, n, i, ascending);
        }

        // One by one extract an element from heap
        for (int i = n - 1; i > 0; i--) {
            // Move current root to end
            swap(products, 0, i);

            // call heapify on the reduced heap
            heapify(products, i, 0, ascending);
        }
    }

    private static void heapify(List<Product> list, int n, int i, boolean ascending) {
        int target = i; // Initialize target (largest for max-heap, smallest for min-heap)
        int l = 2 * i + 1; // left child
        int r = 2 * i + 2; // right child

        if (ascending) {
            // Ascending sort -> Build MAX-HEAP to sort ascending in place
            if (l < n && list.get(l).getPrice() > list.get(target).getPrice()) {
                target = l;
            }
            if (r < n && list.get(r).getPrice() > list.get(target).getPrice()) {
                target = r;
            }
        } else {
            // Descending sort -> Build MIN-HEAP to sort descending in place
            if (l < n && list.get(l).getPrice() < list.get(target).getPrice()) {
                target = l;
            }
            if (r < n && list.get(r).getPrice() < list.get(target).getPrice()) {
                target = r;
            }
        }

        // If target is not root
        if (target != i) {
            swap(list, i, target);

            // Recursively heapify the affected sub-tree
            heapify(list, n, target, ascending);
        }
    }

    private static void swap(List<Product> list, int i, int j) {
        Product temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }
}

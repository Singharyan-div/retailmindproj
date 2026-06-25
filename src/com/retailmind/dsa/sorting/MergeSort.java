package com.retailmind.dsa.sorting;

import com.retailmind.model.Transaction;
import java.util.ArrayList;
import java.util.List;

public class MergeSort {
    public static void sort(List<Transaction> transactions) {
        if (transactions.size() < 2) return;
        mergeSort(transactions, 0, transactions.size() - 1);
    }

    private static void mergeSort(List<Transaction> list, int left, int right) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSort(list, left, mid);
            mergeSort(list, mid + 1, right);
            merge(list, left, mid, right);
        }
    }

    private static void merge(List<Transaction> list, int left, int mid, int right) {
        List<Transaction> temp = new ArrayList<>(right - left + 1);
        int i = left;
        int j = mid + 1;

        // Sort descending by revenue
        while (i <= mid && j <= right) {
            if (list.get(i).getRevenue() >= list.get(j).getRevenue()) {
                temp.add(list.get(i));
                i++;
            } else {
                temp.add(list.get(j));
                j++;
            }
        }

        while (i <= mid) {
            temp.add(list.get(i));
            i++;
        }

        while (j <= right) {
            temp.add(list.get(j));
            j++;
        }

        for (int k = 0; k < temp.size(); k++) {
            list.set(left + k, temp.get(k));
        }
    }
}

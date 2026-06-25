package com.retailmind.dsa.greedy_dp;

import com.retailmind.model.Promotion;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ActivitySelection {
    public static List<Promotion> selectMaxPromotions(List<Promotion> promotions) {
        List<Promotion> selected = new ArrayList<>();
        if (promotions == null || promotions.isEmpty()) return selected;

        // Sort promotions by endHour ascending. If end hours are equal, sort by expectedProfit descending.
        List<Promotion> sorted = new ArrayList<>(promotions);
        Collections.sort(sorted, (p1, p2) -> {
            if (p1.getEndHour() != p2.getEndHour()) {
                return Integer.compare(p1.getEndHour(), p2.getEndHour());
            }
            return Double.compare(p2.getExpectedProfit(), p1.getExpectedProfit());
        });

        // The first activity is always selected
        Promotion lastSelected = sorted.get(0);
        selected.add(lastSelected);

        for (int i = 1; i < sorted.size(); i++) {
            Promotion current = sorted.get(i);
            // If the start time of the current promotion is >= end time of the last selected, select it
            if (current.getStartHour() >= lastSelected.getEndHour()) {
                selected.add(current);
                lastSelected = current;
            }
        }

        return selected;
    }
}

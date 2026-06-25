package com.retailmind.dsa.multiway;

public class FenwickTree {
    private double[] tree;
    private int size;

    public FenwickTree(int size) {
        this.size = size;
        this.tree = new double[size + 1];
    }

    public void update(int index, double delta) {
        // index is 1-based externally
        for (; index <= size; index += index & -index) {
            tree[index] += delta;
        }
    }

    public double query(int index) {
        double sum = 0;
        for (; index > 0; index -= index & -index) {
            sum += tree[index];
        }
        return sum;
    }

    public double queryRange(int l, int r) {
        if (l > r) return 0;
        return query(r) - query(l - 1);
    }
}

package com.retailmind.dsa.multiway;

public class SegmentTree {
    private int[] tree;
    private int n;

    public SegmentTree(int[] arr) {
        this.n = arr.length;
        this.tree = new int[4 * n];
        build(arr, 0, 0, n - 1);
    }

    private void build(int[] arr, int node, int start, int end) {
        if (start == end) {
            tree[node] = arr[start];
            return;
        }
        int mid = start + (end - start) / 2;
        int leftNode = 2 * node + 1;
        int rightNode = 2 * node + 2;

        build(arr, leftNode, start, mid);
        build(arr, rightNode, mid + 1, end);

        tree[node] = tree[leftNode] + tree[rightNode];
    }

    public int query(int l, int r) {
        return queryRec(0, 0, n - 1, l, r);
    }

    private int queryRec(int node, int start, int end, int l, int r) {
        if (r < start || end < l) {
            return 0; // Out of range
        }
        if (l <= start && end <= r) {
            return tree[node]; // Completely inside range
        }
        int mid = start + (end - start) / 2;
        int leftSum = queryRec(2 * node + 1, start, mid, l, r);
        int rightSum = queryRec(2 * node + 2, mid + 1, end, l, r);
        return leftSum + rightSum;
    }

    public void update(int index, int val) {
        updateRec(0, 0, n - 1, index, val);
    }

    private void updateRec(int node, int start, int end, int index, int val) {
        if (start == end) {
            tree[node] = val;
            return;
        }
        int mid = start + (end - start) / 2;
        if (index <= mid) {
            updateRec(2 * node + 1, start, mid, index, val);
        } else {
            updateRec(2 * node + 2, mid + 1, end, index, val);
        }
        tree[node] = tree[2 * node + 1] + tree[2 * node + 2];
    }
}

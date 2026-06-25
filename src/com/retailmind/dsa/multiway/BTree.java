package com.retailmind.dsa.multiway;

import com.retailmind.model.Product;

public class BTree {
    private static final int T = 3; // Minimum degree of B-Tree (Max keys = 2*T - 1 = 5, Max children = 6)

    private static class Node {
        int n; // Number of keys currently stored
        int[] keys = new int[2 * T - 1];
        Product[] values = new Product[2 * T - 1];
        Node[] children = new Node[2 * T];
        boolean leaf = true;

        Node() {}
    }

    private Node root;

    public BTree() {
        this.root = new Node();
    }

    public Product search(int key) {
        return searchRec(root, key);
    }

    private Product searchRec(Node node, int key) {
        int i = 0;
        while (i < node.n && key > node.keys[i]) {
            i++;
        }

        if (i < node.n && key == node.keys[i]) {
            return node.values[i];
        }

        if (node.leaf) {
            return null;
        }

        return searchRec(node.children[i], key);
    }

    public void insert(int key, Product value) {
        Node r = root;
        if (r.n == 2 * T - 1) {
            Node s = new Node();
            root = s;
            s.leaf = false;
            s.n = 0;
            s.children[0] = r;
            splitChild(s, 0, r);
            insertNonFull(s, key, value);
        } else {
            insertNonFull(r, key, value);
        }
    }

    private void insertNonFull(Node node, int key, Product value) {
        int i = node.n - 1;

        if (node.leaf) {
            while (i >= 0 && key < node.keys[i]) {
                node.keys[i + 1] = node.keys[i];
                node.values[i + 1] = node.values[i];
                i--;
            }
            node.keys[i + 1] = key;
            node.values[i + 1] = value;
            node.n++;
        } else {
            while (i >= 0 && key < node.keys[i]) {
                i--;
            }
            i++;
            Node child = node.children[i];
            if (child.n == 2 * T - 1) {
                splitChild(node, i, child);
                if (key > node.keys[i]) {
                    i++;
                }
            }
            insertNonFull(node.children[i], key, value);
        }
    }

    private void splitChild(Node parent, int idx, Node child) {
        Node z = new Node();
        z.leaf = child.leaf;
        z.n = T - 1;

        for (int j = 0; j < T - 1; j++) {
            z.keys[j] = child.keys[j + T];
            z.values[j] = child.values[j + T];
            child.keys[j + T] = 0;
            child.values[j + T] = null;
        }

        if (!child.leaf) {
            for (int j = 0; j < T; j++) {
                z.children[j] = child.children[j + T];
                child.children[j + T] = null;
            }
        }

        child.n = T - 1;

        for (int j = parent.n; j >= idx + 1; j--) {
            parent.children[j + 1] = parent.children[j];
        }
        parent.children[idx + 1] = z;

        for (int j = parent.n - 1; j >= idx; j--) {
            parent.keys[j + 1] = parent.keys[j];
            parent.values[j + 1] = parent.values[j];
        }
        parent.keys[idx] = child.keys[T - 1];
        parent.values[idx] = child.values[T - 1];
        child.keys[T - 1] = 0;
        child.values[T - 1] = null;

        parent.n++;
    }
}

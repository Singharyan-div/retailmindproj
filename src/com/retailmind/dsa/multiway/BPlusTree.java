package com.retailmind.dsa.multiway;

import com.retailmind.model.Product;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BPlusTree {
    private static final int M = 4; // Order of the B+ Tree (max children for internal nodes = 4, max keys = 3)

    private abstract static class Node {
        int numKeys;
        double[] keys = new double[M];

        abstract boolean isLeaf();
    }

    private static class InternalNode extends Node {
        Node[] children = new Node[M + 1];

        @Override
        boolean isLeaf() {
            return false;
        }
    }

    private static class LeafNode extends Node {
        List<Product>[] values = new List[M];
        LeafNode next;
        LeafNode prev;

        LeafNode() {
            for (int i = 0; i < M; i++) {
                values[i] = new ArrayList<>();
            }
        }

        @Override
        boolean isLeaf() {
            return true;
        }
    }

    private Node root;

    public BPlusTree() {
        this.root = new LeafNode();
    }

    public List<Product> rangeQuery(double low, double high) {
        List<Product> result = new ArrayList<>();
        LeafNode leaf = findLeaf(root, low);

        while (leaf != null) {
            for (int i = 0; i < leaf.numKeys; i++) {
                double key = leaf.keys[i];
                if (key >= low && key <= high) {
                    result.addAll(leaf.values[i]);
                } else if (key > high) {
                    return result;
                }
            }
            leaf = leaf.next;
        }
        return result;
    }

    private LeafNode findLeaf(Node node, double key) {
        if (node.isLeaf()) {
            return (LeafNode) node;
        }
        InternalNode internal = (InternalNode) node;
        int i = 0;
        while (i < internal.numKeys && key >= internal.keys[i]) {
            i++;
        }
        return findLeaf(internal.children[i], key);
    }

    public void insert(double key, Product value) {
        root = insertRec(root, key, value);
    }

    private Node insertRec(Node node, double key, Product value) {
        if (node.isLeaf()) {
            LeafNode leaf = (LeafNode) node;
            insertIntoLeaf(leaf, key, value);
            if (leaf.numKeys == M) {
                return splitLeaf(leaf);
            }
            return leaf;
        }

        InternalNode internal = (InternalNode) node;
        int i = 0;
        while (i < internal.numKeys && key >= internal.keys[i]) {
            i++;
        }

        Node newChild = insertRec(internal.children[i], key, value);
        if (newChild != internal.children[i]) {
            // A split occurred, insert split node into this internal node
            double splitKey = getSplitKey(newChild);
            insertIntoInternal(internal, splitKey, newChild);
            if (internal.numKeys == M) {
                return splitInternal(internal);
            }
        }
        return internal;
    }

    private double getSplitKey(Node node) {
        return node.keys[0];
    }

    private void insertIntoLeaf(LeafNode leaf, double key, Product value) {
        int i = 0;
        while (i < leaf.numKeys && leaf.keys[i] < key) {
            i++;
        }

        if (i < leaf.numKeys && leaf.keys[i] == key) {
            leaf.values[i].add(value);
            return;
        }

        for (int j = leaf.numKeys; j > i; j--) {
            leaf.keys[j] = leaf.keys[j - 1];
            leaf.values[j] = leaf.values[j - 1];
        }
        leaf.keys[i] = key;
        leaf.values[i] = new ArrayList<>(Collections.singletonList(value));
        leaf.numKeys++;
    }

    private Node splitLeaf(LeafNode leaf) {
        LeafNode newLeaf = new LeafNode();
        int splitIndex = M / 2;

        for (int i = splitIndex; i < M; i++) {
            newLeaf.keys[i - splitIndex] = leaf.keys[i];
            newLeaf.values[i - splitIndex] = leaf.values[i];
            leaf.keys[i] = 0;
            leaf.values[i] = new ArrayList<>();
        }

        newLeaf.numKeys = M - splitIndex;
        leaf.numKeys = splitIndex;

        newLeaf.next = leaf.next;
        if (leaf.next != null) {
            leaf.next.prev = newLeaf;
        }
        leaf.next = newLeaf;
        newLeaf.prev = leaf;

        InternalNode parent = new InternalNode();
        parent.keys[0] = newLeaf.keys[0];
        parent.children[0] = leaf;
        parent.children[1] = newLeaf;
        parent.numKeys = 1;

        return parent;
    }

    private void insertIntoInternal(InternalNode parent, double key, Node rightChild) {
        int i = 0;
        while (i < parent.numKeys && parent.keys[i] < key) {
            i++;
        }
        for (int j = parent.numKeys; j > i; j--) {
            parent.keys[j] = parent.keys[j - 1];
            parent.children[j + 1] = parent.children[j];
        }
        parent.keys[i] = key;
        parent.children[i + 1] = rightChild;
        parent.numKeys++;
    }

    private Node splitInternal(InternalNode internal) {
        InternalNode newInternal = new InternalNode();
        int splitIndex = M / 2;
        double parentKey = internal.keys[splitIndex];

        for (int i = splitIndex + 1; i < M; i++) {
            newInternal.keys[i - (splitIndex + 1)] = internal.keys[i];
            newInternal.children[i - (splitIndex + 1)] = internal.children[i];
            internal.keys[i] = 0;
            internal.children[i] = null;
        }
        newInternal.children[M - (splitIndex + 1)] = internal.children[M];
        internal.children[M] = null;

        newInternal.numKeys = M - (splitIndex + 1);
        internal.numKeys = splitIndex;

        InternalNode parent = new InternalNode();
        parent.keys[0] = parentKey;
        parent.children[0] = internal;
        parent.children[1] = newInternal;
        parent.numKeys = 1;

        return parent;
    }
}

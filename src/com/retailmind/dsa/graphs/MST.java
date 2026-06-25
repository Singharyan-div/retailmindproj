package com.retailmind.dsa.graphs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MST {
    private static class DisjointSet {
        int[] parent;
        int[] rank;

        DisjointSet(int n) {
            parent = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
            }
        }

        int find(int i) {
            if (parent[i] == i) {
                return i;
            }
            return parent[i] = find(parent[i]); // Path compression
        }

        boolean union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);

            if (rootI != rootJ) {
                if (rank[rootI] < rank[rootJ]) {
                    parent[rootI] = rootJ;
                } else if (rank[rootI] > rank[rootJ]) {
                    parent[rootJ] = rootI;
                } else {
                    parent[rootJ] = rootI;
                    rank[rootI]++;
                }
                return true;
            }
            return false;
        }
    }

    public static List<Graph.Edge> getKruskalMST(Graph graph) {
        List<Graph.Edge> mstEdges = new ArrayList<>();
        List<Graph.Edge> edges = new ArrayList<>(graph.getAllEdges());

        // Sort edges based on weight
        Collections.sort(edges, Comparator.comparingDouble(e -> e.weight));

        DisjointSet ds = new DisjointSet(graph.getNumVertices());

        for (Graph.Edge edge : edges) {
            if (ds.union(edge.src, edge.dest)) {
                mstEdges.add(edge);
                if (mstEdges.size() == graph.getNumVertices() - 1) {
                    break; // MST contains V-1 edges
                }
            }
        }
        return mstEdges;
    }
}

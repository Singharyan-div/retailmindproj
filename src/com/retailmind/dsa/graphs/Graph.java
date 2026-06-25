package com.retailmind.dsa.graphs;

import java.util.ArrayList;
import java.util.List;

public class Graph {
    public static class Edge {
        public int src;
        public int dest;
        public double weight;

        public Edge(int src, int dest, double weight) {
            this.src = src;
            this.dest = dest;
            this.weight = weight;
        }
    }

    private int numVertices;
    private List<List<Edge>> adjList;
    private List<Edge> allEdges;

    public Graph(int numVertices) {
        this.numVertices = numVertices;
        this.adjList = new ArrayList<>(numVertices);
        for (int i = 0; i < numVertices; i++) {
            this.adjList.add(new ArrayList<>());
        }
        this.allEdges = new ArrayList<>();
    }

    public void addEdge(int src, int dest, double weight) {
        Edge edge = new Edge(src, dest, weight);
        adjList.get(src).add(edge);
        allEdges.add(edge);
    }

    public int getNumVertices() {
        return numVertices;
    }

    public List<List<Edge>> getAdjList() {
        return adjList;
    }

    public List<Edge> getAllEdges() {
        return allEdges;
    }
}

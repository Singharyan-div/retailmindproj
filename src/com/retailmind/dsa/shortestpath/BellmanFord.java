package com.retailmind.dsa.shortestpath;

import com.retailmind.dsa.graphs.Graph;
import java.util.Arrays;

public class BellmanFord {
    public static class Result {
        public double[] dist;
        public boolean hasNegativeCycle;

        public Result(double[] dist, boolean hasNegativeCycle) {
            this.dist = dist;
            this.hasNegativeCycle = hasNegativeCycle;
        }
    }

    public static Result findShortestPaths(Graph graph, int src) {
        int n = graph.getNumVertices();
        double[] dist = new double[n];
        Arrays.fill(dist, Double.MAX_VALUE);
        dist[src] = 0;

        // Relax edges n-1 times
        for (int i = 1; i < n; i++) {
            for (Graph.Edge edge : graph.getAllEdges()) {
                int u = edge.src;
                int v = edge.dest;
                double w = edge.weight;
                if (dist[u] != Double.MAX_VALUE && dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                }
            }
        }

        // Check for negative-weight cycles
        boolean hasNegativeCycle = false;
        for (Graph.Edge edge : graph.getAllEdges()) {
            int u = edge.src;
            int v = edge.dest;
            double w = edge.weight;
            if (dist[u] != Double.MAX_VALUE && dist[u] + w < dist[v]) {
                hasNegativeCycle = true;
                break;
            }
        }

        return new Result(dist, hasNegativeCycle);
    }
}

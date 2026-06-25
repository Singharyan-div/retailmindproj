package com.retailmind.dsa.shortestpath;

import com.retailmind.dsa.graphs.Graph;
import java.util.Arrays;

public class FloydWarshall {
    public static double[][] findAllPairsShortestPaths(Graph graph) {
        int n = graph.getNumVertices();
        double[][] dist = new double[n][n];

        // Initialize distance matrix
        for (int i = 0; i < n; i++) {
            Arrays.fill(dist[i], Double.MAX_VALUE);
            dist[i][i] = 0;
        }

        for (Graph.Edge edge : graph.getAllEdges()) {
            dist[edge.src][edge.dest] = Math.min(dist[edge.src][edge.dest], edge.weight);
        }

        // Floyd-Warshall DP step
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (dist[i][k] != Double.MAX_VALUE && dist[k][j] != Double.MAX_VALUE) {
                        if (dist[i][k] + dist[k][j] < dist[i][j]) {
                            dist[i][j] = dist[i][k] + dist[k][j];
                        }
                    }
                }
            }
        }

        return dist;
    }
}

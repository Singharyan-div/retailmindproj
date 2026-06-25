package com.retailmind.dsa.graphs;

import java.util.List;

public class DFS {
    public static boolean hasCycle(Graph graph) {
        int n = graph.getNumVertices();
        boolean[] visited = new boolean[n];
        boolean[] recStack = new boolean[n];

        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                if (dfsCheckCycle(graph, i, visited, recStack)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean dfsCheckCycle(Graph graph, int u, boolean[] visited, boolean[] recStack) {
        visited[u] = true;
        recStack[u] = true;

        for (Graph.Edge edge : graph.getAdjList().get(u)) {
            int v = edge.dest;
            if (!visited[v]) {
                if (dfsCheckCycle(graph, v, visited, recStack)) {
                    return true;
                }
            } else if (recStack[v]) {
                return true; // Cycle detected
            }
        }

        recStack[u] = false;
        return false;
    }
}

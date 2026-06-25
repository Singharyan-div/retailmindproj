package com.retailmind.dsa.graphs;

import java.util.LinkedList;
import java.util.Queue;
import java.util.List;

public class BFS {
    public static boolean isConnected(Graph graph, int start, int target) {
        if (start == target) return true;

        int numVertices = graph.getNumVertices();
        boolean[] visited = new boolean[numVertices];
        Queue<Integer> queue = new LinkedList<>();

        visited[start] = true;
        queue.add(start);

        while (!queue.isEmpty()) {
            int current = queue.poll();

            if (current == target) {
                return true;
            }

            for (Graph.Edge edge : graph.getAdjList().get(current)) {
                if (!visited[edge.dest]) {
                    visited[edge.dest] = true;
                    queue.add(edge.dest);
                }
            }
        }
        return false;
    }
}

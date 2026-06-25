package com.retailmind.dsa.shortestpath;

import com.retailmind.dsa.graphs.Graph;
import java.util.*;

public class Dijkstra {
    public static class PathResult {
        public double[] dist;
        public int[] parent;

        public PathResult(double[] dist, int[] parent) {
            this.dist = dist;
            this.parent = parent;
        }

        public List<Integer> getPath(int dest) {
            List<Integer> path = new ArrayList<>();
            if (dist[dest] == Double.MAX_VALUE) return path;
            for (int at = dest; at != -1; at = parent[at]) {
                path.add(at);
            }
            Collections.reverse(path);
            return path;
        }
    }

    private static class NodePair {
        int node;
        double distance;

        NodePair(int node, double distance) {
            this.node = node;
            this.distance = distance;
        }
    }

    public static PathResult findShortestPaths(Graph graph, int src) {
        int n = graph.getNumVertices();
        double[] dist = new double[n];
        int[] parent = new int[n];
        Arrays.fill(dist, Double.MAX_VALUE);
        Arrays.fill(parent, -1);

        dist[src] = 0;
        PriorityQueue<NodePair> pq = new PriorityQueue<>(Comparator.comparingDouble(p -> p.distance));
        pq.add(new NodePair(src, 0.0));

        while (!pq.isEmpty()) {
            NodePair current = pq.poll();
            int u = current.node;

            if (current.distance > dist[u]) continue;

            for (Graph.Edge edge : graph.getAdjList().get(u)) {
                int v = edge.dest;
                double w = edge.weight;
                if (dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    parent[v] = u;
                    pq.add(new NodePair(v, dist[v]));
                }
            }
        }

        return new PathResult(dist, parent);
    }
}

package com.transformsai.nutrifitai.domain.graph;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Dijkstra's single-source shortest paths on a graph with non-negative edge weights, using a binary heap
 * (PriorityQueue) with lazy deletion: O((V + E) log V).
 */
public final class Dijkstra {
    private final List<List<double[]>> adj = new ArrayList<>(); // adj[u] = {v, w}

    public Dijkstra(int n) {
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
    }

    public int size() {
        return adj.size();
    }

    /** Adds an undirected edge; weights must be non-negative. */
    public void addEdge(int u, int v, double w) {
        if (w < 0) throw new IllegalArgumentException("Dijkstra needs non-negative weights");
        adj.get(u).add(new double[]{v, w});
        adj.get(v).add(new double[]{u, w});
    }

    /** Result of one run: distance to every vertex (infinity when unreachable) and the predecessor tree. */
    public static final class Result {
        public final double[] dist;
        public final int[] prev;

        Result(double[] dist, int[] prev) {
            this.dist = dist;
            this.prev = prev;
        }

        /** Vertices from the source to {@code target}, or empty when unreachable. */
        public List<Integer> path(int target) {
            if (Double.isInfinite(dist[target])) return Collections.emptyList();
            List<Integer> p = new ArrayList<>();
            for (int v = target; v != -1; v = prev[v]) p.add(v);
            Collections.reverse(p);
            return p;
        }
    }

    public Result run(int source) {
        int n = adj.size();
        double[] dist = new double[n];
        int[] prev = new int[n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(prev, -1);
        dist[source] = 0;
        PriorityQueue<double[]> pq = new PriorityQueue<>((x, y) -> Double.compare(x[1], y[1]));
        pq.add(new double[]{source, 0});
        while (!pq.isEmpty()) {
            double[] top = pq.poll();
            int u = (int) top[0];
            if (top[1] > dist[u]) continue; // stale entry (lazy deletion)
            for (double[] e : adj.get(u)) {
                int v = (int) e[0];
                double nd = dist[u] + e[1];
                if (nd < dist[v]) {
                    dist[v] = nd;
                    prev[v] = u;
                    pq.add(new double[]{v, nd});
                }
            }
        }
        return new Result(dist, prev);
    }
}

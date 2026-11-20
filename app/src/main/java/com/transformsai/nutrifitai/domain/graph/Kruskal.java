package com.transformsai.nutrifitai.domain.graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Kruskal's minimum spanning tree: sort all edges by weight, then take each edge that joins two different
 * components (checked with a {@link DisjointSet}). O(E log E). Stopping before the tree is complete gives
 * single-linkage clusters: the components that exist at that moment are groups of mutually close items.
 */
public final class Kruskal {
    private Kruskal() { }

    /** Undirected weighted edge. */
    public static final class Edge implements Comparable<Edge> {
        public final int a, b;
        public final double w;

        public Edge(int a, int b, double w) {
            this.a = a;
            this.b = b;
            this.w = w;
        }

        @Override
        public int compareTo(Edge o) {
            return Double.compare(w, o.w);
        }
    }

    /** Edges of a minimum spanning forest of n vertices (one tree per connected component). */
    public static List<Edge> mst(int n, List<Edge> edges) {
        List<Edge> sorted = new ArrayList<>(edges);
        Collections.sort(sorted);
        DisjointSet dsu = new DisjointSet(n);
        List<Edge> out = new ArrayList<>();
        for (Edge e : sorted) {
            if (dsu.union(e.a, e.b)) {
                out.add(e);
                if (out.size() == n - 1) break;
            }
        }
        return out;
    }

    /**
     * Runs Kruskal until {@code target}'s component has at least {@code minSize} members (or the edges run out) and
     * returns the union-find state at that point: the target's single-linkage cluster.
     */
    public static DisjointSet clusterAround(int n, List<Edge> edges, int target, int minSize) {
        List<Edge> sorted = new ArrayList<>(edges);
        Collections.sort(sorted);
        DisjointSet dsu = new DisjointSet(n);
        for (Edge e : sorted) {
            if (dsu.sizeOf(target) >= minSize) break;
            dsu.union(e.a, e.b);
        }
        return dsu;
    }
}

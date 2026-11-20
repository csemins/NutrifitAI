package com.transformsai.nutrifitai.domain.graph;

/**
 * Disjoint Set Union (union-find) with union by rank and path compression, so a sequence of m operations on n
 * elements runs in O(m α(n)), effectively constant per operation. Used by {@link Kruskal} to tell in O(1) whether an
 * edge joins two different groups, and by food clustering to read the groups that result.
 */
public final class DisjointSet {
    private final int[] parent, rank, size;
    private int groups;

    public DisjointSet(int n) {
        parent = new int[n];
        rank = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        groups = n;
    }

    /** Representative of x's set (path compression: every node on the way is pointed straight at the root). */
    public int find(int x) {
        int root = x;
        while (parent[root] != root) root = parent[root];
        while (parent[x] != root) {
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }

    /** Merges the sets of a and b; false when they were already in the same set. */
    public boolean union(int a, int b) {
        int ra = find(a), rb = find(b);
        if (ra == rb) return false;
        if (rank[ra] < rank[rb]) {
            int t = ra;
            ra = rb;
            rb = t;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
        if (rank[ra] == rank[rb]) rank[ra]++;
        groups--;
        return true;
    }

    public boolean connected(int a, int b) {
        return find(a) == find(b);
    }

    /** Number of elements in x's set. */
    public int sizeOf(int x) {
        return size[find(x)];
    }

    /** Number of separate sets. */
    public int groups() {
        return groups;
    }
}

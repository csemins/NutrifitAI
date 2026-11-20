package com.transformsai.nutrifitai.domain;

import com.transformsai.nutrifitai.data.db.entity.FoodEntity;
import com.transformsai.nutrifitai.domain.graph.DisjointSet;
import com.transformsai.nutrifitai.domain.graph.Kruskal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * "Similar foods": foods with a similar nutrition profile, found by single-linkage clustering with Kruskal's
 * algorithm and a Disjoint Set. Each food becomes a point (share of energy from protein, carbs and fat, energy
 * density and fibre per 100 g); every pair is an edge weighted by their distance. Kruskal merges the closest pairs
 * first, and the group that contains the chosen food, once it has a few members, is its cluster of similar foods.
 * Suggestions are nutritional look-alikes for swaps, not medical advice.
 */
public final class FoodClusters {
    static final int MIN_CLUSTER = 5, MAX_SHOWN = 6;

    private FoodClusters() { }

    static double[] features(FoodEntity f) {
        double p = Math.max(0, f.protein100) * 4, c = Math.max(0, f.carbs100) * 4, fat = Math.max(0, f.fat100) * 9;
        double e = Math.max(p + c + fat, 1e-6);
        double fibre = f.fibre100 == null ? 0 : Math.min(f.fibre100 / 10.0, 1.0);
        return new double[]{p / e, c / e, fat / e, Math.min(f.kcal100 / 400.0, 1.5) * 0.6, fibre * 0.3};
    }

    static double distance(double[] x, double[] y) {
        double s = 0;
        for (int i = 0; i < x.length; i++) s += (x[i] - y[i]) * (x[i] - y[i]);
        return Math.sqrt(s);
    }

    /** Up to MAX_SHOWN foods from {@code pool} in the same nutrition cluster as {@code target}, closest first. */
    public static List<FoodEntity> similar(FoodEntity target, List<FoodEntity> pool) {
        List<FoodEntity> foods = new ArrayList<>();
        foods.add(target);
        for (FoodEntity f : pool) {
            if (!f.id.equals(target.id) && f.kcal100 > 0) foods.add(f);
        }
        int n = foods.size();
        if (n < 2) return new ArrayList<>();
        double[][] v = new double[n][];
        for (int i = 0; i < n; i++) v[i] = features(foods.get(i));
        List<Kruskal.Edge> edges = new ArrayList<>(n * (n - 1) / 2);
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) edges.add(new Kruskal.Edge(i, j, distance(v[i], v[j])));
        }
        DisjointSet dsu = Kruskal.clusterAround(n, edges, 0, Math.min(MIN_CLUSTER, n));
        List<Integer> members = new ArrayList<>();
        for (int i = 1; i < n; i++) if (dsu.connected(0, i)) members.add(i);
        members.sort(Comparator.comparingDouble(i -> distance(v[0], v[i])));
        List<FoodEntity> out = new ArrayList<>();
        for (int i : members) {
            if (out.size() == MAX_SHOWN) break;
            out.add(foods.get(i));
        }
        return out;
    }
}

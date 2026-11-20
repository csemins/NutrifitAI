package com.transformsai.nutrifitai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.transformsai.nutrifitai.data.db.entity.FoodEntity;
import com.transformsai.nutrifitai.domain.FoodClusters;
import com.transformsai.nutrifitai.domain.graph.Dijkstra;
import com.transformsai.nutrifitai.domain.graph.DisjointSet;
import com.transformsai.nutrifitai.domain.graph.Kruskal;
import com.transformsai.nutrifitai.fitness.WayBack;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GraphAlgorithmsTest {
    @Test
    public void disjointSetUnionsAndCounts() {
        DisjointSet d = new DisjointSet(6);
        assertTrue(d.union(0, 1));
        assertTrue(d.union(2, 3));
        assertTrue(d.union(1, 3));
        assertFalse(d.union(0, 2)); // already connected
        assertTrue(d.connected(0, 3));
        assertFalse(d.connected(0, 4));
        assertEquals(4, d.sizeOf(2));
        assertEquals(3, d.groups());
    }

    @Test
    public void kruskalFindsMinimumSpanningTree() {
        // 5-vertex example; the minimum spanning tree uses edges 1, 2, 4 and 5 (weight 12)
        List<Kruskal.Edge> e = Arrays.asList(new Kruskal.Edge(0, 1, 2), new Kruskal.Edge(0, 3, 6), new Kruskal.Edge(1, 2, 3),
                new Kruskal.Edge(1, 3, 8), new Kruskal.Edge(1, 4, 5), new Kruskal.Edge(2, 4, 7), new Kruskal.Edge(3, 4, 9),
                new Kruskal.Edge(0, 2, 1), new Kruskal.Edge(3, 2, 4));
        List<Kruskal.Edge> mst = Kruskal.mst(5, e);
        assertEquals(4, mst.size());
        double w = 0;
        for (Kruskal.Edge x : mst) w += x.w;
        assertEquals(1 + 2 + 4 + 5, w, 1e-9);
    }

    @Test
    public void dijkstraFindsShortestPathAndRoute() {
        Dijkstra g = new Dijkstra(5);
        g.addEdge(0, 1, 4);
        g.addEdge(0, 2, 1);
        g.addEdge(2, 1, 2);
        g.addEdge(1, 3, 1);
        g.addEdge(2, 3, 5);
        Dijkstra.Result r = g.run(0);
        assertEquals(4, r.dist[3], 1e-9);
        assertEquals(Arrays.asList(0, 2, 1, 3), r.path(3));
        assertTrue(Double.isInfinite(r.dist[4]));
        assertTrue(r.path(4).isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void dijkstraRejectsNegativeWeights() {
        new Dijkstra(2).addEdge(0, 1, -1);
    }

    @Test
    public void wayBackUsesTheShortcutWhereTheRouteCrossesItself() {
        // out 1 km east, a 500 m loop north, then back west to just next to the start: the way back is short
        List<double[]> route = new ArrayList<>();
        double lat = 23.75, lon = 90.38, dLon = 0.0000098; // about 1 m per step at this latitude
        for (int i = 0; i <= 1000; i += 5) route.add(new double[]{lat, lon + i * dLon});
        for (int i = 5; i <= 500; i += 5) route.add(new double[]{lat + i * 0.000009, lon + 1000 * dLon});
        for (int i = 5; i <= 980; i += 5) route.add(new double[]{lat + 500 * 0.000009, lon + (1000 - i) * dLon});
        for (int i = 5; i <= 490; i += 5) route.add(new double[]{lat + (500 - i) * 0.000009, lon + 20 * dLon});
        WayBack wb = WayBack.of(route);
        assertNotNull(wb);
        // finish is ~20 m from the start: the way back must be far shorter than the 2.9 km walked
        assertTrue("way back " + wb.distanceM, wb.distanceM < 60);
        assertTrue(wb.path.size() >= 2);
    }

    private static FoodEntity food(String id, double kcal, double p, double c, double f, double fibre) {
        FoodEntity e = new FoodEntity();
        e.id = id;
        e.name = id;
        e.kcal100 = kcal;
        e.protein100 = p;
        e.carbs100 = c;
        e.fat100 = f;
        e.fibre100 = fibre;
        return e;
    }

    @Test
    public void similarFoodsGroupsLookAlikes() {
        List<FoodEntity> pool = Arrays.asList(
                food("brown rice", 112, 2.6, 23, 0.9, 1.8), food("polao", 160, 3, 28, 4, 0.6),
                food("roti", 260, 9, 50, 3, 6), food("khichuri", 140, 5, 22, 3.5, 2),
                food("chicken curry", 170, 18, 4, 9, 0.5), food("fish curry", 140, 17, 3, 7, 0.3),
                food("egg", 155, 13, 1, 11, 0), food("ghee", 900, 0, 0, 100, 0), food("mustard oil", 884, 0, 0, 100, 0));
        List<FoodEntity> sim = FoodClusters.similar(food("white rice", 130, 2.7, 28, 0.3, 0.4), pool);
        List<String> names = new ArrayList<>();
        for (FoodEntity f : sim) names.add(f.name);
        assertTrue(names.toString(), names.contains("brown rice"));
        assertFalse(names.toString(), names.contains("ghee"));
        assertFalse(names.toString(), names.contains("mustard oil"));
        assertTrue(FoodClusters.similar(food("ghee2", 890, 0, 0, 99, 0), pool).get(0).name.matches("ghee|mustard oil"));
    }
}

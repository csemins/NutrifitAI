package com.transformsai.nutrifitai.fitness;

import com.transformsai.nutrifitai.domain.graph.Dijkstra;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Shortest way back to the start of a walk along paths the user actually walked. The recorded route becomes a
 * graph: GPS points (thinned to about every 10 m) are vertices, consecutive points are joined by the distance walked
 * between them, and points from different parts of the walk that lie within {@link #JOIN_M} of each other (where the
 * route crossed or came back near itself) are joined too. Dijkstra from the finish then gives the shortest walked
 * path to the start, which is usually much shorter than retracing the whole walk on loops and figure-eights.
 * Weights are metres, so they are never negative.
 */
public final class WayBack {
    static final double STEP_M = 10, JOIN_M = 25;
    static final int MAX_POINTS = 600;

    public final double distanceM;
    public final List<double[]> path; // lat, lon from finish back to start

    private WayBack(double distanceM, List<double[]> path) {
        this.distanceM = distanceM;
        this.path = path;
    }

    /** Null when the route is too short to need one. */
    public static WayBack of(List<double[]> route) {
        List<double[]> pts = thin(route);
        int n = pts.size();
        if (n < 3) return null;
        Dijkstra g = new Dijkstra(n);
        for (int i = 1; i < n; i++) g.addEdge(i - 1, i, dist(pts.get(i - 1), pts.get(i)));
        for (int i = 0; i < n; i++) {
            for (int j = i + 2; j < n; j++) {
                double d = dist(pts.get(i), pts.get(j));
                if (d <= JOIN_M) g.addEdge(i, j, d);
            }
        }
        Dijkstra.Result r = g.run(n - 1);
        List<double[]> path = new ArrayList<>();
        for (int v : r.path(0)) path.add(pts.get(v));
        return new WayBack(r.dist[0], Collections.unmodifiableList(path));
    }

    /** Keeps a point about every STEP_M metres (always the first and last), at most MAX_POINTS. */
    static List<double[]> thin(List<double[]> route) {
        List<double[]> out = new ArrayList<>();
        if (route.isEmpty()) return out;
        double step = STEP_M;
        double total = 0;
        for (int i = 1; i < route.size(); i++) total += dist(route.get(i - 1), route.get(i));
        if (total / step > MAX_POINTS) step = total / MAX_POINTS;
        out.add(route.get(0));
        double since = 0;
        for (int i = 1; i < route.size() - 1; i++) {
            since += dist(route.get(i - 1), route.get(i));
            if (since >= step) {
                out.add(route.get(i));
                since = 0;
            }
        }
        if (route.size() > 1) out.add(route.get(route.size() - 1));
        return out;
    }

    private static double dist(double[] a, double[] b) {
        return RouteTracker.distance(a[0], a[1], b[0], b[1]);
    }
}

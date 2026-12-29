package com.smartroute.algo;

import com.smartroute.model.Edge;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.function.ToDoubleFunction;

/** Algoritma Dijkstra (priority queue). Bobot sisi ditentukan oleh fungsi {@code weight}. */
public final class Dijkstra {

    private Dijkstra() {}

    /** @return urutan id simpul dari src ke dst, atau null jika tidak terhubung. */
    public static List<Integer> shortestPath(Graph g, int src, int dst, ToDoubleFunction<Edge> weight) {
        Map<Integer, Double> dist = new HashMap<>();
        Map<Integer, Integer> prev = new HashMap<>();
        PriorityQueue<double[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[0]));

        dist.put(src, 0.0);
        pq.add(new double[] { 0.0, src });

        while (!pq.isEmpty()) {
            double[] cur = pq.poll();
            int u = (int) cur[1];
            if (cur[0] > dist.getOrDefault(u, Double.MAX_VALUE)) continue; // entri usang
            if (u == dst) break;
            for (Edge e : g.neighbors(u)) {
                double nd = cur[0] + weight.applyAsDouble(e);
                if (nd < dist.getOrDefault(e.to(), Double.MAX_VALUE)) {
                    dist.put(e.to(), nd);
                    prev.put(e.to(), u);
                    pq.add(new double[] { nd, e.to() });
                }
            }
        }

        if (!dist.containsKey(dst)) return null;
        LinkedList<Integer> path = new LinkedList<>();
        for (Integer at = dst; at != null; at = prev.get(at)) path.addFirst(at);
        return path;
    }
}

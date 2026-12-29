package com.smartroute.algo;

import com.smartroute.model.Edge;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Graf tak berarah berbobot (adjacency list). Simpul = id lokasi. */
public class Graph {
    private final Map<Integer, List<Edge>> adj = new LinkedHashMap<>();

    public void addNode(int id) {
        adj.computeIfAbsent(id, k -> new ArrayList<>());
    }

    public void addEdge(Edge e) {
        adj.computeIfAbsent(e.from(), k -> new ArrayList<>()).add(e);
        adj.computeIfAbsent(e.to(), k -> new ArrayList<>()).add(e.reverse());
    }

    public List<Edge> neighbors(int id) {
        return adj.getOrDefault(id, List.of());
    }

    public Set<Integer> nodes() {
        return adj.keySet();
    }

    public Edge edge(int a, int b) {
        for (Edge e : neighbors(a)) {
            if (e.to() == b) return e;
        }
        return null;
    }
}

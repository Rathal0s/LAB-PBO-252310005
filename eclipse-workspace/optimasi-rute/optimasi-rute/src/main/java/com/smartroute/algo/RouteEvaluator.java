package com.smartroute.algo;

import com.smartroute.model.Edge;
import com.smartroute.model.RouteResult;
import com.smartroute.model.Vehicle;

import java.util.List;
import java.util.function.ToDoubleFunction;

/** Menghitung total jarak, waktu, dan biaya sebuah rute untuk kendaraan tertentu. */
public final class RouteEvaluator {

    private RouteEvaluator() {}

    /** Biaya ruas = jarak x biaya/km + (waktu/60) x biaya/jam. */
    public static ToDoubleFunction<Edge> biaya(Vehicle v) {
        return e -> e.jarakKm() * v.biayaPerKm() + e.waktuMenit() / 60.0 * v.biayaPerJam();
    }

    public static RouteResult evaluate(Graph g, List<Integer> path, Vehicle v, String kriteria) {
        ToDoubleFunction<Edge> cost = biaya(v);
        double jarak = 0, waktu = 0, biaya = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            Edge e = g.edge(path.get(i), path.get(i + 1));
            jarak += e.jarakKm();
            waktu += e.waktuMenit();
            biaya += cost.applyAsDouble(e);
        }
        return new RouteResult(kriteria, List.copyOf(path), jarak, waktu, biaya);
    }
}

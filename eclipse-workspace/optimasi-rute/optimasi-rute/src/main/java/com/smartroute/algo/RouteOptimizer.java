package com.smartroute.algo;

import com.smartroute.model.Edge;
import com.smartroute.model.RouteResult;
import com.smartroute.model.Vehicle;

import java.util.List;

/**
 * Orkestrasi optimasi: tiga rute Dijkstra (terdekat, tercepat, termurah)
 * + satu rute hasil Tabu Search berdasarkan parameter pengguna.
 */
public class RouteOptimizer {

    /** @return [terdekat, tercepat, termurah, tabu_search] */
    public List<RouteResult> optimize(Graph g, Vehicle v, int src, int dst, TabuSearch.Params p)
            throws NoRouteException {

        List<Integer> pJarak = Dijkstra.shortestPath(g, src, dst, Edge::jarakKm);
        if (pJarak == null) {
            throw new NoRouteException("Tidak ada rute yang menghubungkan kedua lokasi.");
        }
        List<Integer> pWaktu = Dijkstra.shortestPath(g, src, dst, Edge::waktuMenit);
        List<Integer> pBiaya = Dijkstra.shortestPath(g, src, dst, RouteEvaluator.biaya(v));

        RouteResult terdekat = RouteEvaluator.evaluate(g, pJarak, v, "terdekat");
        RouteResult tercepat = RouteEvaluator.evaluate(g, pWaktu, v, "tercepat");
        RouteResult termurah = RouteEvaluator.evaluate(g, pBiaya, v, "termurah");

        TabuSearch ts = new TabuSearch(g, v, p,
                terdekat.jarakKm(), tercepat.waktuMenit(), termurah.biaya());
        List<Integer> pTabu = ts.solve(src, dst);
        RouteResult tabu = RouteEvaluator.evaluate(g, pTabu, v, "tabu_search");

        return List.of(terdekat, tercepat, termurah, tabu);
    }
}

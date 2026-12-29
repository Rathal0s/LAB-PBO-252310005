package com.smartroute.algo;

import com.smartroute.model.Edge;
import com.smartroute.model.RouteResult;
import com.smartroute.model.Vehicle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToDoubleFunction;

/**
 * Tabu Search untuk optimasi rute multi-kriteria dengan batas waktu.
 *
 * Solusi   : rute (urutan simpul) dari asal ke tujuan.
 * Objektif : F = wJ*jarak/refJ + wW*waktu/refW + wB*biaya/refB + penalti jika waktu > batas.
 * Awal     : hasil Dijkstra dengan bobot gabungan (optimal untuk F tanpa batas waktu).
 * Tetangga : (1) ganti sub-rute i..j dengan jalur Dijkstra berbobot jarak/waktu/biaya/gabungan,
 *            (2) sisipkan simpul perantara (detour) pada ruas berurutan.
 * Tabu     : move yang baru dipakai dilarang selama {@code tabuTenure} iterasi,
 *            kecuali memenuhi aspirasi (lebih baik dari solusi terbaik).
 */
public class TabuSearch {

    public record Params(double wJarak, double wWaktu, double wBiaya,
                         double batasWaktuMenit, int maxIterasi, int tabuTenure, int maxTanpaPerbaikan) {
        public static Params defaults() {
            return new Params(1, 1, 1, 0, 60, 7, 15);
        }
    }

    private static final double PENALTY = 100.0;
    private static final int COMBINED = 3;

    private record Key(int a, int b, int m) {}

    private record Move(List<Integer> path, String key, double f) {}

    private final Graph g;
    private final Vehicle v;
    private final Params p;
    private final double refJ, refW, refB;
    private final List<ToDoubleFunction<Edge>> weighers = new ArrayList<>();
    private final Map<Key, List<Integer>> cache = new HashMap<>();

    public TabuSearch(Graph g, Vehicle v, Params p, double refJ, double refW, double refB) {
        this.g = g;
        this.v = v;
        this.p = p;
        this.refJ = refJ;
        this.refW = refW;
        this.refB = refB;

        ToDoubleFunction<Edge> bw = RouteEvaluator.biaya(v);
        final double wj = p.wJarak(), ww = p.wWaktu(), wb = p.wBiaya();
        weighers.add(Edge::jarakKm);       // 0 : terdekat
        weighers.add(Edge::waktuMenit);    // 1 : tercepat
        weighers.add(bw);                  // 2 : termurah
        weighers.add(e -> wj * e.jarakKm() / refJ + ww * e.waktuMenit() / refW + wb * bw.applyAsDouble(e) / refB); // 3
    }

    public List<Integer> solve(int src, int dst) {
        List<Integer> current = sp(src, dst, COMBINED);
        List<Integer> best = current;
        double bestF = f(current);

        Deque<String> tabuQueue = new ArrayDeque<>();
        Set<String> tabuSet = new HashSet<>();
        int noImprove = 0;

        for (int it = 0; it < p.maxIterasi(); it++) {
            Move chosen = null;
            for (Move m : neighbors(current)) {
                boolean tabu = tabuSet.contains(m.key());
                if (tabu && m.f() >= bestF - 1e-9) continue; // aspirasi: boleh jika lebih baik dari best
                if (chosen == null || m.f() < chosen.f()) chosen = m;
            }
            if (chosen == null) break;

            current = chosen.path();
            tabuQueue.addLast(chosen.key());
            tabuSet.add(chosen.key());
            if (tabuQueue.size() > p.tabuTenure()) tabuSet.remove(tabuQueue.pollFirst());

            if (chosen.f() < bestF - 1e-9) {
                best = current;
                bestF = chosen.f();
                noImprove = 0;
            } else if (++noImprove >= p.maxTanpaPerbaikan()) {
                break;
            }
        }
        return best;
    }

    // ---------- fungsi objektif ----------

    private double f(List<Integer> path) {
        RouteResult r = RouteEvaluator.evaluate(g, path, v, "tabu_search");
        double f = p.wJarak() * r.jarakKm() / refJ
                 + p.wWaktu() * r.waktuMenit() / refW
                 + p.wBiaya() * r.biaya() / refB;
        double batas = p.batasWaktuMenit();
        if (batas > 0 && r.waktuMenit() > batas) {
            f += PENALTY * (r.waktuMenit() - batas) / batas;
        }
        return f;
    }

    // ---------- neighborhood ----------

    private List<Move> neighbors(List<Integer> cur) {
        List<Move> res = new ArrayList<>();
        Set<List<Integer>> seen = new HashSet<>();
        seen.add(cur);
        int len = cur.size();

        // (1) ganti sub-rute cur[i..j] dengan jalur Dijkstra berbobot lain
        for (int i = 0; i < len - 1; i++) {
            for (int j = i + 1; j < len; j++) {
                for (int m = 0; m < weighers.size(); m++) {
                    List<Integer> seg = sp(cur.get(i), cur.get(j), m);
                    if (seg == null) continue;
                    List<Integer> np = new ArrayList<>(cur.subList(0, i));
                    np.addAll(seg);
                    np.addAll(cur.subList(j + 1, len));
                    addMove(res, seen, removeLoops(np), "seg:" + cur.get(i) + ">" + cur.get(j) + "#" + m);
                }
            }
        }

        // (2) sisipkan simpul perantara pada ruas cur[i] -> cur[i+1]
        for (int i = 0; i < len - 1; i++) {
            for (int via : g.nodes()) {
                if (cur.contains(via)) continue;
                for (int m = 0; m < weighers.size(); m++) {
                    List<Integer> a = sp(cur.get(i), via, m);
                    List<Integer> b = sp(via, cur.get(i + 1), m);
                    if (a == null || b == null) continue;
                    List<Integer> np = new ArrayList<>(cur.subList(0, i));
                    np.addAll(a);
                    np.addAll(b.subList(1, b.size()));
                    np.addAll(cur.subList(i + 2, len));
                    addMove(res, seen, removeLoops(np), "via:" + via);
                }
            }
        }
        return res;
    }

    private void addMove(List<Move> res, Set<List<Integer>> seen, List<Integer> path, String key) {
        if (!seen.add(path)) return;
        res.add(new Move(path, key, f(path)));
    }

    private List<Integer> sp(int a, int b, int m) {
        if (a == b) return List.of(a);
        return cache.computeIfAbsent(new Key(a, b, m),
                k -> Dijkstra.shortestPath(g, a, b, weighers.get(m)));
    }

    /** Hapus siklus: jika sebuah simpul muncul lagi, potong kembali ke kemunculan pertamanya. */
    static List<Integer> removeLoops(List<Integer> path) {
        List<Integer> r = new ArrayList<>();
        for (int n : path) {
            int idx = r.indexOf(n);
            if (idx >= 0) {
                r.subList(idx + 1, r.size()).clear();
            } else {
                r.add(n);
            }
        }
        return r;
    }
}

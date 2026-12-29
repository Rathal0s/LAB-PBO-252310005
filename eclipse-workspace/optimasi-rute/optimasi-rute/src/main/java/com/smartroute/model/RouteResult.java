package com.smartroute.model;

import java.util.List;

/** Satu rute hasil optimasi (urutan id lokasi + total jarak, waktu, biaya). */
public record RouteResult(String kriteria, List<Integer> path,
                          double jarakKm, double waktuMenit, double biaya) {}

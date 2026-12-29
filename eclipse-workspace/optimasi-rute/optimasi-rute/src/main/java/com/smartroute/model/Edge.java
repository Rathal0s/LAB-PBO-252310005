package com.smartroute.model;

/** Ruas jalan antar dua lokasi (dua arah). */
public record Edge(int from, int to, double jarakKm, double waktuMenit) {
    public Edge reverse() {
        return new Edge(to, from, jarakKm, waktuMenit);
    }
}

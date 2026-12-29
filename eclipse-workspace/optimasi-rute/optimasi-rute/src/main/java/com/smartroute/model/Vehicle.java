package com.smartroute.model;

public record Vehicle(long id, String jenis, double biayaPerKm, double biayaPerJam) {
    @Override
    public String toString() {
        return jenis;
    }
}

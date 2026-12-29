package com.smartroute.model;

public record Location(int id, String nama, double latitude, double longitude) {
    @Override
    public String toString() {
        return nama;
    }
}

package com.smartroute.dao;

import com.smartroute.config.Database;
import com.smartroute.model.Edge;
import com.smartroute.model.Location;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Data lokasi (simpul graf) dan ruas jalan (sisi graf). */
public class LocationDAO {

    public List<Location> findAll() throws SQLException {
        String sql = "SELECT id_lokasi, nama_lokasi, (koordinat).latitude, (koordinat).longitude "
                   + "FROM locations ORDER BY id_lokasi";
        List<Location> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Location(rs.getInt(1), rs.getString(2), rs.getDouble(3), rs.getDouble(4)));
            }
        }
        return list;
    }

    public List<Edge> findAllEdges() throws SQLException {
        String sql = "SELECT id_lokasi_a, id_lokasi_b, jarak_km, waktu_menit FROM road_edges";
        List<Edge> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Edge(rs.getInt(1), rs.getInt(2), rs.getDouble(3), rs.getDouble(4)));
            }
        }
        return list;
    }
}

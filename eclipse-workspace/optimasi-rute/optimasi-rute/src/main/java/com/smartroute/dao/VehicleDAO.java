package com.smartroute.dao;

import com.smartroute.config.Database;
import com.smartroute.model.Vehicle;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** CRUD kendaraan. Kolom tarif bertipe composite (tarif_kendaraan). */
public class VehicleDAO {

    private static final String TARIF = "ROW(CAST(? AS NUMERIC), CAST(? AS NUMERIC))::tarif_kendaraan";

    public List<Vehicle> findAll() throws SQLException {
        String sql = "SELECT id_kendaraan, jenis_kendaraan, (tarif).biaya_per_km, (tarif).biaya_per_jam "
                   + "FROM vehicles ORDER BY id_kendaraan";
        List<Vehicle> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Vehicle(rs.getLong(1), rs.getString(2), rs.getDouble(3), rs.getDouble(4)));
            }
        }
        return list;
    }

    public void insert(Vehicle v) throws SQLException {
        String sql = "INSERT INTO vehicles (jenis_kendaraan, tarif) VALUES (?, " + TARIF + ")";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, v.jenis());
            ps.setBigDecimal(2, BigDecimal.valueOf(v.biayaPerKm()));
            ps.setBigDecimal(3, BigDecimal.valueOf(v.biayaPerJam()));
            ps.executeUpdate();
        }
    }

    public void update(Vehicle v) throws SQLException {
        String sql = "UPDATE vehicles SET jenis_kendaraan = ?, tarif = " + TARIF + " WHERE id_kendaraan = ?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, v.jenis());
            ps.setBigDecimal(2, BigDecimal.valueOf(v.biayaPerKm()));
            ps.setBigDecimal(3, BigDecimal.valueOf(v.biayaPerJam()));
            ps.setLong(4, v.id());
            ps.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM vehicles WHERE id_kendaraan = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }
}

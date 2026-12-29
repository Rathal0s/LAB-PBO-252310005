package com.smartroute.dao;

import com.smartroute.config.Database;
import com.smartroute.model.Location;
import com.smartroute.model.RouteResult;
import com.smartroute.model.User;
import com.smartroute.model.Vehicle;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Menyimpan hasil optimasi (optimizations, routes, optimization_results, optimization_history). */
public class OptimizationDAO {

    private static final String INSERT_OPT =
            "INSERT INTO optimizations (id_user, id_kendaraan, id_lokasi_asal, id_lokasi_tujuan, biaya_waktu) "
          + "VALUES (?, ?, ?, ?, ?) RETURNING id_optimization";

    /** Simpan satu sesi optimasi dalam satu transaksi. {@code chosen} = rute yang dicatat sebagai hasil. */
    public long save(User user, Vehicle v, Location asal, Location tujuan,
                     List<RouteResult> routes, RouteResult chosen) throws SQLException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                long idOpt = insertOptimization(c, user, v, asal, tujuan,
                        chosen.waktuMenit() / 60.0 * v.biayaPerJam());

                long chosenRoute = -1;
                String sqlRoute = "INSERT INTO routes (id_optimization, kriteria, jarak_km, waktu_menit, total_biaya, jalur) "
                                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id_route";
                for (RouteResult r : routes) {
                    try (PreparedStatement ps = c.prepareStatement(sqlRoute)) {
                        ps.setLong(1, idOpt);
                        ps.setString(2, r.kriteria());
                        ps.setBigDecimal(3, BigDecimal.valueOf(r.jarakKm()));
                        ps.setInt(4, (int) Math.round(r.waktuMenit()));
                        ps.setBigDecimal(5, BigDecimal.valueOf(r.biaya()));
                        ps.setString(6, r.path().stream().map(String::valueOf).collect(Collectors.joining(">")));
                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();
                            if (r == chosen) chosenRoute = rs.getLong(1);
                        }
                    }
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO optimization_results (id_optimization, id_route, total_jarak, total_waktu, total_biaya) "
                      + "VALUES (?, ?, ?, ?, ?)")) {
                    ps.setLong(1, idOpt);
                    ps.setLong(2, chosenRoute);
                    ps.setBigDecimal(3, BigDecimal.valueOf(chosen.jarakKm()));
                    ps.setInt(4, (int) Math.round(chosen.waktuMenit()));
                    ps.setBigDecimal(5, BigDecimal.valueOf(chosen.biaya()));
                    ps.executeUpdate();
                }
                insertHistory(c, idOpt, "selesai");
                c.commit();
                return idOpt;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Catat percobaan optimasi yang gagal (mis. rute tidak ditemukan). */
    public void saveFailed(User user, Vehicle v, Location asal, Location tujuan) throws SQLException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                long idOpt = insertOptimization(c, user, v, asal, tujuan, 0);
                insertHistory(c, idOpt, "gagal");
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private long insertOptimization(Connection c, User user, Vehicle v, Location asal, Location tujuan,
                                    double biayaWaktu) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(INSERT_OPT)) {
            ps.setLong(1, user.id());
            ps.setLong(2, v.id());
            ps.setInt(3, asal.id());
            ps.setInt(4, tujuan.id());
            ps.setBigDecimal(5, BigDecimal.valueOf(biayaWaktu));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private void insertHistory(Connection c, long idOpt, String status) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO optimization_history (id_optimization, status) VALUES (?, ?)")) {
            ps.setLong(1, idOpt);
            ps.setString(2, status);
            ps.executeUpdate();
        }
    }

    /** Baris riwayat: [tanggal, kendaraan, asal, tujuan, jarak(km), waktu(menit), biaya, status]. */
    public List<Object[]> findHistory(long userId) throws SQLException {
        String sql = "SELECT h.tanggal, v.jenis_kendaraan, la.nama_lokasi, lt.nama_lokasi, "
                   + "       r.total_jarak, r.total_waktu, r.total_biaya, h.status "
                   + "FROM optimization_history h "
                   + "JOIN optimizations o ON o.id_optimization = h.id_optimization "
                   + "JOIN vehicles v ON v.id_kendaraan = o.id_kendaraan "
                   + "JOIN locations la ON la.id_lokasi = o.id_lokasi_asal "
                   + "JOIN locations lt ON lt.id_lokasi = o.id_lokasi_tujuan "
                   + "LEFT JOIN optimization_results r ON r.id_optimization = o.id_optimization "
                   + "WHERE o.id_user = ? ORDER BY h.tanggal DESC, h.id_riwayat DESC";
        List<Object[]> rows = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp(1);
                    BigDecimal jarak = rs.getBigDecimal(5);
                    BigDecimal biaya = rs.getBigDecimal(7);
                    int waktu = rs.getInt(6);
                    boolean noResult = rs.wasNull();
                    rows.add(new Object[] { ts, rs.getString(2), rs.getString(3), rs.getString(4),
                            jarak, noResult ? null : waktu, biaya, rs.getString(8) });
                }
            }
        }
        return rows;
    }
}

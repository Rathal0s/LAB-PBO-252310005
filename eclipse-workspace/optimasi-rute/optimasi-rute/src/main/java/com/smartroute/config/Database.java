package com.smartroute.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/** Koneksi JDBC ke PostgreSQL + inisialisasi skema otomatis. */
public final class Database {

    private static final Properties PROPS = load();

    private Database() {}

    private static Properties load() {
        Properties p = new Properties();
        File external = new File("db.properties");
        try (InputStream in = external.exists()
                ? new FileInputStream(external)
                : Database.class.getResourceAsStream("/db.properties")) {
            if (in != null) p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca db.properties", e);
        }
        return p;
    }

    private static String url() {
        return PROPS.getProperty("db.url", "jdbc:postgresql://localhost:5433/smartroute");
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url(),
                PROPS.getProperty("db.user", "postgres"),
                PROPS.getProperty("db.password", ""));
    }

    /** Buat database (jika belum ada) lalu jalankan schema.sql. */
    public static void init() throws SQLException, IOException {
        try (Connection c = getConnection()) {
            runSchema(c);
        } catch (SQLException e) {
            if (!"3D000".equals(e.getSQLState())) throw e; // 3D000 = database tidak ada
            createDatabase();
            try (Connection c = getConnection()) {
                runSchema(c);
            }
        }
    }

    private static void createDatabase() throws SQLException {
        String u = url();
        int slash = u.lastIndexOf('/');
        int q = u.indexOf('?', slash);
        String name = q < 0 ? u.substring(slash + 1) : u.substring(slash + 1, q);
        String suffix = q < 0 ? "" : u.substring(q);
        String adminUrl = u.substring(0, slash + 1) + "postgres" + suffix;
        try (Connection c = DriverManager.getConnection(adminUrl,
                PROPS.getProperty("db.user", "postgres"),
                PROPS.getProperty("db.password", ""));
             Statement st = c.createStatement()) {
            st.execute("CREATE DATABASE \"" + name.replace("\"", "") + "\"");
        }
    }

    private static void runSchema(Connection c) throws SQLException, IOException {
        try (InputStream in = Database.class.getResourceAsStream("/schema.sql")) {
            if (in == null) throw new IOException("schema.sql tidak ditemukan di resources");
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            try (Statement st = c.createStatement()) {
                st.execute(sql);
            }
        }
    }
}

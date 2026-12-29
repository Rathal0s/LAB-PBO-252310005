package com.smartroute.dao;

import com.smartroute.config.Database;
import com.smartroute.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UserDAO {

    public record Row(User user, String passwordHash) {}

    public Row findByUsername(String username) throws SQLException {
        String sql = "SELECT id_user, nama, username, password_hash FROM users WHERE username = ?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Row(new User(rs.getLong(1), rs.getString(2), rs.getString(3)), rs.getString(4));
            }
        }
    }

    public void insert(String nama, String username, String passwordHash) throws SQLException {
        String sql = "INSERT INTO users (nama, username, password_hash) VALUES (?, ?, ?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, username);
            ps.setString(3, passwordHash);
            ps.executeUpdate();
        }
    }

    public int count() throws SQLException {
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}

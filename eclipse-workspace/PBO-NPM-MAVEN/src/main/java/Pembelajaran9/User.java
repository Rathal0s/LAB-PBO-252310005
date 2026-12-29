package Pembelajaran9;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Model user, disimpan di table students. */
public class User {
    private final String fullname, email, phone, gender, citizenship, npm;

    public User(String fullname, String email, String phone, String gender,
                String citizenship, String npm) {
        this.fullname = fullname;
        this.email = email;
        this.phone = phone;
        this.gender = gender;
        this.citizenship = citizenship;
        this.npm = npm;
    }

    public String getFullname() { return fullname; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getGender() { return gender; }
    public String getCitizenship() { return citizenship; }
    public String getNpm() { return npm; }

    /** Login: email + npm (sebagai password). */
    public static User find(String email, String npm) throws SQLException {
        String sql = "SELECT fullname, email, phone, gender, citizenship, npm "
                   + "FROM students WHERE LOWER(email) = LOWER(?) AND npm = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, npm);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getString("fullname"), rs.getString("email"),
                            rs.getString("phone"), rs.getString("gender"),
                            rs.getString("citizenship"), rs.getString("npm"));
                }
            }
        }
        return null;
    }

    /** Register: insert ke table students. */
    public void save() throws SQLException {
        String sql = "INSERT INTO students (npm, fullname, email, phone, gender, citizenship) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, npm);
            ps.setString(2, fullname);
            ps.setString(3, email);
            ps.setString(4, phone);
            ps.setString(5, gender);
            ps.setString(6, citizenship);
            ps.executeUpdate();
        }
    }
}

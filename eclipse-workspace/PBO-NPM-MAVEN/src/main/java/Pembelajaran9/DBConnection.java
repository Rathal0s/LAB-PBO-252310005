package Pembelajaran9;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String HOST = "localhost";
    private static final String PORT = "5433";
    private static final String DB_NAME = "praktikum_pbo"; // or "postgres", see below
    private static final String USER = "postgres";
    private static final String PASSWORD = "password123";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DB_NAME,
                USER, PASSWORD);
    }
}
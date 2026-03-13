package com.campusconnect.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection — JDBC connection factory.
 *
 * Design pattern: Singleton utility class.
 * All servlets call DBConnection.getConnection() to obtain
 * a live JDBC connection to PostgreSQL.
 *
 * In production, replace with a connection pool (HikariCP).
 */
public class DBConnection {

    // ── PostgreSQL connection settings ──────────────────────────
    private static final String DRIVER = "org.postgresql.Driver";
    private static final String URL    = "jdbc:postgresql://localhost:5432/campusconnect";
    private static final String USER   = "postgres";
    private static final String PASS   = "root"; // set via env var in prod
    // ────────────────────────────────────────────────────────────

    // Load driver once when class is initialised
    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                    "PostgreSQL JDBC driver not found on classpath: " + e.getMessage());
        }
    }

    /**
     * Returns a new JDBC connection.
     * Caller is responsible for closing it (use try-with-resources).
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Prevent instantiation — utility class only
    private DBConnection() {}
}

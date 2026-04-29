package com.seating.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centralised JDBC connection factory.
 *
 * Update URL / USER / PASSWORD to match your local MySQL setup.
 * The MySQL connector JAR (mysql-connector-j-8.x.x.jar) must be on the classpath.
 */
public class DBConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/seating_db?useSSL=false&serverTimezone=UTC";
    private static final String USER     = "root";
    private static final String PASSWORD = "root";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found. Add mysql-connector-j to classpath.", e);
        }
    }

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

package com.productdesk.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Single place for the JDBC connection settings. Change USER / PASSWORD to yours. */
public class DBConnection {
    private static final String URL =
            "jdbc:mysql://localhost:3306/return_desk?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "your_password";

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

package com.oleholehpos.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String HOST = EnvConfig.getRequired("DB_HOST");
    private static final String PORT = EnvConfig.getRequired("DB_PORT");
    private static final String NAME = EnvConfig.getRequired("DB_NAME");
    private static final String USER = EnvConfig.getRequired("DB_USER");
    private static final String PASS = EnvConfig.getRequired("DB_PASS");

    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + NAME + "?useSSL=false&serverTimezone=Asia/Jakarta";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
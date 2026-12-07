package com.student.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

public class DatabaseConnection {
    private static HikariDataSource dataSource;

    private DatabaseConnection() {
    }

    // synchronized: tránh nhiều luồng cùng khởi tạo pool đồng thời
    public static synchronized void initialize() {
        if (dataSource == null) {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:mysql://localhost:3307/student_management");
            config.setUsername("student_app");
            config.setPassword(System.getenv("MYSQL_PASSWORD"));
            config.setMaximumPoolSize(10);
            dataSource  = new HikariDataSource(config);
        }

    }

    public static DataSource getDataSource() {
        if (dataSource == null) {
            throw new IllegalStateException("Chua khoi tao pool !");
        }
        return dataSource;
    }

    public static void close() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
        }
    }
}

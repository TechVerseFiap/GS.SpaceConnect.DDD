package com.spacemining.infrastructure.database;

import com.spacemining.domain.exception.DomainException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnectionFactory {
    private final String url;
    private final String username;
    private final String password;

    public DatabaseConnectionFactory() {
        this(
                System.getProperty("space.mining.db.url", "jdbc:h2:./data/space_mining_db"),
                System.getProperty("space.mining.db.user", "sa"),
                System.getProperty("space.mining.db.password", ""));
    }

    public DatabaseConnectionFactory(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
        loadDriver();
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    public String getUrl() {
        return url;
    }

    private void loadDriver() {
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException exception) {
            throw new DomainException("H2 JDBC driver was not found.", exception);
        }
    }
}

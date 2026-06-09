package com.spacemining.infrastructure.persistence.jdbc;

import com.spacemining.domain.exception.DomainException;
import com.spacemining.infrastructure.database.DatabaseConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

abstract class JdbcRepositorySupport {
    protected final DatabaseConnectionFactory connectionFactory;

    protected JdbcRepositorySupport(DatabaseConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    protected int execute(String sql, StatementBinder binder) {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            return statement.executeUpdate();
        } catch (SQLException exception) {
            throw persistenceFailure(exception);
        }
    }

    protected <T> List<T> query(String sql, StatementBinder binder, RowMapper<T> mapper) {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<T> results = new ArrayList<>();
                while (resultSet.next()) {
                    results.add(mapper.map(resultSet));
                }
                return results;
            }
        } catch (SQLException exception) {
            throw persistenceFailure(exception);
        }
    }

    protected <T> Optional<T> queryOne(String sql, StatementBinder binder, RowMapper<T> mapper) {
        return query(sql, binder, mapper).stream().findFirst();
    }

    protected DomainException persistenceFailure(SQLException exception) {
        return new DomainException("Database operation failed: " + exception.getMessage(), exception);
    }

    @FunctionalInterface
    protected interface StatementBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }

    @FunctionalInterface
    protected interface RowMapper<T> {
        T map(ResultSet resultSet) throws SQLException;
    }
}

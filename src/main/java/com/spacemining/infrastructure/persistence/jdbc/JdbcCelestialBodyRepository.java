package com.spacemining.infrastructure.persistence.jdbc;

import com.spacemining.application.port.output.CelestialBodyRepositoryPort;
import com.spacemining.domain.entity.CelestialBody;
import com.spacemining.domain.valueobject.CelestialBodyType;
import com.spacemining.infrastructure.database.DatabaseConnectionFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcCelestialBodyRepository extends JdbcRepositorySupport
        implements CelestialBodyRepositoryPort {
    private static final String COLUMNS = "celestial_body_id, name, type, description";

    public JdbcCelestialBodyRepository(DatabaseConnectionFactory connectionFactory) {
        super(connectionFactory);
    }

    @Override
    public CelestialBody save(CelestialBody body) {
        execute("""
                MERGE INTO celestial_body (%s) KEY(celestial_body_id) VALUES (?, ?, ?, ?)
                """.formatted(COLUMNS), statement -> {
            statement.setString(1, body.getId());
            statement.setString(2, body.getName());
            statement.setString(3, body.getType().name());
            statement.setString(4, body.getDescription());
        });
        return body;
    }

    @Override
    public Optional<CelestialBody> findById(String id) {
        return queryOne("SELECT " + COLUMNS + " FROM celestial_body WHERE celestial_body_id = ?",
                statement -> statement.setString(1, id), this::map);
    }

    @Override
    public List<CelestialBody> findAll() {
        return query("SELECT " + COLUMNS + " FROM celestial_body ORDER BY name",
                statement -> {}, this::map);
    }

    @Override
    public void deleteById(String id) {
        execute("DELETE FROM celestial_body WHERE celestial_body_id = ?",
                statement -> statement.setString(1, id));
    }

    private CelestialBody map(ResultSet resultSet) throws SQLException {
        return new CelestialBody(
                resultSet.getString("celestial_body_id"),
                resultSet.getString("name"),
                CelestialBodyType.valueOf(resultSet.getString("type")),
                resultSet.getString("description"));
    }
}

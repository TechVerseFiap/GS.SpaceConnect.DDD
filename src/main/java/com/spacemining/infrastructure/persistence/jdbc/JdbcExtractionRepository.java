package com.spacemining.infrastructure.persistence.jdbc;

import com.spacemining.application.port.output.ExtractionRepositoryPort;
import com.spacemining.domain.entity.Extraction;
import com.spacemining.domain.valueobject.Coordinate;
import com.spacemining.domain.valueobject.OreQuantity;
import com.spacemining.infrastructure.database.DatabaseConnectionFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcExtractionRepository extends JdbcRepositorySupport
        implements ExtractionRepositoryPort {
    private static final String COLUMNS =
            "extraction_id, mission_id, robot_id, ore_id, quantity_kg, latitude, " +
            "longitude, altitude, extracted_at, notes";

    public JdbcExtractionRepository(DatabaseConnectionFactory connectionFactory) {
        super(connectionFactory);
    }

    @Override
    public Extraction save(Extraction extraction) {
        execute("""
                MERGE INTO extraction (%s) KEY(extraction_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.formatted(COLUMNS), statement -> {
            statement.setString(1, extraction.getExtractionId());
            statement.setString(2, extraction.getMissionId());
            statement.setString(3, extraction.getRobotId());
            statement.setString(4, extraction.getOreId());
            statement.setBigDecimal(5, extraction.getQuantity().valueKg());
            statement.setDouble(6, extraction.getCoordinate().latitude());
            statement.setDouble(7, extraction.getCoordinate().longitude());
            statement.setDouble(8, extraction.getCoordinate().altitude());
            statement.setObject(9, extraction.getExtractedAt());
            statement.setString(10, extraction.getNotes());
        });
        return extraction;
    }

    @Override
    public Optional<Extraction> findById(String id) {
        return queryOne("SELECT " + COLUMNS + " FROM extraction WHERE extraction_id = ?",
                statement -> statement.setString(1, id), this::map);
    }

    @Override
    public List<Extraction> findAll() {
        return query("SELECT " + COLUMNS + " FROM extraction ORDER BY extracted_at",
                statement -> {}, this::map);
    }

    @Override
    public List<Extraction> findByMissionId(String missionId) {
        return query("SELECT " + COLUMNS + " FROM extraction WHERE mission_id = ? ORDER BY extracted_at",
                statement -> statement.setString(1, missionId), this::map);
    }

    @Override
    public List<Extraction> findByRobotId(String robotId) {
        return query("SELECT " + COLUMNS + " FROM extraction WHERE robot_id = ? ORDER BY extracted_at",
                statement -> statement.setString(1, robotId), this::map);
    }

    @Override
    public void deleteById(String id) {
        execute("DELETE FROM extraction WHERE extraction_id = ?",
                statement -> statement.setString(1, id));
    }

    private Extraction map(ResultSet resultSet) throws SQLException {
        return new Extraction(
                resultSet.getString("extraction_id"),
                resultSet.getString("mission_id"),
                resultSet.getString("robot_id"),
                resultSet.getString("ore_id"),
                new OreQuantity(resultSet.getBigDecimal("quantity_kg")),
                new Coordinate(
                        resultSet.getDouble("latitude"),
                        resultSet.getDouble("longitude"),
                        resultSet.getDouble("altitude")),
                resultSet.getObject("extracted_at", java.time.LocalDateTime.class),
                resultSet.getString("notes"));
    }
}

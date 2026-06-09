package com.spacemining.infrastructure.persistence.jdbc;

import com.spacemining.application.port.output.EnvironmentalConditionRepositoryPort;
import com.spacemining.domain.entity.EnvironmentalCondition;
import com.spacemining.domain.valueobject.Coordinate;
import com.spacemining.infrastructure.database.DatabaseConnectionFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcEnvironmentalConditionRepository extends JdbcRepositorySupport
        implements EnvironmentalConditionRepositoryPort {
    private static final String COLUMNS =
            "condition_id, mission_id, latitude, longitude, altitude, external_temp_celsius, " +
            "atmospheric_pressure_kpa, radiation_level_msv, wind_speed_mps, recorded_at";

    public JdbcEnvironmentalConditionRepository(DatabaseConnectionFactory connectionFactory) {
        super(connectionFactory);
    }

    @Override
    public EnvironmentalCondition save(EnvironmentalCondition condition) {
        execute("""
                MERGE INTO environmental_condition (%s) KEY(condition_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.formatted(COLUMNS), statement -> {
            statement.setString(1, condition.getConditionId());
            statement.setString(2, condition.getMissionId());
            statement.setDouble(3, condition.getCoordinate().latitude());
            statement.setDouble(4, condition.getCoordinate().longitude());
            statement.setDouble(5, condition.getCoordinate().altitude());
            statement.setDouble(6, condition.getExternalTempCelsius());
            statement.setDouble(7, condition.getAtmosphericPressureKpa());
            statement.setDouble(8, condition.getRadiationLevelMsv());
            statement.setDouble(9, condition.getWindSpeedMps());
            statement.setObject(10, condition.getRecordedAt());
        });
        return condition;
    }

    @Override
    public Optional<EnvironmentalCondition> findById(String id) {
        return queryOne("SELECT " + COLUMNS + " FROM environmental_condition WHERE condition_id = ?",
                statement -> statement.setString(1, id), this::map);
    }

    @Override
    public List<EnvironmentalCondition> findAll() {
        return query("SELECT " + COLUMNS + " FROM environmental_condition ORDER BY recorded_at",
                statement -> {}, this::map);
    }

    @Override
    public List<EnvironmentalCondition> findByMissionId(String missionId) {
        return query("""
                SELECT %s FROM environmental_condition
                WHERE mission_id = ? ORDER BY recorded_at
                """.formatted(COLUMNS), statement -> statement.setString(1, missionId), this::map);
    }

    @Override
    public void deleteById(String id) {
        execute("DELETE FROM environmental_condition WHERE condition_id = ?",
                statement -> statement.setString(1, id));
    }

    private EnvironmentalCondition map(ResultSet resultSet) throws SQLException {
        return new EnvironmentalCondition(
                resultSet.getString("condition_id"),
                resultSet.getString("mission_id"),
                new Coordinate(
                        resultSet.getDouble("latitude"),
                        resultSet.getDouble("longitude"),
                        resultSet.getDouble("altitude")),
                resultSet.getDouble("external_temp_celsius"),
                resultSet.getDouble("atmospheric_pressure_kpa"),
                resultSet.getDouble("radiation_level_msv"),
                resultSet.getDouble("wind_speed_mps"),
                resultSet.getObject("recorded_at", java.time.LocalDateTime.class));
    }
}

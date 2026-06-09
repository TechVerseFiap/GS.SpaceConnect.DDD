package com.spacemining.infrastructure.persistence.jdbc;

import com.spacemining.application.port.output.TelemetryRepositoryPort;
import com.spacemining.domain.entity.Telemetry;
import com.spacemining.domain.valueobject.BatteryLevel;
import com.spacemining.domain.valueobject.TelemetryOperationalStatus;
import com.spacemining.infrastructure.database.DatabaseConnectionFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class JdbcTelemetryRepository extends JdbcRepositorySupport
        implements TelemetryRepositoryPort {
    private static final String COLUMNS =
            "telemetry_id, robot_id, mission_id, battery_level_pct, internal_temp_celsius, " +
            "speed_mps, signal_strength_dbm, operational_status, recorded_at";

    public JdbcTelemetryRepository(DatabaseConnectionFactory connectionFactory) {
        super(connectionFactory);
    }

    @Override
    public Telemetry save(Telemetry telemetry) {
        execute("""
                MERGE INTO telemetry (%s) KEY(telemetry_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.formatted(COLUMNS), statement -> {
            statement.setString(1, telemetry.getTelemetryId());
            statement.setString(2, telemetry.getRobotId());
            statement.setString(3, telemetry.getMissionId());
            statement.setDouble(4, telemetry.getBatteryLevel().percentage());
            statement.setDouble(5, telemetry.getInternalTempCelsius());
            statement.setDouble(6, telemetry.getSpeedMps());
            statement.setDouble(7, telemetry.getSignalStrengthDbm());
            statement.setString(8, telemetry.getOperationalStatus().name());
            statement.setObject(9, telemetry.getRecordedAt());
        });
        return telemetry;
    }

    @Override
    public Optional<Telemetry> findById(String id) {
        return queryOne("SELECT " + COLUMNS + " FROM telemetry WHERE telemetry_id = ?",
                statement -> statement.setString(1, id), this::map);
    }

    @Override
    public List<Telemetry> findAll() {
        return query("SELECT " + COLUMNS + " FROM telemetry ORDER BY recorded_at",
                statement -> {}, this::map);
    }

    @Override
    public List<Telemetry> findByRobotId(String robotId) {
        return query("SELECT " + COLUMNS + " FROM telemetry WHERE robot_id = ? ORDER BY recorded_at",
                statement -> statement.setString(1, robotId), this::map);
    }

    @Override
    public List<Telemetry> findByMissionId(String missionId) {
        return query("SELECT " + COLUMNS + " FROM telemetry WHERE mission_id = ? ORDER BY recorded_at",
                statement -> statement.setString(1, missionId), this::map);
    }

    @Override
    public void deleteById(String id) {
        execute("DELETE FROM telemetry WHERE telemetry_id = ?",
                statement -> statement.setString(1, id));
    }

    private Telemetry map(ResultSet resultSet) throws SQLException {
        return new Telemetry(
                resultSet.getString("telemetry_id"),
                resultSet.getString("robot_id"),
                resultSet.getString("mission_id"),
                new BatteryLevel(resultSet.getDouble("battery_level_pct")),
                resultSet.getDouble("internal_temp_celsius"),
                resultSet.getDouble("speed_mps"),
                resultSet.getDouble("signal_strength_dbm"),
                TelemetryOperationalStatus.valueOf(resultSet.getString("operational_status")),
                resultSet.getObject("recorded_at", java.sql.Timestamp.class).toLocalDateTime());
    }
}

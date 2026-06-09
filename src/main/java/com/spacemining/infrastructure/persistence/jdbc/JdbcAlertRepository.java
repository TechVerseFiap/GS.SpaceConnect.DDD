package com.spacemining.infrastructure.persistence.jdbc;

import com.spacemining.application.port.output.AlertRepositoryPort;
import com.spacemining.domain.entity.Alert;
import com.spacemining.domain.valueobject.AlertSeverity;
import com.spacemining.domain.valueobject.AlertType;
import com.spacemining.infrastructure.database.DatabaseConnectionFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcAlertRepository extends JdbcRepositorySupport implements AlertRepositoryPort {
    private static final String COLUMNS =
            "alert_id, mission_id, robot_id, alert_type, severity, message, " +
            "triggered_at, resolved_at, is_resolved";

    public JdbcAlertRepository(DatabaseConnectionFactory connectionFactory) {
        super(connectionFactory);
    }

    @Override
    public Alert save(Alert alert) {
        execute("""
                MERGE INTO alert (%s) KEY(alert_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.formatted(COLUMNS), statement -> {
            statement.setString(1, alert.getAlertId());
            statement.setString(2, alert.getMissionId());
            statement.setString(3, alert.getRobotId());
            statement.setString(4, alert.getAlertType().name());
            statement.setString(5, alert.getSeverity().name());
            statement.setString(6, alert.getMessage());
            statement.setObject(7, alert.getTriggeredAt());
            statement.setObject(8, alert.getResolvedAt());
            statement.setBoolean(9, alert.isResolved());
        });
        return alert;
    }

    @Override
    public Optional<Alert> findById(String id) {
        return queryOne("SELECT " + COLUMNS + " FROM alert WHERE alert_id = ?",
                statement -> statement.setString(1, id), this::map);
    }

    @Override
    public List<Alert> findAll() {
        return query("SELECT " + COLUMNS + " FROM alert ORDER BY triggered_at",
                statement -> {}, this::map);
    }

    @Override
    public List<Alert> findByMissionId(String missionId) {
        return query("SELECT " + COLUMNS + " FROM alert WHERE mission_id = ? ORDER BY triggered_at",
                statement -> statement.setString(1, missionId), this::map);
    }

    @Override
    public List<Alert> findByResolved(boolean resolved) {
        return query("SELECT " + COLUMNS + " FROM alert WHERE is_resolved = ? ORDER BY triggered_at",
                statement -> statement.setBoolean(1, resolved), this::map);
    }

    @Override
    public long countBySeverityAndResolvedAndMissionId(
            AlertSeverity severity, boolean resolved, String missionId) {
        return queryOne("""
                SELECT COUNT(*) AS total FROM alert
                WHERE severity = ? AND is_resolved = ? AND mission_id = ?
                """, statement -> {
            statement.setString(1, severity.name());
            statement.setBoolean(2, resolved);
            statement.setString(3, missionId);
        }, resultSet -> resultSet.getLong("total")).orElse(0L);
    }

    @Override
    public void deleteById(String id) {
        execute("DELETE FROM alert WHERE alert_id = ?", statement -> statement.setString(1, id));
    }

    private Alert map(ResultSet resultSet) throws SQLException {
        return new Alert(
                resultSet.getString("alert_id"),
                resultSet.getString("mission_id"),
                resultSet.getString("robot_id"),
                AlertType.valueOf(resultSet.getString("alert_type")),
                AlertSeverity.valueOf(resultSet.getString("severity")),
                resultSet.getString("message"),
                resultSet.getObject("triggered_at", java.time.LocalDateTime.class),
                resultSet.getObject("resolved_at", java.time.LocalDateTime.class),
                resultSet.getBoolean("is_resolved"));
    }
}

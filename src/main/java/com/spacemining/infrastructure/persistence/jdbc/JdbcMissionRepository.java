package com.spacemining.infrastructure.persistence.jdbc;

import com.spacemining.application.port.output.MissionRepositoryPort;
import com.spacemining.domain.entity.Mission;
import com.spacemining.domain.valueobject.MissionStatus;
import com.spacemining.infrastructure.database.DatabaseConnectionFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcMissionRepository extends JdbcRepositorySupport implements MissionRepositoryPort {
    private static final String COLUMNS =
            "mission_id, name, celestial_body_id, status, planned_start_date, " +
            "actual_start_date, end_date, objectives, created_at";

    public JdbcMissionRepository(DatabaseConnectionFactory connectionFactory) {
        super(connectionFactory);
    }

    @Override
    public Mission save(Mission mission) {
        execute("""
                MERGE INTO mission (%s) KEY(mission_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.formatted(COLUMNS), statement -> {
            statement.setString(1, mission.getMissionId());
            statement.setString(2, mission.getName());
            statement.setString(3, mission.getCelestialBodyId());
            statement.setString(4, mission.getStatus().name());
            statement.setObject(5, mission.getPlannedStartDate());
            statement.setObject(6, mission.getActualStartDate());
            statement.setObject(7, mission.getEndDate());
            statement.setString(8, mission.getObjectives());
            statement.setObject(9, mission.getCreatedAt());
        });
        return mission;
    }

    @Override
    public Optional<Mission> findById(String id) {
        return queryOne("SELECT " + COLUMNS + " FROM mission WHERE mission_id = ?",
                statement -> statement.setString(1, id), this::map);
    }

    @Override
    public List<Mission> findAll() {
        return query("SELECT " + COLUMNS + " FROM mission ORDER BY created_at",
                statement -> {}, this::map);
    }

    @Override
    public List<Mission> findByStatus(MissionStatus status) {
        return query("SELECT " + COLUMNS + " FROM mission WHERE status = ? ORDER BY created_at",
                statement -> statement.setString(1, status.name()), this::map);
    }

    @Override
    public List<Mission> findByCelestialBodyId(String bodyId) {
        return query("SELECT " + COLUMNS + " FROM mission WHERE celestial_body_id = ? ORDER BY created_at",
                statement -> statement.setString(1, bodyId), this::map);
    }

    @Override
    public void deleteById(String id) {
        execute("DELETE FROM mission WHERE mission_id = ?", statement -> statement.setString(1, id));
    }

    private Mission map(ResultSet resultSet) throws SQLException {
        return new Mission(
                resultSet.getString("mission_id"),
                resultSet.getString("name"),
                resultSet.getString("celestial_body_id"),
                MissionStatus.valueOf(resultSet.getString("status")),
                resultSet.getObject("planned_start_date", java.time.LocalDate.class),
                resultSet.getObject("actual_start_date", java.time.LocalDate.class),
                resultSet.getObject("end_date", java.time.LocalDate.class),
                resultSet.getString("objectives"),
                resultSet.getObject("created_at", java.time.LocalDateTime.class));
    }
}

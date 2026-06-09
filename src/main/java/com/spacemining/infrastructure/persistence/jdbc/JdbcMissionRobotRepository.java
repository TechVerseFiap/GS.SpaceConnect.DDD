package com.spacemining.infrastructure.persistence.jdbc;

import com.spacemining.application.port.output.MissionRobotRepositoryPort;
import com.spacemining.domain.entity.MissionRobotAssignment;
import com.spacemining.infrastructure.database.DatabaseConnectionFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JdbcMissionRobotRepository extends JdbcRepositorySupport
        implements MissionRobotRepositoryPort {
    private static final String COLUMNS = "assignment_id, mission_id, robot_id, assigned_at";

    public JdbcMissionRobotRepository(DatabaseConnectionFactory connectionFactory) {
        super(connectionFactory);
    }

    @Override
    public MissionRobotAssignment save(MissionRobotAssignment assignment) {
        execute("""
                MERGE INTO mission_robot (%s) KEY(assignment_id) VALUES (?, ?, ?, ?)
                """.formatted(COLUMNS), statement -> {
            statement.setString(1, assignment.assignmentId());
            statement.setString(2, assignment.missionId());
            statement.setString(3, assignment.robotId());
            statement.setObject(4, assignment.assignedAt());
        });
        return assignment;
    }

    @Override
    public List<MissionRobotAssignment> findByMissionId(String missionId) {
        return query("SELECT " + COLUMNS + " FROM mission_robot WHERE mission_id = ? ORDER BY assigned_at",
                statement -> statement.setString(1, missionId), this::map);
    }

    @Override
    public boolean existsByMissionIdAndRobotId(String missionId, String robotId) {
        return queryOne("""
                SELECT assignment_id, mission_id, robot_id, assigned_at
                FROM mission_robot WHERE mission_id = ? AND robot_id = ?
                """, statement -> {
            statement.setString(1, missionId);
            statement.setString(2, robotId);
        }, this::map).isPresent();
    }

    @Override
    public long countByMissionId(String missionId) {
        return queryOne("SELECT COUNT(*) AS total FROM mission_robot WHERE mission_id = ?",
                statement -> statement.setString(1, missionId),
                resultSet -> resultSet.getLong("total")).orElse(0L);
    }

    @Override
    public void deleteByMissionId(String missionId) {
        execute("DELETE FROM mission_robot WHERE mission_id = ?",
                statement -> statement.setString(1, missionId));
    }

    private MissionRobotAssignment map(ResultSet resultSet) throws SQLException {
        return new MissionRobotAssignment(
                resultSet.getString("assignment_id"),
                resultSet.getString("mission_id"),
                resultSet.getString("robot_id"),
                resultSet.getObject("assigned_at", java.time.LocalDateTime.class));
    }
}

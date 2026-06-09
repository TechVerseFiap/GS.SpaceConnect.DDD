package com.spacemining.infrastructure.persistence.jdbc;

import com.spacemining.application.port.output.RobotRepositoryPort;
import com.spacemining.domain.entity.Robot;
import com.spacemining.domain.valueobject.RobotStatus;
import com.spacemining.infrastructure.database.DatabaseConnectionFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcRobotRepository extends JdbcRepositorySupport implements RobotRepositoryPort {
    private static final String COLUMNS =
            "robot_id, serial_number, model, manufacturer, battery_capacity_wh, " +
            "payload_capacity_kg, status, created_at";

    public JdbcRobotRepository(DatabaseConnectionFactory connectionFactory) {
        super(connectionFactory);
    }

    @Override
    public Robot save(Robot robot) {
        execute("""
                MERGE INTO robot (%s) KEY(robot_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """.formatted(COLUMNS), statement -> {
            statement.setString(1, robot.getRobotId());
            statement.setString(2, robot.getSerialNumber());
            statement.setString(3, robot.getModel());
            statement.setString(4, robot.getManufacturer());
            statement.setBigDecimal(5, robot.getBatteryCapacityWh());
            statement.setBigDecimal(6, robot.getPayloadCapacityKg());
            statement.setString(7, robot.getStatus().name());
            statement.setObject(8, robot.getCreatedAt());
        });
        return robot;
    }

    @Override
    public Optional<Robot> findById(String id) {
        return queryOne("SELECT " + COLUMNS + " FROM robot WHERE robot_id = ?",
                statement -> statement.setString(1, id), this::map);
    }

    @Override
    public Optional<Robot> findBySerialNumber(String serialNumber) {
        return queryOne("SELECT " + COLUMNS + " FROM robot WHERE serial_number = ?",
                statement -> statement.setString(1, serialNumber), this::map);
    }

    @Override
    public List<Robot> findAll() {
        return query("SELECT " + COLUMNS + " FROM robot ORDER BY created_at", statement -> {}, this::map);
    }

    @Override
    public List<Robot> findByStatus(RobotStatus status) {
        return query("SELECT " + COLUMNS + " FROM robot WHERE status = ? ORDER BY created_at",
                statement -> statement.setString(1, status.name()), this::map);
    }

    @Override
    public void deleteById(String id) {
        execute("DELETE FROM robot WHERE robot_id = ?", statement -> statement.setString(1, id));
    }

    @Override
    public boolean existsBySerialNumber(String serialNumber) {
        return findBySerialNumber(serialNumber).isPresent();
    }

    private Robot map(ResultSet resultSet) throws SQLException {
        return new Robot(
                resultSet.getString("robot_id"),
                resultSet.getString("serial_number"),
                resultSet.getString("model"),
                resultSet.getString("manufacturer"),
                resultSet.getBigDecimal("battery_capacity_wh"),
                resultSet.getBigDecimal("payload_capacity_kg"),
                RobotStatus.valueOf(resultSet.getString("status")),
                resultSet.getObject("created_at", java.time.LocalDateTime.class));
    }
}

package com.spacemining.infrastructure.database;

import com.spacemining.domain.exception.DomainException;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class DatabaseInitializer {
    private final DatabaseConnectionFactory connectionFactory;

    public DatabaseInitializer(DatabaseConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void initialize() {
        try (Connection connection = connectionFactory.getConnection();
             Statement statement = connection.createStatement()) {
            for (String sql : schemaStatements()) {
                statement.execute(sql);
            }
        } catch (SQLException exception) {
            throw new DomainException("Could not initialize the H2 database.", exception);
        }
    }

    private List<String> schemaStatements() {
        return List.of(
                """
                CREATE TABLE IF NOT EXISTS celestial_body (
                    celestial_body_id VARCHAR(36) PRIMARY KEY,
                    name VARCHAR(100) NOT NULL UNIQUE,
                    type VARCHAR(20) NOT NULL,
                    description VARCHAR(500)
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS robot (
                    robot_id VARCHAR(36) PRIMARY KEY,
                    serial_number VARCHAR(50) NOT NULL UNIQUE,
                    model VARCHAR(100) NOT NULL,
                    manufacturer VARCHAR(100) NOT NULL,
                    battery_capacity_wh DECIMAL(19, 2) NOT NULL,
                    payload_capacity_kg DECIMAL(19, 4) NOT NULL,
                    status VARCHAR(20) NOT NULL,
                    created_at TIMESTAMP NOT NULL
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS ore (
                    ore_id VARCHAR(36) PRIMARY KEY,
                    name VARCHAR(100) NOT NULL UNIQUE,
                    chemical_composition VARCHAR(200) NOT NULL,
                    rarity VARCHAR(20) NOT NULL,
                    estimated_value_per_kg DECIMAL(19, 4) NOT NULL
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS mission (
                    mission_id VARCHAR(36) PRIMARY KEY,
                    celestial_body_id VARCHAR(36) NOT NULL,
                    name VARCHAR(200) NOT NULL,
                    status VARCHAR(20) NOT NULL,
                    planned_start_date DATE NOT NULL,
                    actual_start_date DATE,
                    end_date DATE,
                    objectives VARCHAR(1000),
                    created_at TIMESTAMP NOT NULL,
                    CONSTRAINT fk_mission_body FOREIGN KEY (celestial_body_id)
                        REFERENCES celestial_body(celestial_body_id)
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS mission_robot (
                    assignment_id VARCHAR(36) PRIMARY KEY,
                    mission_id VARCHAR(36) NOT NULL,
                    robot_id VARCHAR(36) NOT NULL,
                    assigned_at TIMESTAMP NOT NULL,
                    CONSTRAINT uq_mission_robot UNIQUE (mission_id, robot_id),
                    CONSTRAINT fk_assignment_mission FOREIGN KEY (mission_id)
                        REFERENCES mission(mission_id) ON DELETE CASCADE,
                    CONSTRAINT fk_assignment_robot FOREIGN KEY (robot_id)
                        REFERENCES robot(robot_id)
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS extraction (
                    extraction_id VARCHAR(36) PRIMARY KEY,
                    mission_id VARCHAR(36) NOT NULL,
                    robot_id VARCHAR(36) NOT NULL,
                    ore_id VARCHAR(36) NOT NULL,
                    quantity_kg DECIMAL(19, 4) NOT NULL,
                    latitude DOUBLE PRECISION NOT NULL,
                    longitude DOUBLE PRECISION NOT NULL,
                    altitude DOUBLE PRECISION NOT NULL,
                    extracted_at TIMESTAMP NOT NULL,
                    notes VARCHAR(1000),
                    CONSTRAINT fk_extraction_mission FOREIGN KEY (mission_id) REFERENCES mission(mission_id),
                    CONSTRAINT fk_extraction_robot FOREIGN KEY (robot_id) REFERENCES robot(robot_id),
                    CONSTRAINT fk_extraction_ore FOREIGN KEY (ore_id) REFERENCES ore(ore_id)
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS telemetry (
                    telemetry_id VARCHAR(36) PRIMARY KEY,
                    robot_id VARCHAR(36) NOT NULL,
                    mission_id VARCHAR(36) NOT NULL,
                    battery_level_pct DOUBLE PRECISION NOT NULL,
                    internal_temp_celsius DOUBLE PRECISION NOT NULL,
                    speed_mps DOUBLE PRECISION NOT NULL,
                    signal_strength_dbm DOUBLE PRECISION NOT NULL,
                    operational_status VARCHAR(30) NOT NULL,
                    recorded_at TIMESTAMP NOT NULL,
                    CONSTRAINT fk_telemetry_robot FOREIGN KEY (robot_id) REFERENCES robot(robot_id),
                    CONSTRAINT fk_telemetry_mission FOREIGN KEY (mission_id) REFERENCES mission(mission_id)
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS alert (
                    alert_id VARCHAR(36) PRIMARY KEY,
                    mission_id VARCHAR(36) NOT NULL,
                    robot_id VARCHAR(36) NOT NULL,
                    alert_type VARCHAR(50) NOT NULL,
                    severity VARCHAR(20) NOT NULL,
                    message VARCHAR(1000) NOT NULL,
                    triggered_at TIMESTAMP NOT NULL,
                    resolved_at TIMESTAMP,
                    is_resolved BOOLEAN NOT NULL,
                    CONSTRAINT fk_alert_mission FOREIGN KEY (mission_id) REFERENCES mission(mission_id),
                    CONSTRAINT fk_alert_robot FOREIGN KEY (robot_id) REFERENCES robot(robot_id)
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS report (
                    report_id VARCHAR(36) PRIMARY KEY,
                    mission_id VARCHAR(36) NOT NULL,
                    generated_at TIMESTAMP NOT NULL,
                    sent_at TIMESTAMP,
                    total_extracted_kg DECIMAL(19, 4) NOT NULL,
                    total_extractions INTEGER NOT NULL,
                    total_alerts INTEGER NOT NULL,
                    status VARCHAR(20) NOT NULL,
                    content_summary VARCHAR(4000) NOT NULL,
                    CONSTRAINT fk_report_mission FOREIGN KEY (mission_id) REFERENCES mission(mission_id)
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS environmental_condition (
                    condition_id VARCHAR(36) PRIMARY KEY,
                    mission_id VARCHAR(36) NOT NULL,
                    latitude DOUBLE PRECISION NOT NULL,
                    longitude DOUBLE PRECISION NOT NULL,
                    altitude DOUBLE PRECISION NOT NULL,
                    external_temp_celsius DOUBLE PRECISION NOT NULL,
                    atmospheric_pressure_kpa DOUBLE PRECISION NOT NULL,
                    radiation_level_msv DOUBLE PRECISION NOT NULL,
                    wind_speed_mps DOUBLE PRECISION NOT NULL,
                    recorded_at TIMESTAMP NOT NULL,
                    CONSTRAINT fk_condition_mission FOREIGN KEY (mission_id) REFERENCES mission(mission_id)
                )
                """);
    }
}

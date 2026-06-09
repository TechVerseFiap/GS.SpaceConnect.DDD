package com.spacemining.infrastructure.persistence.jdbc;

import com.spacemining.application.port.output.ReportRepositoryPort;
import com.spacemining.domain.entity.Report;
import com.spacemining.domain.valueobject.ReportStatus;
import com.spacemining.infrastructure.database.DatabaseConnectionFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcReportRepository extends JdbcRepositorySupport implements ReportRepositoryPort {
    private static final String COLUMNS =
            "report_id, mission_id, generated_at, sent_at, total_extracted_kg, " +
            "total_extractions, total_alerts, status, content_summary";

    public JdbcReportRepository(DatabaseConnectionFactory connectionFactory) {
        super(connectionFactory);
    }

    @Override
    public Report save(Report report) {
        execute("""
                MERGE INTO report (%s) KEY(report_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.formatted(COLUMNS), statement -> {
            statement.setString(1, report.getReportId());
            statement.setString(2, report.getMissionId());
            statement.setObject(3, report.getGeneratedAt());
            statement.setObject(4, report.getSentAt());
            statement.setBigDecimal(5, report.getTotalExtractedKg());
            statement.setInt(6, report.getTotalExtractions());
            statement.setInt(7, report.getTotalAlerts());
            statement.setString(8, report.getStatus().name());
            statement.setString(9, report.getContentSummary());
        });
        return report;
    }

    @Override
    public Optional<Report> findById(String id) {
        return queryOne("SELECT " + COLUMNS + " FROM report WHERE report_id = ?",
                statement -> statement.setString(1, id), this::map);
    }

    @Override
    public List<Report> findAll() {
        return query("SELECT " + COLUMNS + " FROM report ORDER BY generated_at",
                statement -> {}, this::map);
    }

    @Override
    public List<Report> findByMissionId(String missionId) {
        return query("SELECT " + COLUMNS + " FROM report WHERE mission_id = ? ORDER BY generated_at",
                statement -> statement.setString(1, missionId), this::map);
    }

    @Override
    public void deleteById(String id) {
        execute("DELETE FROM report WHERE report_id = ?", statement -> statement.setString(1, id));
    }

    private Report map(ResultSet resultSet) throws SQLException {
        return new Report(
                resultSet.getString("report_id"),
                resultSet.getString("mission_id"),
                resultSet.getObject("generated_at", java.time.LocalDateTime.class),
                resultSet.getObject("sent_at", java.time.LocalDateTime.class),
                resultSet.getBigDecimal("total_extracted_kg"),
                resultSet.getInt("total_extractions"),
                resultSet.getInt("total_alerts"),
                ReportStatus.valueOf(resultSet.getString("status")),
                resultSet.getString("content_summary"));
    }
}

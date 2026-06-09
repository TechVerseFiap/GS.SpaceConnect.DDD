package com.spacemining.application.port.input;

import com.spacemining.domain.entity.Report;

import java.util.List;

public interface ReportOperations {
    Report generateReport(String missionId);
    Report sendReport(String reportId);
    Report acknowledgeReport(String reportId);
    Report findById(String reportId);
    List<Report> findAll();
    List<Report> findByMissionId(String missionId);
    void deleteReport(String reportId);
}

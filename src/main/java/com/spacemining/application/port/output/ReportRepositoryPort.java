package com.spacemining.application.port.output;

import com.spacemining.domain.entity.Report;
import java.util.List;
import java.util.Optional;

public interface ReportRepositoryPort {
    Report save(Report report);
    Optional<Report> findById(String reportId);
    List<Report> findAll();
    List<Report> findByMissionId(String missionId);
    void deleteById(String reportId);
}

package com.spacemining.application.usecase;

import com.spacemining.application.port.input.ReportOperations;
import com.spacemining.application.port.output.AlertRepositoryPort;
import com.spacemining.application.port.output.ExtractionRepositoryPort;
import com.spacemining.application.port.output.MissionRepositoryPort;
import com.spacemining.application.port.output.ReportRepositoryPort;
import com.spacemining.domain.entity.Extraction;
import com.spacemining.domain.entity.Mission;
import com.spacemining.domain.entity.Report;
import com.spacemining.domain.exception.EntityNotFoundException;
import com.spacemining.domain.service.ReportConsolidationService;

import java.util.List;

public class ReportUseCase implements ReportOperations {

    private final ReportRepositoryPort reportRepository;
    private final MissionRepositoryPort missionRepository;
    private final ExtractionRepositoryPort extractionRepository;
    private final AlertRepositoryPort alertRepository;
    private final ReportConsolidationService consolidationService;

    public ReportUseCase(ReportRepositoryPort reportRepository, MissionRepositoryPort missionRepository,
                          ExtractionRepositoryPort extractionRepository, AlertRepositoryPort alertRepository,
                          ReportConsolidationService consolidationService) {
        this.reportRepository = reportRepository;
        this.missionRepository = missionRepository;
        this.extractionRepository = extractionRepository;
        this.alertRepository = alertRepository;
        this.consolidationService = consolidationService;
    }

    public Report generateReport(String missionId) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new EntityNotFoundException("Mission", missionId));
        List<Extraction> extractions = extractionRepository.findByMissionId(missionId);
        int totalAlerts = alertRepository.findByMissionId(missionId).size();
        Report report = consolidationService.consolidate(mission, extractions, totalAlerts);
        return reportRepository.save(report);
    }

    public Report sendReport(String reportId) {
        Report report = findById(reportId);
        report.markAsSent();
        return reportRepository.save(report);
    }

    public Report acknowledgeReport(String reportId) {
        Report report = findById(reportId);
        report.acknowledge();
        return reportRepository.save(report);
    }

    public Report findById(String id) {
        return reportRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Report", id));
    }

    public List<Report> findAll() { return reportRepository.findAll(); }
    public List<Report> findByMissionId(String missionId) { return reportRepository.findByMissionId(missionId); }

    public void deleteReport(String id) {
        reportRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Report", id));
        reportRepository.deleteById(id);
    }
}

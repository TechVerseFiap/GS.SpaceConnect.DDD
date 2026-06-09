package com.spacemining.application.usecase;

import com.spacemining.domain.entity.Extraction;
import com.spacemining.domain.entity.Mission;
import com.spacemining.domain.service.ReportConsolidationService;
import com.spacemining.domain.valueobject.Coordinate;
import com.spacemining.domain.valueobject.OreQuantity;
import com.spacemining.domain.valueobject.ReportStatus;
import com.spacemining.support.InMemoryRepositories;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReportUseCaseTest {
    @Test
    void consolidatesExtractionsAndAdvancesReportStatus() {
        var reports = new InMemoryRepositories.Reports();
        var missions = new InMemoryRepositories.Missions();
        var extractions = new InMemoryRepositories.Extractions();
        var alerts = new InMemoryRepositories.Alerts();
        var useCase = new ReportUseCase(
                reports, missions, extractions, alerts, new ReportConsolidationService());
        var mission = missions.save(new Mission(
                "Lunar Alpha", "body-1", LocalDate.now(), "Extract"));
        extractions.save(new Extraction(
                mission.getMissionId(), "robot-1", "ore-1",
                OreQuantity.of(2.5), new Coordinate(10, 20, 0), ""));

        var report = useCase.generateReport(mission.getMissionId());
        useCase.sendReport(report.getReportId());
        useCase.acknowledgeReport(report.getReportId());

        assertEquals(1, report.getTotalExtractions());
        assertEquals(ReportStatus.ACKNOWLEDGED, report.getStatus());
    }
}

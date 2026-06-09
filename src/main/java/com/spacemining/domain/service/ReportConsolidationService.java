package com.spacemining.domain.service;

import com.spacemining.domain.entity.Extraction;
import com.spacemining.domain.entity.Mission;
import com.spacemining.domain.entity.Report;

import java.math.BigDecimal;
import java.util.List;

/**
 * DOMAIN SERVICE – ReportConsolidationService
 * Agrega extrações e alertas de uma missão para compor o relatório.
 */
public class ReportConsolidationService {
    public Report consolidate(Mission mission, List<Extraction> extractions, int totalAlerts) {
        BigDecimal totalKg = extractions.stream()
            .map(e -> e.getQuantity().valueKg())
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        String summary = "Mission: %s | Status: %s | Extractions: %d | Total: %.4f kg | Alerts: %d"
            .formatted(mission.getName(), mission.getStatus(), extractions.size(), totalKg, totalAlerts);

        return new Report(mission.getMissionId(), totalKg, extractions.size(), totalAlerts, summary);
    }
}

package com.spacemining.application.usecase;

import com.spacemining.application.port.input.AlertOperations;
import com.spacemining.application.port.output.AlertRepositoryPort;
import com.spacemining.application.port.output.TelemetryRepositoryPort;
import com.spacemining.domain.entity.Alert;
import com.spacemining.domain.entity.Telemetry;
import com.spacemining.domain.exception.EntityNotFoundException;
import com.spacemining.domain.service.AlertGenerationService;
import com.spacemining.domain.valueobject.AlertSeverity;
import com.spacemining.domain.valueobject.AlertType;

import java.util.List;

/**
 * USE CASE – AlertUseCase
 * Gerencia alertas: criação manual, avaliação de telemetria e resolução.
 */
public class AlertUseCase implements AlertOperations {

    private final AlertRepositoryPort alertRepository;
    private final TelemetryRepositoryPort telemetryRepository;
    private final AlertGenerationService alertGenerationService;

    public AlertUseCase(AlertRepositoryPort alertRepository,
                        TelemetryRepositoryPort telemetryRepository,
                        AlertGenerationService alertGenerationService) {
        this.alertRepository = alertRepository;
        this.telemetryRepository = telemetryRepository;
        this.alertGenerationService = alertGenerationService;
    }

    public Alert createAlert(String missionId, String robotId, AlertType type,
                              AlertSeverity severity, String message) {
        Alert alert = new Alert(missionId, robotId, type, severity, message);
        return alertRepository.save(alert);
    }

    public List<Alert> evaluateAndSaveTelemetryAlerts(String telemetryId) {
        Telemetry telemetry = telemetryRepository.findById(telemetryId)
                .orElseThrow(() -> new EntityNotFoundException("Telemetry", telemetryId));
        List<Alert> generated = alertGenerationService.evaluateTelemetry(telemetry);
        return generated.stream().map(alertRepository::save).toList();
    }

    public Alert resolveAlert(String alertId) {
        Alert alert = findById(alertId);
        alert.resolve();
        return alertRepository.save(alert);
    }

    public Alert findById(String alertId) {
        return alertRepository.findById(alertId)
                .orElseThrow(() -> new EntityNotFoundException("Alert", alertId));
    }

    public List<Alert> findAll() { return alertRepository.findAll(); }
    public List<Alert> findByMissionId(String missionId) { return alertRepository.findByMissionId(missionId); }
    public List<Alert> findUnresolved() { return alertRepository.findByResolved(false); }

    public void deleteAlert(String alertId) {
        alertRepository.findById(alertId).orElseThrow(() -> new EntityNotFoundException("Alert", alertId));
        alertRepository.deleteById(alertId);
    }
}

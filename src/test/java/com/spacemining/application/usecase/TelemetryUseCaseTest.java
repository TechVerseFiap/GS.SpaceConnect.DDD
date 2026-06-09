package com.spacemining.application.usecase;

import com.spacemining.domain.service.AlertGenerationService;
import com.spacemining.domain.valueobject.AlertSeverity;
import com.spacemining.domain.valueobject.TelemetryOperationalStatus;
import com.spacemining.support.InMemoryRepositories;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TelemetryUseCaseTest {
    @Test
    void generatesCriticalAlertForCriticalBattery() {
        var telemetryRepository = new InMemoryRepositories.Telemetries();
        var alertRepository = new InMemoryRepositories.Alerts();
        var alertUseCase = new AlertUseCase(
                alertRepository, telemetryRepository, new AlertGenerationService());
        var telemetryUseCase = new TelemetryUseCase(telemetryRepository, alertUseCase);

        telemetryUseCase.receiveTelemetry(
                "robot-1", "mission-1", 9.5, 40, 0, -80,
                TelemetryOperationalStatus.CRITICAL);

        assertEquals(1, alertRepository.findAll().size());
        assertEquals(AlertSeverity.CRITICAL, alertRepository.findAll().getFirst().getSeverity());
    }
}

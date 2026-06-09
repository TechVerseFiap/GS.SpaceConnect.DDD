package com.spacemining.application.usecase;

import com.spacemining.domain.service.AlertGenerationService;
import com.spacemining.domain.valueobject.AlertSeverity;
import com.spacemining.domain.valueobject.AlertType;
import com.spacemining.support.InMemoryRepositories;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlertUseCaseTest {
    @Test
    void resolvesAlertOnlyOnce() {
        var useCase = new AlertUseCase(
                new InMemoryRepositories.Alerts(),
                new InMemoryRepositories.Telemetries(),
                new AlertGenerationService());
        var alert = useCase.createAlert(
                "mission-1", "robot-1", AlertType.RADIATION_HIGH,
                AlertSeverity.HIGH, "Radiation above threshold");

        assertTrue(useCase.resolveAlert(alert.getAlertId()).isResolved());
        assertThrows(IllegalStateException.class,
                () -> useCase.resolveAlert(alert.getAlertId()));
    }
}

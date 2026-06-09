package com.spacemining.domain.service;

import com.spacemining.domain.entity.Alert;
import com.spacemining.domain.entity.Telemetry;
import com.spacemining.domain.valueobject.AlertSeverity;
import com.spacemining.domain.valueobject.AlertType;

import java.util.ArrayList;
import java.util.List;

/**
 * DOMAIN SERVICE – AlertGenerationService
 * Avalia telemetria contra thresholds operacionais para gerar alertas.
 * Demonstra: Polimorfismo (avaliação de múltiplas métricas), Abstração
 */
public class AlertGenerationService {

    private static final double BATTERY_CRITICAL_THRESHOLD = 10.0;
    private static final double BATTERY_LOW_THRESHOLD      = 20.0;
    private static final double TEMP_CRITICAL_THRESHOLD    = 80.0;
    private static final double SIGNAL_LOST_THRESHOLD      = -100.0;

    public List<Alert> evaluateTelemetry(Telemetry telemetry) {
        List<Alert> alerts = new ArrayList<>();
        evaluateBattery(telemetry, alerts);
        evaluateTemperature(telemetry, alerts);
        evaluateSignal(telemetry, alerts);
        return alerts;
    }

    private void evaluateBattery(Telemetry t, List<Alert> alerts) {
        double pct = t.getBatteryLevel().percentage();
        if (pct <= BATTERY_CRITICAL_THRESHOLD) {
            alerts.add(new Alert(t.getMissionId(), t.getRobotId(), AlertType.BATTERY_LOW, AlertSeverity.CRITICAL,
                "CRITICAL: Battery at %.1f%%. Robot may shut down imminently.".formatted(pct)));
        } else if (pct <= BATTERY_LOW_THRESHOLD) {
            alerts.add(new Alert(t.getMissionId(), t.getRobotId(), AlertType.BATTERY_LOW, AlertSeverity.HIGH,
                "Battery low: %.1f%%. Return to charging station recommended.".formatted(pct)));
        }
    }

    private void evaluateTemperature(Telemetry t, List<Alert> alerts) {
        if (t.getInternalTempCelsius() >= TEMP_CRITICAL_THRESHOLD) {
            alerts.add(new Alert(t.getMissionId(), t.getRobotId(), AlertType.TEMP_CRITICAL, AlertSeverity.HIGH,
                "Internal temperature critical: %.1f C. Thermal shutdown risk.".formatted(t.getInternalTempCelsius())));
        }
    }

    private void evaluateSignal(Telemetry t, List<Alert> alerts) {
        if (t.getSignalStrengthDbm() <= SIGNAL_LOST_THRESHOLD) {
            alerts.add(new Alert(t.getMissionId(), t.getRobotId(), AlertType.COMM_LOST, AlertSeverity.HIGH,
                "Signal critically low: %.1f dBm.".formatted(t.getSignalStrengthDbm())));
        }
    }
}

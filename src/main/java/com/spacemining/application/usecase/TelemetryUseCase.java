package com.spacemining.application.usecase;

import com.spacemining.application.port.input.TelemetryOperations;
import com.spacemining.application.port.output.TelemetryRepositoryPort;
import com.spacemining.domain.entity.Alert;
import com.spacemining.domain.entity.Telemetry;
import com.spacemining.domain.exception.EntityNotFoundException;
import com.spacemining.domain.valueobject.BatteryLevel;
import com.spacemining.domain.valueobject.TelemetryOperationalStatus;

import java.util.List;

/**
 * USE CASE – TelemetryUseCase
 * Recebe e consulta snapshots de telemetria dos robôs.
 * Após persistir, delega avaliação de alertas ao AlertUseCase.
 */
public class TelemetryUseCase implements TelemetryOperations {

    private final TelemetryRepositoryPort telemetryRepository;
    private final AlertUseCase alertUseCase;

    public TelemetryUseCase(TelemetryRepositoryPort telemetryRepository, AlertUseCase alertUseCase) {
        this.telemetryRepository = telemetryRepository;
        this.alertUseCase = alertUseCase;
    }

    public Telemetry receiveTelemetry(String robotId, String missionId, double batteryPct,
                                       double tempCelsius, double speedMps, double signalDbm,
                                       TelemetryOperationalStatus opStatus) {
        Telemetry telemetry = new Telemetry(robotId, missionId,
                new BatteryLevel(batteryPct), tempCelsius, speedMps, signalDbm, opStatus);
        Telemetry saved = telemetryRepository.save(telemetry);

        // Evaluate and auto-generate alerts
        alertUseCase.evaluateAndSaveTelemetryAlerts(saved.getTelemetryId());
        return saved;
    }

    public Telemetry findById(String id) {
        return telemetryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Telemetry", id));
    }

    public List<Telemetry> findAll() { return telemetryRepository.findAll(); }
    public List<Telemetry> findByRobotId(String robotId) { return telemetryRepository.findByRobotId(robotId); }
    public List<Telemetry> findByMissionId(String missionId) { return telemetryRepository.findByMissionId(missionId); }

    public Telemetry correctTelemetry(
            String id, double batteryPct, double tempCelsius, double speedMps,
            double signalDbm, TelemetryOperationalStatus operationalStatus) {
        Telemetry current = findById(id);
        Telemetry corrected = new Telemetry(
                current.getTelemetryId(),
                current.getRobotId(),
                current.getMissionId(),
                new BatteryLevel(batteryPct),
                tempCelsius,
                speedMps,
                signalDbm,
                operationalStatus,
                current.getRecordedAt());
        return telemetryRepository.save(corrected);
    }

    public void deleteTelemetry(String id) {
        telemetryRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Telemetry", id));
        telemetryRepository.deleteById(id);
    }
}

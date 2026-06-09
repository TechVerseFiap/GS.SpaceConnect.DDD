package com.spacemining.application.port.input;

import com.spacemining.domain.entity.Telemetry;
import com.spacemining.domain.valueobject.TelemetryOperationalStatus;

import java.util.List;

public interface TelemetryOperations {
    Telemetry receiveTelemetry(String robotId, String missionId, double batteryPct,
                               double tempCelsius, double speedMps, double signalDbm,
                               TelemetryOperationalStatus operationalStatus);
    Telemetry findById(String telemetryId);
    List<Telemetry> findAll();
    List<Telemetry> findByRobotId(String robotId);
    List<Telemetry> findByMissionId(String missionId);
    Telemetry correctTelemetry(String telemetryId, double batteryPct, double tempCelsius,
                               double speedMps, double signalDbm,
                               TelemetryOperationalStatus operationalStatus);
    void deleteTelemetry(String telemetryId);
}

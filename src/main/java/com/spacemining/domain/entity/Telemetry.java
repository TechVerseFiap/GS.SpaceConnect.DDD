package com.spacemining.domain.entity;

import com.spacemining.domain.valueobject.BatteryLevel;
import com.spacemining.domain.valueobject.TelemetryOperationalStatus;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * DOMAIN ENTITY – Telemetry (Aggregate Root)
 * Snapshot imutável do estado operacional do robô em determinado instante.
 *
 * Demonstra: Encapsulamento, uso de Value Objects (BatteryLevel)
 */
public class Telemetry {

    private final String telemetryId;
    private final String robotId;
    private final String missionId;
    private final BatteryLevel batteryLevel;
    private final double internalTempCelsius;
    private final double speedMps;
    private final double signalStrengthDbm;
    private final TelemetryOperationalStatus operationalStatus;
    private final LocalDateTime recordedAt;

    public Telemetry(String robotId, String missionId, BatteryLevel batteryLevel,
                     double internalTempCelsius, double speedMps, double signalStrengthDbm,
                     TelemetryOperationalStatus operationalStatus) {
        this.telemetryId = UUID.randomUUID().toString();
        this.recordedAt = LocalDateTime.now();
        this.robotId = Objects.requireNonNull(robotId);
        this.missionId = Objects.requireNonNull(missionId);
        this.batteryLevel = Objects.requireNonNull(batteryLevel);
        this.internalTempCelsius = internalTempCelsius;
        if (speedMps < 0) throw new IllegalArgumentException("Speed cannot be negative");
        this.speedMps = speedMps;
        this.signalStrengthDbm = signalStrengthDbm;
        this.operationalStatus = Objects.requireNonNull(operationalStatus);
    }

    // Reconstruction
    public Telemetry(String telemetryId, String robotId, String missionId, BatteryLevel batteryLevel,
                     double internalTempCelsius, double speedMps, double signalStrengthDbm,
                     TelemetryOperationalStatus operationalStatus, LocalDateTime recordedAt) {
        this.telemetryId = telemetryId;
        this.robotId = robotId;
        this.missionId = missionId;
        this.batteryLevel = batteryLevel;
        this.internalTempCelsius = internalTempCelsius;
        this.speedMps = speedMps;
        this.signalStrengthDbm = signalStrengthDbm;
        this.operationalStatus = operationalStatus;
        this.recordedAt = recordedAt;
    }

    public String getTelemetryId() { return telemetryId; }
    public String getRobotId() { return robotId; }
    public String getMissionId() { return missionId; }
    public BatteryLevel getBatteryLevel() { return batteryLevel; }
    public double getInternalTempCelsius() { return internalTempCelsius; }
    public double getSpeedMps() { return speedMps; }
    public double getSignalStrengthDbm() { return signalStrengthDbm; }
    public TelemetryOperationalStatus getOperationalStatus() { return operationalStatus; }
    public LocalDateTime getRecordedAt() { return recordedAt; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Telemetry t)) return false;
        return telemetryId.equals(t.telemetryId);
    }
    @Override public int hashCode() { return Objects.hash(telemetryId); }
}

package com.spacemining.domain.entity;

import com.spacemining.domain.valueobject.Coordinate;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * DOMAIN ENTITY – EnvironmentalCondition
 * Registra as condições físicas do ambiente no local de operação.
 * Imutável após criação (dados de sensor são fatos históricos).
 */
public class EnvironmentalCondition {

    private final String conditionId;
    private final String missionId;
    private final Coordinate coordinate;
    private final double externalTempCelsius;
    private final double atmosphericPressureKpa;
    private final double radiationLevelMsv;
    private final double windSpeedMps;
    private final LocalDateTime recordedAt;

    public EnvironmentalCondition(String missionId, Coordinate coordinate,
                                   double externalTempCelsius, double atmosphericPressureKpa,
                                   double radiationLevelMsv, double windSpeedMps) {
        this.conditionId = UUID.randomUUID().toString();
        this.recordedAt = LocalDateTime.now();
        this.missionId = Objects.requireNonNull(missionId);
        this.coordinate = Objects.requireNonNull(coordinate);
        if (atmosphericPressureKpa < 0) throw new IllegalArgumentException("Pressure cannot be negative");
        if (radiationLevelMsv < 0)      throw new IllegalArgumentException("Radiation cannot be negative");
        if (windSpeedMps < 0)           throw new IllegalArgumentException("Wind speed cannot be negative");
        this.externalTempCelsius = externalTempCelsius;
        this.atmosphericPressureKpa = atmosphericPressureKpa;
        this.radiationLevelMsv = radiationLevelMsv;
        this.windSpeedMps = windSpeedMps;
    }

    // Reconstruction
    public EnvironmentalCondition(String conditionId, String missionId, Coordinate coordinate,
                                   double externalTempCelsius, double atmosphericPressureKpa,
                                   double radiationLevelMsv, double windSpeedMps, LocalDateTime recordedAt) {
        this.conditionId = conditionId;
        this.missionId = missionId;
        this.coordinate = coordinate;
        this.externalTempCelsius = externalTempCelsius;
        this.atmosphericPressureKpa = atmosphericPressureKpa;
        this.radiationLevelMsv = radiationLevelMsv;
        this.windSpeedMps = windSpeedMps;
        this.recordedAt = recordedAt;
    }

    public String getConditionId() { return conditionId; }
    public String getMissionId() { return missionId; }
    public Coordinate getCoordinate() { return coordinate; }
    public double getExternalTempCelsius() { return externalTempCelsius; }
    public double getAtmosphericPressureKpa() { return atmosphericPressureKpa; }
    public double getRadiationLevelMsv() { return radiationLevelMsv; }
    public double getWindSpeedMps() { return windSpeedMps; }
    public LocalDateTime getRecordedAt() { return recordedAt; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EnvironmentalCondition that)) return false;
        return conditionId.equals(that.conditionId);
    }
    @Override public int hashCode() { return Objects.hash(conditionId); }
}

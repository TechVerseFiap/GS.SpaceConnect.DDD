package com.spacemining.domain.entity;

import com.spacemining.domain.valueobject.RobotStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * DOMAIN ENTITY – Robot (Aggregate Root)
 * Representa um robô autônomo de mineração espacial.
 * Identidade: robotId (UUID) + serialNumber (imutável e único)
 *
 * Demonstra: Encapsulamento (estado privado, mutações via métodos de negócio),
 *            Abstração (expõe apenas o necessário ao domínio)
 */
public class Robot {

    private final String robotId;
    private final String serialNumber;   // imutável após criação
    private String model;
    private String manufacturer;
    private final BigDecimal batteryCapacityWh;
    private final BigDecimal payloadCapacityKg;
    private RobotStatus status;
    private final LocalDateTime createdAt;

    public Robot(String serialNumber, String model, String manufacturer,
                 BigDecimal batteryCapacityWh, BigDecimal payloadCapacityKg) {
        this.robotId = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.status = RobotStatus.STANDBY;
        this.serialNumber = validateSerial(serialNumber);
        this.model = Objects.requireNonNull(model, "Model is required");
        this.manufacturer = Objects.requireNonNull(manufacturer, "Manufacturer is required");
        this.batteryCapacityWh = validatePositive(batteryCapacityWh, "batteryCapacityWh");
        this.payloadCapacityKg = validatePositive(payloadCapacityKg, "payloadCapacityKg");
    }

    // Reconstruction constructor
    public Robot(String robotId, String serialNumber, String model, String manufacturer,
                 BigDecimal batteryCapacityWh, BigDecimal payloadCapacityKg,
                 RobotStatus status, LocalDateTime createdAt) {
        this.robotId = robotId;
        this.serialNumber = serialNumber;
        this.model = model;
        this.manufacturer = manufacturer;
        this.batteryCapacityWh = batteryCapacityWh;
        this.payloadCapacityKg = payloadCapacityKg;
        this.status = status;
        this.createdAt = createdAt;
    }

    // ── Business Methods ─────────────────────────────────────────────────────

    /**
     * Transiciona o status do robô respeitando as regras de ciclo de vida.
     */
    public void transitionTo(RobotStatus newStatus) {
        if (!status.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                "Robot [%s] cannot transition from %s to %s".formatted(serialNumber, status, newStatus));
        }
        this.status = newStatus;
    }

    public boolean isAvailableForMission() {
        return status.isAvailableForMission();
    }

    public boolean isDecommissioned() {
        return status == RobotStatus.DECOMMISSIONED;
    }

    public void updateIdentification(String model, String manufacturer) {
        if (isDecommissioned()) {
            throw new IllegalStateException("A decommissioned robot cannot be updated");
        }
        this.model = requireText(model, "Model");
        this.manufacturer = requireText(manufacturer, "Manufacturer");
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getRobotId() { return robotId; }
    public String getSerialNumber() { return serialNumber; }
    public String getModel() { return model; }
    public String getManufacturer() { return manufacturer; }
    public BigDecimal getBatteryCapacityWh() { return batteryCapacityWh; }
    public BigDecimal getPayloadCapacityKg() { return payloadCapacityKg; }
    public RobotStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // ── Validation ───────────────────────────────────────────────────────────

    private String validateSerial(String serial) {
        return requireText(serial, "Serial number");
    }

    private String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value.trim();
    }

    private BigDecimal validatePositive(BigDecimal value, String field) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException(field + " must be greater than zero");
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Robot that)) return false;
        return robotId.equals(that.robotId);
    }

    @Override
    public int hashCode() { return Objects.hash(robotId); }

    @Override
    public String toString() {
        return "Robot{id='%s', serial='%s', model='%s', status=%s}".formatted(robotId, serialNumber, model, status);
    }
}

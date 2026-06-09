package com.spacemining.domain.entity;

import com.spacemining.domain.valueobject.AlertSeverity;
import com.spacemining.domain.valueobject.AlertType;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * DOMAIN ENTITY – Alert (Aggregate Root)
 * Notificação gerada quando uma métrica operacional ou ambiental
 * ultrapassa um limiar crítico.
 *
 * Demonstra: Encapsulamento (resolução controlada), Abstração
 */
public class Alert {

    private final String alertId;
    private final String missionId;
    private final String robotId;
    private final AlertType alertType;
    private final AlertSeverity severity;
    private final String message;
    private final LocalDateTime triggeredAt;
    private LocalDateTime resolvedAt;
    private boolean resolved;

    public Alert(String missionId, String robotId, AlertType alertType,
                 AlertSeverity severity, String message) {
        this.alertId = UUID.randomUUID().toString();
        this.triggeredAt = LocalDateTime.now();
        this.resolved = false;
        this.missionId = Objects.requireNonNull(missionId);
        this.robotId = Objects.requireNonNull(robotId);
        this.alertType = Objects.requireNonNull(alertType);
        this.severity = Objects.requireNonNull(severity);
        this.message = Objects.requireNonNull(message, "Alert message is required");
    }

    // Reconstruction
    public Alert(String alertId, String missionId, String robotId, AlertType alertType,
                 AlertSeverity severity, String message, LocalDateTime triggeredAt,
                 LocalDateTime resolvedAt, boolean resolved) {
        this.alertId = alertId;
        this.missionId = missionId;
        this.robotId = robotId;
        this.alertType = alertType;
        this.severity = severity;
        this.message = message;
        this.triggeredAt = triggeredAt;
        this.resolvedAt = resolvedAt;
        this.resolved = resolved;
    }

    // ── Business Methods ─────────────────────────────────────────────────────

    /**
     * Resolve o alerta. Um alerta só pode ser resolvido uma vez.
     */
    public void resolve() {
        if (this.resolved) {
            throw new IllegalStateException("Alert [%s] is already resolved".formatted(alertId));
        }
        this.resolved = true;
        this.resolvedAt = LocalDateTime.now();
    }

    public boolean requiresImmediateAction() {
        return severity.requiresImmediateAction();
    }

    public boolean isCritical() {
        return severity == AlertSeverity.CRITICAL;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getAlertId() { return alertId; }
    public String getMissionId() { return missionId; }
    public String getRobotId() { return robotId; }
    public AlertType getAlertType() { return alertType; }
    public AlertSeverity getSeverity() { return severity; }
    public String getMessage() { return message; }
    public LocalDateTime getTriggeredAt() { return triggeredAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public boolean isResolved() { return resolved; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Alert that)) return false;
        return alertId.equals(that.alertId);
    }
    @Override public int hashCode() { return Objects.hash(alertId); }
}

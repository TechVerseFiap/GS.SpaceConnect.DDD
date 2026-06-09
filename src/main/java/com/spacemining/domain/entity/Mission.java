package com.spacemining.domain.entity;

import com.spacemining.domain.valueobject.MissionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * DOMAIN ENTITY – Mission (Aggregate Root)
 * Representa uma operação de mineração planejada e executada.
 * Encapsula o ciclo de vida completo com validações de transição.
 *
 * Demonstra: Encapsulamento (transições controladas),
 *            Abstração (regras de negócio internas)
 */
public class Mission {

    private final String missionId;
    private String name;
    private String celestialBodyId;
    private MissionStatus status;
    private LocalDate plannedStartDate;
    private LocalDate actualStartDate;
    private LocalDate endDate;
    private String objectives;
    private final LocalDateTime createdAt;

    public Mission(String name, String celestialBodyId, LocalDate plannedStartDate, String objectives) {
        this.missionId = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.status = MissionStatus.PLANNED;
        this.name = Objects.requireNonNull(name, "Mission name is required");
        this.celestialBodyId = Objects.requireNonNull(celestialBodyId, "CelestialBody is required");
        this.plannedStartDate = Objects.requireNonNull(plannedStartDate, "Planned start date is required");
        this.objectives = objectives;
    }

    // Reconstruction constructor
    public Mission(String missionId, String name, String celestialBodyId, MissionStatus status,
                   LocalDate plannedStartDate, LocalDate actualStartDate, LocalDate endDate,
                   String objectives, LocalDateTime createdAt) {
        this.missionId = missionId;
        this.name = name;
        this.celestialBodyId = celestialBodyId;
        this.status = status;
        this.plannedStartDate = plannedStartDate;
        this.actualStartDate = actualStartDate;
        this.endDate = endDate;
        this.objectives = objectives;
        this.createdAt = createdAt;
    }

    // ── Business Methods ─────────────────────────────────────────────────────

    /**
     * Inicia a missão. Transição: PLANNED → IN_PROGRESS
     */
    public void start() {
        if (!status.canTransitionTo(MissionStatus.IN_PROGRESS)) {
            throw new IllegalStateException("Mission [%s] cannot be started from status %s".formatted(name, status));
        }
        this.status = MissionStatus.IN_PROGRESS;
        this.actualStartDate = LocalDate.now();
    }

    /**
     * Conclui a missão. Transição: IN_PROGRESS → COMPLETED
     */
    public void complete() {
        if (!status.canTransitionTo(MissionStatus.COMPLETED)) {
            throw new IllegalStateException("Mission [%s] cannot be completed from status %s".formatted(name, status));
        }
        this.status = MissionStatus.COMPLETED;
        this.endDate = LocalDate.now();
    }

    /**
     * Cancela a missão. Transição: PLANNED ou IN_PROGRESS → CANCELLED
     */
    public void cancel() {
        if (!status.canTransitionTo(MissionStatus.CANCELLED)) {
            throw new IllegalStateException("Mission [%s] cannot be cancelled from status %s".formatted(name, status));
        }
        this.status = MissionStatus.CANCELLED;
        this.endDate = LocalDate.now();
    }

    public boolean isActive() { return status.isActive(); }
    public boolean isPlanned() { return status == MissionStatus.PLANNED; }

    // ── Getters / Setters ────────────────────────────────────────────────────

    public String getMissionId() { return missionId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = Objects.requireNonNull(name); }
    public String getCelestialBodyId() { return celestialBodyId; }
    public MissionStatus getStatus() { return status; }
    public LocalDate getPlannedStartDate() { return plannedStartDate; }
    public LocalDate getActualStartDate() { return actualStartDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getObjectives() { return objectives; }
    public void setObjectives(String objectives) { this.objectives = objectives; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Mission that)) return false;
        return missionId.equals(that.missionId);
    }
    @Override public int hashCode() { return Objects.hash(missionId); }
    @Override public String toString() {
        return "Mission{id='%s', name='%s', status=%s}".formatted(missionId, name, status);
    }
}

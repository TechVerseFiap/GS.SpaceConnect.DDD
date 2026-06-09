package com.spacemining.domain.valueobject;

/**
 * VALUE OBJECT – AlertSeverity (enum with behavior)
 * Encapsula o nível de criticidade de um alerta com lógica de prioridade.
 * Demonstra: Encapsulamento, Polimorfismo (via compareTo implícito do enum)
 */
public enum AlertSeverity {
    LOW(1, "Low priority – log and monitor"),
    MEDIUM(2, "Medium priority – schedule review"),
    HIGH(3, "High priority – immediate attention required"),
    CRITICAL(4, "CRITICAL – mission at risk, act immediately");

    private final int priorityLevel;
    private final String description;

    AlertSeverity(int priorityLevel, String description) {
        this.priorityLevel = priorityLevel;
        this.description = description;
    }

    public int getPriorityLevel() { return priorityLevel; }
    public String getDescription() { return description; }
    public boolean isHigherThan(AlertSeverity other) { return this.priorityLevel > other.priorityLevel; }
    public boolean requiresImmediateAction() { return this == HIGH || this == CRITICAL; }
}

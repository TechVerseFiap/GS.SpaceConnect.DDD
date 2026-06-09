package com.spacemining.domain.entity;

import com.spacemining.domain.valueobject.Coordinate;
import com.spacemining.domain.valueobject.OreQuantity;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * DOMAIN ENTITY – Extraction (Aggregate Root)
 * Registra um evento de extração de minério com todos os detalhes operacionais.
 *
 * Demonstra: Encapsulamento, uso de Value Objects (Coordinate, OreQuantity)
 */
public class Extraction {

    private final String extractionId;
    private final String missionId;
    private final String robotId;
    private final String oreId;
    private final OreQuantity quantity;
    private final Coordinate coordinate;
    private final LocalDateTime extractedAt;
    private String notes;

    public Extraction(String missionId, String robotId, String oreId,
                      OreQuantity quantity, Coordinate coordinate, String notes) {
        this.extractionId = UUID.randomUUID().toString();
        this.extractedAt = LocalDateTime.now();
        this.missionId = Objects.requireNonNull(missionId, "Mission ID is required");
        this.robotId = Objects.requireNonNull(robotId, "Robot ID is required");
        this.oreId = Objects.requireNonNull(oreId, "Ore ID is required");
        this.quantity = Objects.requireNonNull(quantity, "Quantity is required");
        this.coordinate = Objects.requireNonNull(coordinate, "Coordinate is required");
        this.notes = notes;
    }

    // Reconstruction constructor
    public Extraction(String extractionId, String missionId, String robotId, String oreId,
                      OreQuantity quantity, Coordinate coordinate, LocalDateTime extractedAt, String notes) {
        this.extractionId = extractionId;
        this.missionId = missionId;
        this.robotId = robotId;
        this.oreId = oreId;
        this.quantity = quantity;
        this.coordinate = coordinate;
        this.extractedAt = extractedAt;
        this.notes = notes;
    }

    public String getExtractionId() { return extractionId; }
    public String getMissionId() { return missionId; }
    public String getRobotId() { return robotId; }
    public String getOreId() { return oreId; }
    public OreQuantity getQuantity() { return quantity; }
    public Coordinate getCoordinate() { return coordinate; }
    public LocalDateTime getExtractedAt() { return extractedAt; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Extraction that)) return false;
        return extractionId.equals(that.extractionId);
    }
    @Override public int hashCode() { return Objects.hash(extractionId); }
}

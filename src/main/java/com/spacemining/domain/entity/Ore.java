package com.spacemining.domain.entity;

import com.spacemining.domain.valueobject.OreRarity;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

/**
 * DOMAIN ENTITY – Ore
 * Cataloga os tipos de minérios identificados nas operações espaciais.
 */
public class Ore {

    private final String oreId;
    private String name;
    private String chemicalComposition;
    private OreRarity rarity;
    private BigDecimal estimatedValuePerKg;

    public Ore(String name, String chemicalComposition, OreRarity rarity, BigDecimal estimatedValuePerKg) {
        this.oreId = UUID.randomUUID().toString();
        this.name = Objects.requireNonNull(name, "Ore name is required");
        this.chemicalComposition = Objects.requireNonNull(chemicalComposition, "Chemical composition is required");
        this.rarity = Objects.requireNonNull(rarity, "Rarity is required");
        validateValue(estimatedValuePerKg);
        this.estimatedValuePerKg = estimatedValuePerKg;
    }

    public Ore(String oreId, String name, String chemicalComposition, OreRarity rarity, BigDecimal estimatedValuePerKg) {
        this.oreId = oreId;
        this.name = name;
        this.chemicalComposition = chemicalComposition;
        this.rarity = rarity;
        this.estimatedValuePerKg = estimatedValuePerKg;
    }

    public BigDecimal calculateTotalValue(BigDecimal quantityKg) {
        return estimatedValuePerKg.multiply(quantityKg);
    }

    public void updateCatalog(String name, String chemicalComposition,
                              OreRarity rarity, BigDecimal estimatedValuePerKg) {
        this.name = requireText(name, "Ore name");
        this.chemicalComposition = requireText(chemicalComposition, "Chemical composition");
        this.rarity = Objects.requireNonNull(rarity, "Rarity is required");
        validateValue(estimatedValuePerKg);
        this.estimatedValuePerKg = estimatedValuePerKg;
    }

    private void validateValue(BigDecimal value) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Estimated value per kg must be greater than zero");
    }

    private String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value.trim();
    }

    public String getOreId() { return oreId; }
    public String getName() { return name; }
    public String getChemicalComposition() { return chemicalComposition; }
    public OreRarity getRarity() { return rarity; }
    public BigDecimal getEstimatedValuePerKg() { return estimatedValuePerKg; }
    public void setEstimatedValuePerKg(BigDecimal v) { validateValue(v); this.estimatedValuePerKg = v; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ore ore)) return false;
        return oreId.equals(ore.oreId);
    }
    @Override public int hashCode() { return Objects.hash(oreId); }
}

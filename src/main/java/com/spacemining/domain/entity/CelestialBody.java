package com.spacemining.domain.entity;

import com.spacemining.domain.valueobject.CelestialBodyType;

import java.util.Objects;
import java.util.UUID;

/**
 * DOMAIN ENTITY – CelestialBody
 * Representa o corpo celeste onde a missão ocorre.
 * Demonstra: Encapsulamento, Abstração
 */
public class CelestialBody {

    private final String id;
    private String name;
    private CelestialBodyType type;
    private String description;

    public CelestialBody(String name, CelestialBodyType type, String description) {
        this.id = UUID.randomUUID().toString();
        setName(name);
        this.type = Objects.requireNonNull(type, "CelestialBodyType is required");
        this.description = description;
    }

    // Reconstruction constructor (from persistence)
    public CelestialBody(String id, String name, CelestialBodyType type, String description) {
        this.id = Objects.requireNonNull(id);
        setName(name);
        this.type = Objects.requireNonNull(type);
        this.description = description;
    }

    public void update(String name, CelestialBodyType type, String description) {
        setName(name);
        this.type = Objects.requireNonNull(type, "CelestialBodyType is required");
        this.description = description;
    }

    private void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("CelestialBody name is required");
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public CelestialBodyType getType() { return type; }
    public String getDescription() { return description; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CelestialBody that)) return false;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "CelestialBody{id='%s', name='%s', type=%s}".formatted(id, name, type);
    }
}

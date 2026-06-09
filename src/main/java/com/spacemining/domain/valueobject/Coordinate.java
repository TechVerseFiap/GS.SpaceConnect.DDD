package com.spacemining.domain.valueobject;

/**
 * VALUE OBJECT – Coordinate
 * Representa a localização precisa de um ponto em um corpo celeste.
 * Imutável, sem identidade própria, definido pelos seus valores.
 * Demonstra: Encapsulamento, Abstração
 */
public record Coordinate(double latitude, double longitude, double altitude) {

    public Coordinate {
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90. Received: " + latitude);
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180. Received: " + longitude);
        }
    }

    @Override
    public String toString() {
        return "Coordinate{lat=%.6f, lon=%.6f, alt=%.2f}".formatted(latitude, longitude, altitude);
    }
}

package com.spacemining.domain.valueobject;

/**
 * VALUE OBJECT – BatteryLevel
 * Encapsula nível de bateria com validação de intervalo (0-100%).
 * Fornece semântica de domínio: isCritical(), isLow()
 */
public record BatteryLevel(double percentage) {

    public BatteryLevel {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Battery level must be between 0 and 100. Received: " + percentage);
        }
    }

    public boolean isCritical() { return percentage <= 10.0; }
    public boolean isLow()      { return percentage <= 20.0; }
    public boolean isNormal()   { return percentage > 40.0; }

    @Override
    public String toString() { return "%.2f%%".formatted(percentage); }
}

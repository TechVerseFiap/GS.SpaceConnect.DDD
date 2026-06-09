package com.spacemining.domain.valueobject;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * VALUE OBJECT – OreQuantity
 * Encapsula a quantidade extraída garantindo que seja sempre positiva.
 * Demonstra: Encapsulamento, Abstração
 */
public record OreQuantity(BigDecimal valueKg) {

    public OreQuantity {
        if (valueKg == null || valueKg.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Ore quantity must be greater than zero. Received: " + valueKg);
        }
        valueKg = valueKg.setScale(4, RoundingMode.HALF_UP);
    }

    public OreQuantity add(OreQuantity other) {
        return new OreQuantity(this.valueKg.add(other.valueKg));
    }

    public static OreQuantity of(double kg) {
        return new OreQuantity(BigDecimal.valueOf(kg));
    }

    @Override
    public String toString() {
        return valueKg.toPlainString() + " kg";
    }
}

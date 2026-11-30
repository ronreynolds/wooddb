package com.ronreynolds.util.units;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Map;

/**
 * Represents a unit of pressure.
 *
 * <p>The base unit is Pascal (Pa). All other units are derived ratios against Pa.
 */
public enum PressureUnit {
    Pa(1.0),
    kPa(1_000.0),
    MPa(1_000_000.0),
    bar(100_000.0),
    psi(6_894.75729);

    private final double pascalsPerUnit;  // Pa per 1 of this unit

    PressureUnit(double pascalsPerUnit) {
        this.pascalsPerUnit = pascalsPerUnit;
    }

    public double toPascals(double value) {
        return value * pascalsPerUnit;
    }

    public double fromPascals(double value) {
        return value / pascalsPerUnit;
    }

    static final Map<String, PressureUnit> unitMap = Enums.lowerCaseValueMap(values());
    public static @Nullable PressureUnit fromSymbol(@NonNull String symbol) {
        return unitMap.get(symbol.toLowerCase());
    }
}
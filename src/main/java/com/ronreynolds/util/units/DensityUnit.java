package com.ronreynolds.util.units;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Map;

public enum DensityUnit {
    kgm3(1.0, "Kilogram per cubic meter - kg/m³"),
    gm3(1_000.0, "Gram per cubic centimeter - g/cm³"),
    gmL(1_000.0, "Gram per milliliter - g/mL"),
    kgL(1_000.0, "Kilogram per liter - kg/L"),
    tm3(1_000_000.0, "Tonne per cubic metre - t/m³"),
    lbft3(16.018463, "Pound per cubic foot - lb/ft³"),
    lbin3(27_679.90471, "Pound per cubic inch - lb/in³"),
    lbgal_us(119.8264, "Pound per US gallon - lb/gal"),
    lbgal_i(144.1176, "Pound per imperial gallon - lb/gal"),
    ozft3(1.001154, "Ounce per cubic foot - oz/ft³"),
    slugft3(515.3788, "Slug per cubic foot - slug/ft³"),
    shtnft3(16_018.463, "Short ton per cubic foot - sh tn/ft³"),
    ltnft3(17_825.509, "Long ton per cubic foot - ltn/ft³");

    private final double kgm3PerUnit;
    private final String longName;

    DensityUnit(double kgm3PerUnit, String longName) {
        this.kgm3PerUnit = kgm3PerUnit;
        this.longName = longName;
    }

    public double toKgm3(double value) {
        return value * kgm3PerUnit;
    }

    public double fromKgm3(double value) {
        return value / kgm3PerUnit;
    }

    public String toString() {
        return super.toString() + "(" + longName + ")";
    }

    static final Map<String, DensityUnit> unitMap = Enums.lowerCaseValueMap(values());
    public static @Nullable DensityUnit fromSymbol(@NonNull String symbol) {
        return unitMap.get(symbol.toLowerCase());
    }
}

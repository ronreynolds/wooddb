package com.ronreynolds.util.units;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Map;

public enum ForceUnit {
    N(1.0, "Newton"),
    kN(1_000.0, "Kilonewton"),
    dyn(0.00001, "Dyne"),
    gf(0.00980665, "Gram-force"),
    kgf(9.80665, "Kilogram-force"),
    tf(9_806.65, "Tonne-force"),
    ozf(0.27801385, "Ounce-force"),
    lbf(4.4482216152605, "Pound-force"),
    pdl(0.13825495, "Poundal"),
    kip(4_448.2216, "Kilopound-force"),
    stnf(8_896.4432, "Ton-force"),
    ltnf(9_964.0164, "Long Ton-force");

    private final double newtonPerUnit;
    private final String longName;

    ForceUnit(double newtonPerUnit, String longName) {
        this.newtonPerUnit = newtonPerUnit;
        this.longName = longName;
    }

    public double toNewtons(double value) {
        return value * newtonPerUnit;
    }

    public double fromNewtons(double value) {
        return value / newtonPerUnit;
    }

    public String toString() {
        return super.toString() + "(" + longName + ")";
    }

    static final Map<String, ForceUnit> unitMap = Enums.lowerCaseValueMap(values());
    public static @Nullable ForceUnit fromSymbol(@NonNull String symbol) {
        return unitMap.get(symbol.toLowerCase());
    }
}

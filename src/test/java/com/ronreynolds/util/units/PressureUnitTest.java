package com.ronreynolds.util.units;

import org.assertj.core.data.Offset;
import org.junit.jupiter.api.Test;

import static com.ronreynolds.util.units.PressureUnit.bar;
import static com.ronreynolds.util.units.PressureUnit.psi;
import static org.assertj.core.api.Assertions.assertThat;

class PressureUnitTest {
    @Test
    void fromPascals_works() {
        assertThat(psi.fromPascals(14.7)).isCloseTo(0.00213, Offset.offset(0.0005));   // 14.7 Pa = 0.00213 PSI
    }
    @Test
    void toPascals_works() {
        assertThat(bar.toPascals(1.0)).isEqualTo(100_000);   // 1 bar = 100,000 Pa
        assertThat(psi.toPascals(14.7)).isCloseTo(101_353, Offset.offset(0.5)); // 14.7 PSI ≈ 101,353 Pa
    }
    @Test
    void fromSymbol_works() {
        assertThat(PressureUnit.fromSymbol("bar")).isSameAs(PressureUnit.bar);
        assertThat(PressureUnit.fromSymbol("Pa")).isSameAs(PressureUnit.Pa);
        assertThat(PressureUnit.fromSymbol("MPA")).isSameAs(PressureUnit.MPa);
        assertThat(PressureUnit.fromSymbol("kpa")).isSameAs(PressureUnit.kPa);
        assertThat(PressureUnit.fromSymbol("PSI")).isSameAs(PressureUnit.psi);
    }
}
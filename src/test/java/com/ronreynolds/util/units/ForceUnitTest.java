package com.ronreynolds.util.units;

import org.assertj.core.data.Offset;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ForceUnitTest {

    @Test
    void toNewtons() {
        assertThat(ForceUnit.N.toNewtons(1)).isOne();
        assertThat(ForceUnit.kip.toNewtons(1)).isEqualTo(4_448.2216);
        assertThat(ForceUnit.lbf.toNewtons(42)).isCloseTo(186.83, Offset.offset(0.005));
    }

    @Test
    void fromNewtons() {
        assertThat(ForceUnit.N.fromNewtons(1)).isOne();
        assertThat(ForceUnit.kip.fromNewtons(4_448.2216)).isEqualTo(1);
        assertThat(ForceUnit.lbf.fromNewtons(186.83)).isCloseTo(42, Offset.offset(0.5));
    }
    @Test
    void fromSymbol() {
        assertThrows(NullPointerException.class, () -> ForceUnit.fromSymbol(null));
        assertThat(ForceUnit.fromSymbol("foobar")).isNull();
        assertThat(ForceUnit.fromSymbol("n")).isSameAs(ForceUnit.N);
        assertThat(ForceUnit.fromSymbol("lTNf")).isSameAs(ForceUnit.ltnf);
        assertThat(ForceUnit.fromSymbol("Kn")).isSameAs(ForceUnit.kN);
    }
}
package com.ronreynolds.wooddb.etl.insidewood;

import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static com.ronreynolds.wooddb.etl.insidewood.IAWAFeatureCategory.HardwoodFeatureCategory;
import static com.ronreynolds.wooddb.etl.insidewood.IAWAFeatureCategory.SoftwoodFeatureCategory;
import static com.ronreynolds.wooddb.etl.insidewood.IAWAFeatureCategory.WoodType.ModernHardwood;
import static com.ronreynolds.wooddb.etl.insidewood.IAWAFeatureCategory.WoodType.ModernSoftwood;
import static org.assertj.core.api.Assertions.assertThat;

class IAWAFeatureMapTest {

    @Test
    void getSoftwoodFeatures() {
        IntStream.range(1, 26).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernSoftwood, id)).isSameAs(SoftwoodFeatureCategory.Distribution));
        IntStream.range(27, 32).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernSoftwood, id)).isSameAs(SoftwoodFeatureCategory.HeartwoodColor));
        IntStream.range(32, 34).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernSoftwood, id))
                        .isSameAs(SoftwoodFeatureCategory.HeartwoodVsSapwoodColor));
        assertThat(IAWAFeatureMap.getFeature(ModernSoftwood, 34)).isSameAs(SoftwoodFeatureCategory.HeartwoodStreaks);
        assertThat(IAWAFeatureMap.getFeature(ModernSoftwood, 35)).isSameAs(SoftwoodFeatureCategory.Odor);
        IntStream.range(49, 53).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernSoftwood, id)).isSameAs(SoftwoodFeatureCategory.TracheidLength));
        IntStream.range(61, 69).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernSoftwood, id))
                        .isSameAs(SoftwoodFeatureCategory.LongitudinalTracheidHelicalThickening));
        IntStream.range(90, 96).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernSoftwood, id)).isSameAs(SoftwoodFeatureCategory.CrossFieldPitting));
    }

    @Test
    void getHardwoodFeatures() {
        IntStream.range(1, 3).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernHardwood, id)).isSameAs(HardwoodFeatureCategory.GrowthRings));
        IntStream.range(3, 6).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernHardwood, id)).isSameAs(HardwoodFeatureCategory.VesselPorosity));
        IntStream.range(6, 9).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernHardwood, id)).isSameAs(HardwoodFeatureCategory.VesselArrangement));
        IntStream.range(9, 12).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernHardwood, id)).isSameAs(HardwoodFeatureCategory.VesselGrouping));
        assertThat(IAWAFeatureMap.getFeature(ModernHardwood, 12)).isSameAs(HardwoodFeatureCategory.VesselOutline);
        IntStream.range(13, 20).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernHardwood, id)).isSameAs(HardwoodFeatureCategory.VesselPerforation));
        IntStream.range(20, 29).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernHardwood, id)).isSameAs(HardwoodFeatureCategory.VesselPits));
        IntStream.range(96, 101).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernHardwood, id)).isSameAs(HardwoodFeatureCategory.RayWidth));
        IntStream.range(118, 124).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernHardwood, id)).isSameAs(HardwoodFeatureCategory.RaysStoried));
        IntStream.range(164, 189).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernHardwood, id)).isSameAs(HardwoodFeatureCategory.Distribution));
        IntStream.range(217, 222).forEach(id ->
                assertThat(IAWAFeatureMap.getFeature(ModernHardwood, id)).isSameAs(HardwoodFeatureCategory.Burn));
    }
}
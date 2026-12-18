package com.ronreynolds.wooddb.etl.insidewood;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public interface IAWAFeatureCategory {
    public enum HardwoodFeatureCategory implements IAWAFeatureCategory {
        GrowthRings(1, 2),
        VesselPorosity(3, 4, 5),
        VesselArrangement(6, 7, 8),
        VesselGrouping(9, 10, 11),
        VesselOutline(12),
        VesselPerforation(series(13, 19)),
        VesselPits(series(20, 28)),
        VesselVesturedPit(29),
        VesselRayPit(series(30, 35)),
        VesselHelical(36, 37, 38, 39),
        VesselLumina(series(40, 45)),
        VesselPerMM2(series(46, 51)),
        VesselLength(52, 53, 54, 55),
        VesselDeposits(56, 57, 58),
        Vesselless(59),
        TracheidVascular(60),
        FiberGround(61, 62, 63, 64),
        FiberSeptate(65, 66, 67),
        FiberWall(68, 69, 70),
        FiberLength(71, 72, 73, 74),
        ParenchymaAxial(75),
        ParenchymaAxialApotracheal(76, 77),
        ParenchymaAxialParatracheal(series(78, 84)),
        ParenchymaBanded(series(85, 89)),
        ParenchymaAxialCells(series(90, 95)),
        RayWidth(series(96, 100)),
        RayArregate(101),
        RayHeight(102),
        RayTwoSizes(103),
        RayCells(series(104, 109)),
        RaySheath(110),
        RayTile(111),
        RayPerforated(112),
        RayDisjunctive(113),
        RaysPerMM(114, 115, 116),
        Rayless(117),
        RaysStoried(series(118, 123)),
        SecretionOil(124, 125, 126),
        SecretionCanals(series(127, 131)),
        SecretionTubes(132),
        SecretionCambial(133, 134, 135),
        CrystalsPrismatic(series(136, 143)),
        CrystalsDruse(series(144, 148)),
        CrystalsOtherTypes(series(149, 153)),
        CrystalsOtherFeatures(series(154, 158)),
        Silica(series(159, 163)),
        Distribution(series(164, 188)),
        Habit(189, 190, 191),
        CommercialImportance(192),
        SpecificGravity(193, 194, 195),
        HeartwoodColor(series(196, 202)),
        Odor(203),
        FluoresceHeartwood(204),
        FluoresceWater(series(205, 209)),
        FluoresceEthanol(series(210, 214)),
        FrothTest(215),
        AzurolSTest(216),
        Burn(series(217, 221)),
        ;
        HardwoodFeatureCategory(Integer... featureIds) {
            this(List.of(featureIds));
        }
        HardwoodFeatureCategory(List<Integer> featureIds) {
            this.featureIds = featureIds;
            IAWAFeatureMap.addFeatures(WoodType.ModernHardwood, this, featureIds);
        }
        final List<Integer> featureIds;
    }

    public enum SoftwoodFeatureCategory implements IAWAFeatureCategory {
        Distribution(series(1, 25)),
        HeartwoodColor(series(26, 31)),
        HeartwoodVsSapwoodColor(32, 33),
        HeartwoodStreaks(34),
        Odor(35),
        AirDryDensityVsSG(36),
        AirDryDensity(37, 38, 39),
        GrowthRingBoundaries(40, 41),
        GrowthRingTransition(42, 43),
        TracheidPittingRadialWalls(44, 45),
        TracheidPittingArrangement(46, 47),
        TracheidDeposits(48),
        TracheidLength(49, 50, 51, 52),
        IntercellularSpaces(53),
        TracheidWallThickness(54, 55),
        TracheidTorus(56, 57),
        TracheidTorusExtensions(58),
        PitsWithNotchedBorders(59),
        WartyLayer(60),
        LongitudinalTracheidHelicalThickening(series(61, 68)),
        RayTracheidHelicalThickening(69, 70),
        CallitroidThickening(71),
        AxialParenchyma(72, 73, 74, 75),
        TransverseEndWalls(76, 77, 78),
        RayTracheids(79, 80),
        RayTracheidCellWalls(81, 82, 83),
        RayTracheidPitBorders(84),
        RayParenchymaCellEndWalls(85, 86),
        RayParenchymaCellHorizontalWalls(87, 88),
        Indentures(89),
        CrossFieldPitting(series(90, 95)),
        PitsPerCrossField(series(96, 100)),
        RaySize(101),
        RayHeight(series(102, 105)),
        FusiformRayHeight(106),
        RayWidth(107, 108),
        IntercellularCanalsAxial(109),
        IntercellularCanalsRadial(110),
        TraumaticCanals(111),
        IntercellularCanalDiameter(112, 113, 114, 115),
        IntercellularCanalEpithelialCells(116, 117),
        Crystals(118),
        CrystalType(119, 120, 121),
        CrystalLocation(122, 123, 124);

        SoftwoodFeatureCategory(Integer... featureIds) {
            this(List.of(featureIds));
        }
        SoftwoodFeatureCategory(List<Integer> featureIds) {
            this.featureIds = featureIds;
            IAWAFeatureMap.addFeatures(WoodType.ModernSoftwood, this, featureIds);
        }

        final List<Integer> featureIds;
    }

    public enum WoodType {
        ModernSoftwood,
        ModernHardwood;
    }

    /**
     * @param min starting value
     * @param max stopping value (included)
     * @return List of the numbers min to max (inclusive of both)
     */
    private static List<Integer> series(int min, int max) {
        return IntStream.range(min, max + 1).collect(ArrayList::new, List::add, List::addAll);
    }
}

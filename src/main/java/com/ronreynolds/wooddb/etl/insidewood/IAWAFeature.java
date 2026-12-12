package com.ronreynolds.wooddb.etl.insidewood;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public class IAWAFeature {
    enum HardwoodFeatureCategory {
        GrowthRings("Growth rings distinct", 1, 2),
        VesselPorosity("Vessel porosity", 3, 4, 5),
        VesselArrangement("Vessel arrangement", 6, 7, 8),
        VesselGrouping("Vessel grouping", 9, 10, 11),
        VesselOutline("Vessel outline", 12),
        VesselPerforation("Perforation plate", series(13, 19)),
        VesselPits("Intervessel pit arrangement and size", series(20, 28)),
        VesselVesturedPit("Vestured pit", 29),
        VesselRayPit("Vessel–ray pitting", series(30, 35)),
        VesselHelical("Helical thickening", 36, 37, 38, 39),
        VesselLumina("Vessel lumina mean tangential diameter", series(40, 45)),
        VesselPerMM2("Vessel per square millimeter", series(46, 51)),
        VesselLength("Vessel mean element length", 52, 53, 54, 55),
        VesselDeposits("Vessel deposits", 56, 57, 58),
        Vesselless("Vesselless", 59),
        TracheidVascular("Tracheid vascular/vasicentric", 60),
        FiberGround("Ground tissue fiber", 61, 62, 63, 64),
        FiberSeptate("Septate fibre and parenchyma-like fibre band", 65, 66, 67),
        FiberWall("Fibre wall thickness", 68, 69, 70),
        FiberLength("Mean fiber length", 71, 72, 73, 74),
        ParenchymaAxial("Axial parenchyma", 75),
        ParenchymaAxialApotracheal("Apotracheal axial parenchyma", 76, 77),
        ParenchymaAxialParatracheal("Paratracheal axial parenchyma", series(78, 84)),
        ParenchymaBanded("Banded parenchyma", series(85, 89)),
        ParenchymaAxialCells("Axial parenchyma cell type/strand length", series(90, 95)),
        RayWidth("Ray width", series(96, 100)),
        RayArregate("Aggregate rays", 101),
        RayHeight("Ray heigth", 102),
        RayTwoSizes("Rays of two distinct sizes", 103),
        RayCells("Ray cellular composition", series(104, 109)),
        RaySheath("Sheath cell", 110),
        RayTile("Tile cell", 111),
        RayPerforated("Perforated ray cell", 112),
        RayDisjunctive("Disjunctive ray parenchyma cell wall", 113),
        RaysPerMM("Rays per millimetre", 114, 115, 116),
        Rayless("Wood rayless", 117),
        RaysStoried("Storied structure", series(118, 123)),
        SecretionOil("Oil and mucilage cells", 124, 125, 126),
        SecretionCanals("Intercellular canals", series(127, 131)),
        SecretionTubes("Tubes / tubules", 132),
        SecretionCambial("Cambial variants", 133, 134, 135),
        CrystalsPrismatic("Prismatic crystals", series(136, 143)),
        CrystalsDruse("Druse", series(144, 148)),
        CrystalsOtherTypes("Other crystal types", series(149, 153)),
        CrystalsOtherFeatures("Other diagnostic crystal features", series(154, 158)),
        Silica("Silica", series(159, 163)),
        Distibution("Geographical distribution", series(164, 188)),
        Habit("Habit", 189, 190, 191),
        Commerce("Wood of commercial importance", 192),
        SpecificGravity("Specific gravity", 193, 194, 195),
        HeartwoodColor("Heartwood color", series(196, 202)),
        Odor("Odor", 203),
        FluoresceHeartwood("Heartwood fluorescence", 204),
        FluoresceWater("Fluorescence, water", series(205, 209)),
        FluoresceEthanol("Fluorescence, ethanol", series(210, 214)),
        Froth("Froth test", 215),
        AzurolS("Chrome Azurol-S test", 216),
        Burn("Burning splinter test", series(217, 221)),
        ;
        HardwoodFeatureCategory(String desc, Integer... featureIds) {
            this(desc, List.of(featureIds));
        }
        HardwoodFeatureCategory(String desc, List<Integer> featureIds) {
            this.description = desc;
            this.featureIds = featureIds;
        }
        final String        description;
        final List<Integer> featureIds;
    }

    enum SoftwoodFeatureCategory {
        Distribution("Geographical distribution", series(1, 25)),
        HeartwoodColor("Heartwood color", series(26, 31)),
        HeartwoodVsSapwoodColor("Heartwood vs sapwood color", 32, 33),
        HeartwoodStreaks("Heartwood streaks", 34),
        Odor("Distinct odor", 35),
        AirDryDensityVsSG("Average air-dry density / basic SG", 36),
        AirDryDensity("Average air-dry density", 37, 38, 39),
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

        SoftwoodFeatureCategory(String desc, List<Integer> featureIds) {
            this.description = desc != null ? desc : name();
            this.featureIds = featureIds;
        }
        SoftwoodFeatureCategory(String desc, Integer... featureIds) {
            this(desc, List.of(featureIds));
        }
        SoftwoodFeatureCategory(Integer... featureIds) {
            this(null, featureIds);
        }
        SoftwoodFeatureCategory(List<Integer> featureIds) {
            this(null, featureIds);
        }

        final String        description;
        final List<Integer> featureIds;
    }

    /**
     * @param min starting value
     * @param max stopping value (included)
     * @return List of the numbers min to max (inclusive of both)
     */
    static List<Integer> series(int min, int max) {
        return IntStream.range(min, max + 1).collect(ArrayList::new, List::add, List::addAll);
    }
}

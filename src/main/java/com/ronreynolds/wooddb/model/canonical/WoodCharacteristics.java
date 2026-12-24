package com.ronreynolds.wooddb.model.canonical;

/**
 * based on the classification key in <a href="https://research.fs.usda.gov/download/treesearch/64547.pdf">Identification of
 * Central American, Mexican, and Caribbean Woods</a>
 * <br/>
 * one concern is this contains hardwood properties that don't apply to softwood (and vice versa);
 * might want to create 2 types to save on wasted ref space
 * <br/>
 *
 * @param type                     is the type of wood product (hardwood, softwood, monocot)
 * @param resinCanals              whether or not resin canals are visible (softwood only)
 * @param growthRingTransition     whether growth-ring transitions are easy to see (softwood?)
 * @param axialParenchyma          whether axial parenchyma can be seen
 * @param growthRings              whether growth-ring boundaries can be seen
 * @param vesselArrangement        how the vessels are arranged (hardwood only)
 * @param vesselContents           whether the vessels contain stuff (hardwood only)
 * @param vesselSize               whether the vessels are large or small (hardwood only)
 * @param rays                     whether rays are visible (hardwood only?)
 * @param growthRingsPerCentimeter how many growth-rings there are per cm measured radially
 */
public record WoodCharacteristics(
        WoodType type,
        boolean resinCanals,
        GrowthRingTransition growthRingTransition,
        ParenchymaType axialParenchyma,
        RingType growthRings,
        VesselArrangement vesselArrangement,
        VesselContents vesselContents,
        VesselSize vesselSize,
        RayType rays,
        Quantity growthRingsPerCentimeter
) {
}


package com.ronreynolds.wooddb.model.wooddatabase;

/**
 * URLs or paths to the 2 best images for macroscopic ID; other images TBD
 */
public record WoodImages(
        String endGrainImage,
        String endGrain10xImage,
        String edgeGrainImage) {
    // backwards-compat ctor
    public WoodImages(String endgrain, String endgrain10x) {
        this(endgrain, endgrain10x, null);
    }
}

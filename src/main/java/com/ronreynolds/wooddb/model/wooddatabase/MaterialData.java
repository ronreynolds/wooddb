package com.ronreynolds.wooddb.model.wooddatabase;

/**
 * based on the wood-database list of fields
 */
public record MaterialData(
        String averageDryWeight,
        String specificGravity,
        String jankaHardness,
        String ruptureModulus,
        String elasticModulus,
        String crushingStrength,
        String shrinkage) {
}

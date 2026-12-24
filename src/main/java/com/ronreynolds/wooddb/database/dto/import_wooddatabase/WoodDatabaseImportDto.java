package com.ronreynolds.wooddb.database.dto.import_wooddatabase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/* import_wooddatabase.wooddatabase_import */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WoodDatabaseImportDto {
    int    importId;
    String latinBinomial;
    String woodDatabaseUrl;
    String imageUrl;
    String commonName;
    String binomial;
    String commonNamesJson;
    String distribution;
    String treeSize;
    String colorAndAppearance;
    String grainAndTexture;
    String rotResistance;
    String workability;
    String odor;
    String allergiesAndToxicity;
    String pricingAndAvailability;
    String sustainability;
    String commonUses;
    String comments;
    String endGrainImage;
    String endGrain10xImage;
    String edgeGrainImage;
    String averageDryWeight;
    String specificGravity;
    String jankaHardness;
    String ruptureModulus;
    String elasticModulus;
    String crushingStrength;
    String shrinkage;
    String porosity;
    String arrangement;
    String vessels;
    String parenchyma;
    String rays;
    String lookalikes;
    String notes;
}

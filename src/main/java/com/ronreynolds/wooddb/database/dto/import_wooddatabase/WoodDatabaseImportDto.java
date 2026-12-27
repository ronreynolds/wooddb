package com.ronreynolds.wooddb.database.dto.import_wooddatabase;

import com.ronreynolds.util.jackson.ObjectMappers;
import com.ronreynolds.wooddb.model.wooddatabase.CombinedWoodData;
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

    /**
     * create a DTO from the model used in the Yaml source file
     */
    public WoodDatabaseImportDto(CombinedWoodData source) {
        this.latinBinomial = source.scientificName();
        this.woodDatabaseUrl = source.basicData().pageUrl();
        this.imageUrl = source.basicData().imageUrl();
        this.commonName = source.basicData().commonName();
        this.binomial = source.basicData().binomial();
        this.commonNamesJson = ObjectMappers.toCompactJson(source.commonNamesArray());
        this.distribution = source.metaData().distribution();
        this.treeSize = source.metaData().treeSize();
        this.colorAndAppearance = source.metaData().colorAndAppearance();
        this.grainAndTexture = source.metaData().grainAndTexture();
        this.rotResistance = source.metaData().rotResistance();
        this.workability = source.metaData().workability();
        this.odor = source.metaData().odor();
        this.allergiesAndToxicity = source.metaData().allergiesAndToxicity();
        this.pricingAndAvailability = source.metaData().pricingAndAvailability();
        this.sustainability = source.metaData().sustainability();
        this.commonUses = source.metaData().commonUses();
        this.comments = source.metaData().comments();
        this.endGrainImage = source.images().endGrainImage();
        this.endGrain10xImage = source.images().endGrain10xImage();
        this.edgeGrainImage = source.images().edgeGrainImage();
        this.averageDryWeight = source.materialData().averageDryWeight();
        this.specificGravity = source.materialData().specificGravity();
        this.jankaHardness = source.materialData().jankaHardness();
        this.ruptureModulus = source.materialData().ruptureModulus();
        this.elasticModulus = source.materialData().elasticModulus();
        this.crushingStrength = source.materialData().crushingStrength();
        this.shrinkage = source.materialData().shrinkage();
        this.notes = source.macroscopic().notes();
        this.lookalikes = source.macroscopic().lookalikes();
        this.porosity = source.macroscopic().porosity();
        this.arrangement = source.macroscopic().arrangement();
        this.vessels = source.macroscopic().vessels();
        this.parenchyma = source.macroscopic().parenchyma();
        this.rays = source.macroscopic().rays();
    }
}

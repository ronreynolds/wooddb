package com.ronreynolds.wooddb.dataimporter;

import com.ronreynolds.util.commandline.CommandLines;
import com.ronreynolds.util.jackson.ObjectMappers;
import com.ronreynolds.util.jdbi.JdbiUtils;
import com.ronreynolds.wooddb.database.dao.ImportWoodDatabaseDao;
import com.ronreynolds.wooddb.database.dto.import_wooddatabase.WoodDatabaseImportDto;
import com.ronreynolds.wooddb.model.wooddatabase.CombinedWoodData;
import lombok.CustomLog;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * imports the combined-wood-data YAML file into a database table for subsequent processing into a relational schema
 */
@CustomLog
public class WoodDatabaseImporter {
    private static final String COMBINED_WOOD_DATA = "combined-wood-data.yaml";

    public static void main(String[] args) throws IOException {
        // gather cmd-line args (bound to a thread-local map for easy access throughout the app)
        CommandLines.argsToMap(args);
        if (CommandLines.getOrDefault("help", false)) {
            System.out.println("""
                        imports the combined-wood-data.yaml file into a database table for subsequent processing
                        ARGS:
                        --help           : print this help message
                        --truncate       : truncate import table before import (default: false)
                        --woodData <path>: path to the combined-wood-data.yaml file (default: combined-wood-data.yaml)
                        --logSizes       : log the size of each record's fields before inserting (default: false)
                    """);

            return;
        }

        boolean truncateBeforeImport = CommandLines.getOrDefault("truncate", false);
        String  combinedWoodDataPath = CommandLines.getOrDefault("woodData", COMBINED_WOOD_DATA);

        File                   combinedWoodDataFile = new File(combinedWoodDataPath);
        List<CombinedWoodData> woodDataList         = CombinedWoodData.loadYaml(combinedWoodDataFile);
        log.info("loaded {} wood data records from {}", woodDataList.size(), combinedWoodDataFile.getAbsolutePath());

        ImportWoodDatabaseDao importWood = ImportWoodDatabaseDao.get();

        if (truncateBeforeImport) {
            log.info("truncating import table before import");
            importWood.truncateImportTable();
        }

        try {
            List<WoodDatabaseImportDto> dtos               = woodDataList.stream().map(WoodDatabaseImporter::createDto).toList();
            int[]                       updateCountsPerRow = importWood.insertImportRecords(dtos);
            log.info("batch-inserted {} records", JdbiUtils.nonZeroCount(updateCountsPerRow));
        } catch (Exception ex) {
            log.error("JDBI failure - {}", ex, ex);
        }
    }

    static WoodDatabaseImportDto createDto(CombinedWoodData source) {
        String scientificName         = source.scientificName();
        String woodDatabaseUrl        = source.basicData().pageUrl();
        String imageUrl               = source.basicData().imageUrl();
        String commonName             = source.basicData().commonName();
        String binomial               = source.basicData().binomial();
        String commonNamesJson        = ObjectMappers.toCompactJson(source.commonNamesArray());
        String distribution           = source.metaData().distribution();
        String treeSize               = source.metaData().treeSize();
        String colorAndAppearance     = source.metaData().colorAndAppearance();
        String grainAndTexture        = source.metaData().grainAndTexture();
        String rotResistance          = source.metaData().rotResistance();
        String workability            = source.metaData().workability();
        String odor                   = source.metaData().odor();
        String allergiesAndToxicity   = source.metaData().allergiesAndToxicity();
        String pricingAndAvailability = source.metaData().pricingAndAvailability();
        String sustainability         = source.metaData().sustainability();
        String commonUses             = source.metaData().commonUses();
        String comments               = source.metaData().comments();
        String endGrainImage          = source.images().endGrainImage();
        String endGrain10xImage       = source.images().endGrain10xImage();
        String edgeGrainImage         = source.images().edgeGrainImage();
        String averageDryWeight       = source.materialData().averageDryWeight();
        String specificGravity        = source.materialData().specificGravity();
        String jankaHardness          = source.materialData().jankaHardness();
        String ruptureModulus         = source.materialData().ruptureModulus();
        String elasticModulus         = source.materialData().elasticModulus();
        String crushingStrength       = source.materialData().crushingStrength();
        String shrinkage              = source.materialData().shrinkage();
        String notes                  = source.macroscopic().notes();
        String lookalikes             = source.macroscopic().lookalikes();
        String porosity               = source.macroscopic().porosity();
        String arrangement            = source.macroscopic().arrangement();
        String vessels                = source.macroscopic().vessels();
        String parenchyma             = source.macroscopic().parenchyma();
        String rays                   = source.macroscopic().rays();

        if (CommandLines.getOrDefault("logSizes", false)) {
            log.info("lengths for {}:\nscientificName:{} woodDatabaseUrl:{} imageUrl:{} commonName:{} " +
                            "binomial:{} " +
                            "commonNamesJson:{} distribution:{} treeSize:{} colorAndAppearance:{} grainAndTexture:{} " +
                            "rotResistance:{} workability:{} odor:{} allergiesAndToxicity:{} pricingAndAvailability:{} " +
                            "sustainability:{} commonUses:{} comments:{} endGrainImage:{} endGrain10xImage:{} " +
                            "edgeGrainImage:{} averageDryWeight:{} specificGravity:{} jankaHardness:{} " +
                            "ruptureModulus:{} " +
                            "elasticModulus:{} crushingStrength:{} shrinkage:{} porosity:{} arrangement:{} vessels:{} " +
                            "parenchyma:{} rays:{} lookalikes:{} notes:{}",
                    scientificName, length(scientificName), length(woodDatabaseUrl), length(imageUrl),
                    length(commonName), length(binomial), length(commonNamesJson), length(distribution), length(treeSize),
                    length(colorAndAppearance), length(grainAndTexture), length(rotResistance), length(workability),
                    length(odor), length(allergiesAndToxicity), length(pricingAndAvailability), length(sustainability),
                    length(commonUses), length(comments), length(endGrainImage), length(endGrain10xImage),
                    length(edgeGrainImage), length(averageDryWeight), length(specificGravity), length(jankaHardness),
                    length(ruptureModulus), length(elasticModulus), length(crushingStrength), length(shrinkage),
                    length(porosity), length(arrangement), length(vessels), length(parenchyma), length(rays),
                    length(lookalikes), length(notes));
        }
        return new WoodDatabaseImportDto(0, scientificName, woodDatabaseUrl, imageUrl, commonName, binomial, commonNamesJson,
                distribution, treeSize, colorAndAppearance, grainAndTexture, rotResistance, workability, odor,
                allergiesAndToxicity, pricingAndAvailability, sustainability, commonUses, comments, endGrainImage,
                endGrain10xImage, edgeGrainImage, averageDryWeight, specificGravity, jankaHardness, ruptureModulus,
                elasticModulus, crushingStrength, shrinkage, porosity, arrangement, vessels, parenchyma, rays, lookalikes, notes);
    }

    private static Integer length(final CharSequence cs) {
        return cs == null ? null : cs.length();
    }
}
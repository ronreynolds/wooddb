package com.ronreynolds.wooddb.database.dao;

import com.ronreynolds.util.jdbi.DB;
import com.ronreynolds.wooddb.database.dto.import_wooddatabase.WoodDatabaseImportDto;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlBatch;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;

@RegisterBeanMapper(WoodDatabaseImportDto.class)
public interface ImportWoodDatabaseDao {
    static ImportWoodDatabaseDao get() {
        return DB.import_wooddatabase.get(ImportWoodDatabaseDao.class);
    }

    @SqlUpdate("truncate table wooddatabase_import")
    void truncateImportTable();

    // we use "insert ignore" because woodDatabaseUrl has a unique constraint on it to prevent dupes
    @SqlBatch("insert ignore into wooddatabase_import (" +
            "latinBinomial, woodDatabaseUrl, imageUrl, commonName, binomial, commonNamesJson, distribution, treeSize, " +
            "colorAndAppearance, grainAndTexture, rotResistance, workability, odor, allergiesAndToxicity, " +
            "pricingAndAvailability, sustainability, commonUses, comments, endGrainImage, endGrain10xImage, edgeGrainImage, " +
            "averageDryWeight, specificGravity, jankaHardness, ruptureModulus, elasticModulus, crushingStrength, shrinkage, " +
            "porosity, arrangement, vessels, parenchyma, rays, lookalikes, notes) values (" +
            ":latinBinomial, :woodDatabaseUrl, :imageUrl, :commonName, :binomial, :commonNamesJson, :distribution, :treeSize, " +
            ":colorAndAppearance, :grainAndTexture, :rotResistance, :workability, :odor, :allergiesAndToxicity," +
            ":pricingAndAvailability, :sustainability, :commonUses, :comments, :endGrainImage, :endGrain10xImage, " +
            ":edgeGrainImage, :averageDryWeight, :specificGravity, :jankaHardness, :ruptureModulus, :elasticModulus, " +
            ":crushingStrength, :shrinkage, :porosity, :arrangement, :vessels, :parenchyma, :rays, :lookalikes, :notes)")
    int[] insertImportRecords(@BindBean("records") List<WoodDatabaseImportDto> records);
}

package com.ronreynolds.wooddb.dataimporter;

import com.ronreynolds.util.commandline.CommandLines;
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
            List<WoodDatabaseImportDto> dtos               = woodDataList.stream().map(WoodDatabaseImportDto::new).toList();
            int[]                       updateCountsPerRow = importWood.insertImportRecords(dtos);
            log.info("batch-inserted {} records", JdbiUtils.nonZeroCount(updateCountsPerRow));
        } catch (Exception ex) {
            log.error("JDBI failure - {}", ex, ex);
        }
    }
}
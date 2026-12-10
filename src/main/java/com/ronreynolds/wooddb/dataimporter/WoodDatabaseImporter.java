package com.ronreynolds.wooddb.dataimporter;

import com.ronreynolds.util.commandline.CommandLines;
import com.ronreynolds.util.jdbi.JdbiUtils;
import com.ronreynolds.wooddb.data.wooddatabase.CombinedWoodData;
import lombok.extern.slf4j.Slf4j;
import org.jdbi.v3.core.Jdbi;

import java.io.File;
import java.io.IOException;

import static com.ronreynolds.wooddb.database.wooddatabase.DbTables.woodYamlImport;

/**
 * imports the combined-wood-data YAML file into a database table for subsequent processing into a relational schema
 */
@Slf4j
public class WoodDatabaseImporter {
    private static final String COMBINED_WOOD_DATA = "combined-wood-data.yaml";
    private static final int    DEFAULT_BATCH_SIZE = 1;

    public static void main(String[] args) throws IOException {
        // gather cmd-line args (bound to a thread-local map for easy access throughout the app)
        CommandLines.argsToMap(args);
        if (CommandLines.getOrDefault("help", false)) {
            System.out.println("""
                        imports the combined-wood-data.yaml file into a database table for subsequent processing
                        ARGS:
                        --help           : print this help message
                        --truncate       : truncate import table before import (default: false)
                        --batchSize <n>  : number of records to add in a single batch (default: 1)
                        --woodData <path>: path to the combined-wood-data.yaml file (default: combined-wood-data.yaml)
                        --logSizes       : log the size of each record's fields before inserting (default: false)
                    """);

            return;
        }

        boolean truncateBeforeImport = CommandLines.getOrDefault("truncate", false);
        int     maxBatchSize         = CommandLines.getOrDefault("batchSize", DEFAULT_BATCH_SIZE);
        String  combinedWoodDataPath = CommandLines.getOrDefault("woodData", COMBINED_WOOD_DATA);

        File combinedWoodDataFile = new File(combinedWoodDataPath);
        var  woodDataList         = CombinedWoodData.loadYaml(combinedWoodDataFile);
        log.info("loaded {} wood data records from {}", woodDataList.size(), combinedWoodDataFile.getAbsolutePath());

        Jdbi jdbi = Jdbi.create(System.getenv("WOOD_DB_URL"), System.getenv("WOOD_DB_USER"), System.getenv("WOOD_DB_PASSWORD"));
        log.info("connected to database");

        if (truncateBeforeImport) {
            log.info("truncating {} table before import", woodYamlImport.tableName());
            jdbi.useHandle(handle -> handle.execute("truncate table " + woodYamlImport.tableName()));
        }

        try {
            jdbi.useHandle(handle -> {
                JdbiUtils.batchThis(handle, woodYamlImport::prepareBatchInsert, woodDataList, woodYamlImport::bindToBatch,
                        null, maxBatchSize);
            });
        } catch (Exception ex) {
            log.error("JDBI failure - {}", ex, ex);
        }
    }
}
package com.ronreynolds.wooddb.importer;

import com.google.common.base.Preconditions;
import com.google.common.io.Files;
import com.ronreynolds.util.commandline.CommandLines;
import com.ronreynolds.util.regex.Regexs;
import com.ronreynolds.wooddb.data.insidewood.FeatureKey;
import com.ronreynolds.wooddb.data.insidewood.FeatureStatus;
import com.ronreynolds.wooddb.data.insidewood.InsideWoodRecord;
import com.ronreynolds.wooddb.data.insidewood.InsideWoodType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.jdbi.v3.core.Jdbi;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
public class InsideWoodImporter {
    public static void main(String[] args) throws IOException {
        // gather cmd-line args (bound to a thread-local map for easy access throughout the app)
        CommandLines.argsToMap(args);
        if (CommandLines.getOrDefault("help", false)) {
            System.out.println("""
                        imports a insidewood tsv file's contents into the insidewood database tables for subsequent processing
                        ARGS:
                        --help          : print this help message
                        --batchSize=<n> : number of records to add in a single batch (default: 100)
                        --input=<path>  : path to the insidewood tsv file
                        --logSizes      : log the size of each record's fields before inserting (default: false)
                    """);
            return;
        }

        log.debug("arg-map:{}", CommandLines.argsToMap(args));

        String inputPath = CommandLines.getOptional("input")
                .orElseThrow(() -> new IllegalArgumentException("input path is required"));

        int  maxBatchSize  = CommandLines.getOrDefault("batchSize", 100);
        File insideWoodTsv = new File(inputPath);
        Preconditions.checkState(insideWoodTsv.exists(), "tsv file does not exist: %s", insideWoodTsv.getAbsolutePath());
        Preconditions.checkState(insideWoodTsv.canRead(), "tsv file can't be read: %s", insideWoodTsv.getAbsolutePath());

        Map<FeatureKey, String> featureMap = readFeatureMap(insideWoodTsv);
        List<InsideWoodRecord>  records    = readRecords(insideWoodTsv);

        Jdbi jdbi = Jdbi.create(System.getenv("WOOD_DB_URL"), System.getenv("WOOD_DB_USER"), System.getenv("WOOD_DB_PASSWORD"));
        log.info("connected to database");

        // first ensure all the features exist in the database
        insertRecords(jdbi, featureMap, records, maxBatchSize);
    }

    private static final Pattern TAB_PATTERN            = Pattern.compile("\\t");
    private static final Pattern FEATURE_PATTERN        = Pattern.compile("^(\\d+)(MH|MS|FH|FS)? - (.+)$");
    private static final Pattern LINK_PATTERN           = Pattern.compile("^\"=HYPERLINK\\(\"\"([^\"]+).*$");
    private static final Pattern FEATURE_STATUS_PATTERN = Pattern.compile("^(\\d+)([v?])?");
    static Map<FeatureKey, String> readFeatureMap(File tsvFile) throws IOException {
        String firstLine = Files.asCharSource(tsvFile, StandardCharsets.UTF_8).readFirstLine();
        Preconditions.checkState(StringUtils.isNotBlank(firstLine), "no first line in %s", tsvFile.getAbsolutePath());
        String[] parts = TAB_PATTERN.split(firstLine);
        // ignore first 5 columns (Type of Wood,Link To Description,Taxa,Search Criteria,Mismatches);
        // the rest are features in the format "featureName[woodTypeCode] - featureDescription"

        Map<FeatureKey, String> featureMap = new HashMap<>();
        for (int i = 5; i < parts.length; i++) {
            String featureDescription = parts[i];
            var    matcher            = FEATURE_PATTERN.matcher(featureDescription);
            if (matcher.matches()) {
                int    featureId   = Integer.parseInt(matcher.group(1));
                String woodType    = matcher.group(2) != null ? matcher.group(2) : "";
                String description = matcher.group(3);
                featureMap.put(new FeatureKey(InsideWoodType.fromCode(woodType), featureId), description);
            } else {
                log.warn("feature '{}' does not match expected pattern", featureDescription);
            }
        }
        log.info("read {} features from {}", featureMap.size(), tsvFile.getAbsolutePath());
        return featureMap;
    }

    static List<InsideWoodRecord> readRecords(File tsvFile) throws IOException {
        final AtomicBoolean firstLine = new AtomicBoolean(true);
        List<InsideWoodRecord> result = Files.asCharSource(tsvFile, StandardCharsets.UTF_8).lines()
                .filter(line -> !firstLine.get() || !firstLine.compareAndSet(true, false)) // skip the first line
                .map(line -> {
                    String[]                              parts         = TAB_PATTERN.split(line);
                    InsideWoodType                        woodType      = InsideWoodType.fromDisplayName(parts[0]);
                    String                                insideWoodUrl =
                            Regexs.getGroupIfMatches(LINK_PATTERN, parts[1], 1).orElse(null);
                    String                                taxon         = parts[2].replace("\"", "");  // strip
                    // leading/trailing quotes
                    List<Pair<FeatureKey, FeatureStatus>> featureList   = new ArrayList<>();
                    // parts 3 and 4 are about the search criteria and mismatches
                    for (int col = 5; col < parts.length; ++col) {
                        String featureData = parts[col];
                        if (StringUtils.isBlank(featureData)) continue;
                        Matcher matcher = FEATURE_STATUS_PATTERN.matcher(featureData);
                        Preconditions.checkArgument(matcher.matches(), "part doesn't match expected pattern: %s", featureData);
                        int           featureNumber = Integer.parseInt(matcher.group(1));
                        FeatureKey    featureKey    = new FeatureKey(woodType, featureNumber);
                        FeatureStatus featureStatus = FeatureStatus.fromCode(matcher.group(2));
                        featureList.add(Pair.of(featureKey, featureStatus));
                    }
                    return new InsideWoodRecord(woodType, insideWoodUrl, taxon, featureList);
                })
                .toList();
        log.info("read {} records from {}", result.size(), tsvFile.getAbsolutePath());
        return result;
    }

    static void insertRecords(Jdbi jdbi, Map<FeatureKey, String> featureMap, List<InsideWoodRecord> records, int maxBatchSize) {
        featureMap.forEach((key, desc) -> log.info("{}/{} = {}", key.type(), key.featureNumber(), desc));

        for (int x = 0; x < 10; ++x) {
            InsideWoodRecord record = records.get(x);
            String features =
                    record.features().stream()
                            .map((pair) -> featureMap.get(pair.getKey()) + " " + pair.getValue())
                            .collect(Collectors.joining(","));
            log.info("taxon:{} features:{}", record.taxon(), features);
        }
/*
        // then insert the records into the import table
        jdbi.useHandle(handle -> {
            // use replace-into to avoid duplicate key errors if we re-run the import
            PreparedBatch batch     = DbTables.woodYamlImport.prepareBatchInsert(handle);
            int           batchSize = 0;
            for (CombinedWoodData item : woodDataList) {
                log.info("adding {} to batch", item.scientificName());
                DbTables.woodYamlImport.bindToBatch(batch, item);
                if (++batchSize == maxBatchSize) {
                    log.info("inserting batch of {}", batch.size());
                    try {
                        batch.execute();
                    } catch (Exception sex) {
                        // logging item here is misleading; it's part of a batch that failed and not necessarily the cause
                        log.error("failure: {}", sex, sex);
                        throw sex;  // leave it fatal
                    }
                    batchSize = 0;
                }
            }
            if (batchSize > 0) {
                log.info("inserting final batch of {}", batch.size());
                batch.execute();
            }
        });
*/

    }
}

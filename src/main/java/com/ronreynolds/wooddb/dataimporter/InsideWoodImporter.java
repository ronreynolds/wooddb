package com.ronreynolds.wooddb.dataimporter;

import com.google.common.base.Preconditions;
import com.google.common.io.Files;
import com.ronreynolds.util.commandline.CommandLines;
import com.ronreynolds.util.jdbi.JdbiUtils;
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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
public class InsideWoodImporter {
    private static final String  INSIDEWOOD_IMPORT_DB   = "jdbc:mariadb://localhost/insidewood_import_db";
    private static final Pattern TAB_PATTERN            = Pattern.compile("\\t");
    private static final Pattern FEATURE_PATTERN        = Pattern.compile("^(\\d+)(MH|MS|FH|FS)? - (.+)$");
    private static final Pattern LINK_PATTERN           = Pattern.compile("^\"=HYPERLINK\\(\"\"([^\"]+).*$");
    private static final Pattern FEATURE_STATUS_PATTERN = Pattern.compile("^(\\d+)([v?])?");
    private static       boolean debug                  = false;

    public static void main(String[] args) throws Exception {
        // gather cmd-line args (bound to a thread-local map for easy access throughout the app)
        CommandLines.argsToMap(args);
        if (CommandLines.getOrDefault("help", false)) {
            System.out.println("""
                        imports a insidewood tsv file's contents into the insidewood database tables for subsequent processing
                        ARGS:
                        --help          : print this help message
                        --batchSize=<n> : number of records to add in a single batch (default: 100)
                        --input=<path>  : path to the insidewood tsv file
                        --debug         : enable more verbose logging (default: false)
                    """);
            return;
        }

        log.debug("arg-map:{}", CommandLines.argsToMap(args));

        String inputPath = CommandLines.getOptional("input")
                .orElseThrow(() -> new IllegalArgumentException("input path is required"));

        int maxBatchSize = CommandLines.getOrDefault("batchSize", 100);
        debug = CommandLines.getOrDefault("debug", false);

        File insideWoodTsv = new File(inputPath);
        Preconditions.checkState(insideWoodTsv.exists(), "tsv file does not exist: %s", insideWoodTsv.getAbsolutePath());
        Preconditions.checkState(insideWoodTsv.canRead(), "tsv file can't be read: %s", insideWoodTsv.getAbsolutePath());

        Map<FeatureKey, String> featureMap = readFeatureMap(insideWoodTsv);
        List<InsideWoodRecord>  records    = readRecords(insideWoodTsv);

        Jdbi jdbi = Jdbi.create(INSIDEWOOD_IMPORT_DB, System.getenv("WOOD_DB_USER"), System.getenv("WOOD_DB_PASSWORD"));
        log.info("connected to database");

        // first ensure all the features exist in the database
        insertRecords(jdbi, featureMap, records, maxBatchSize);
    }

    static Map<FeatureKey, String> readFeatureMap(File tsvFile) throws IOException {
        String firstLine = Files.asCharSource(tsvFile, StandardCharsets.UTF_8).readFirstLine();
        Preconditions.checkState(StringUtils.isNotBlank(firstLine), "no first line in %s", tsvFile.getAbsolutePath());
        String[] parts = TAB_PATTERN.split(firstLine);
        // ignore first 5 columns (Type of Wood,Link To Description,Taxa,Search Criteria,Mismatches);
        // the rest are features in the format "featureName[woodTypeCode] - featureDescription"

        Map<FeatureKey, String> featureMap           = new HashMap<>();
        int                     maxDescriptionLength = 0;
        for (int i = 5; i < parts.length; i++) {
            String featureDescription = parts[i];
            var    matcher            = FEATURE_PATTERN.matcher(featureDescription);
            if (matcher.matches()) {
                int    featureId   = Integer.parseInt(matcher.group(1));
                String woodType    = matcher.group(2) != null ? matcher.group(2) : "";
                String description = matcher.group(3);
                featureMap.put(new FeatureKey(InsideWoodType.fromCode(woodType), featureId), description);
                maxDescriptionLength = Math.max(maxDescriptionLength, description.length());
            } else {
                log.warn("feature '{}' does not match expected pattern", featureDescription);
            }
        }
        log.info("read {} features from {}; max-desc len:{}", featureMap.size(), tsvFile.getAbsolutePath(), maxDescriptionLength);
        return featureMap;
    }

    static List<InsideWoodRecord> readRecords(File tsvFile) throws IOException {
        final AtomicBoolean firstLine      = new AtomicBoolean(true);
        final AtomicInteger maxTaxonLength = new AtomicInteger();
        final AtomicInteger maxUrlLength   = new AtomicInteger();
        final Set<String> taxonSet = new HashSet<>();

        List<InsideWoodRecord> result = Files.asCharSource(tsvFile, StandardCharsets.UTF_8).lines()
                .filter(line -> !firstLine.get() || !firstLine.compareAndSet(true, false)) // skip the first line
                .map(line -> {
                    String[]       parts         = TAB_PATTERN.split(line);
                    InsideWoodType woodType      = InsideWoodType.fromDisplayName(parts[0]);
                    String         insideWoodUrl = Regexs.getGroupIfMatches(LINK_PATTERN, parts[1], 1).orElse(null);
                    String         taxon         = parts[2].replace("\"", "");  // strip leading/trailing quotes

                    if (taxonSet.contains(taxon)) {
                        log.warn("duplicate taxon - {}", taxon);
                    } else {
                        taxonSet.add(taxon);
                    }

                    if (insideWoodUrl != null) {
                        maxUrlLength.set(Math.max(maxUrlLength.get(), insideWoodUrl.length()));
                    }
                    maxTaxonLength.set(Math.max(maxTaxonLength.get(), taxon.length()));

                    List<Pair<FeatureKey, FeatureStatus>> featureList = new ArrayList<>();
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
        log.info("read {} records from {}; max-taxon-len:{} max-url-len:{}", result.size(), tsvFile.getAbsolutePath(),
                maxTaxonLength.get(), maxUrlLength.get());
        return result;
    }

    static void insertRecords(Jdbi jdbi, Map<FeatureKey, String> featureMap, List<InsideWoodRecord> records, int maxBatchSize) {
        if (debug) {
            featureMap.forEach((key, desc) -> log.info("{} = {}", key, desc));

            records.stream()
                    .limit(10)
                    .forEach(record -> {
                        String features =
                                record.getFeatures().stream()
                                        .map((pair) -> featureMap.get(pair.getKey()) + " " + pair.getValue())
                                        .collect(Collectors.joining(","));
                        log.info("taxon:{} features:{}", record.getTaxon(), features);
                    });
        }

        // first ensure the features exist; inserting them if they aren't already there; get their IDs afterwards
        jdbi.useHandle(handle -> {
            /*
            create table if not exists iawa_feature (
                featureId int auto_increment primary key,
                woodType enum('Modern Hardwood', 'Modern Softwood', 'Fossil Hardwood', 'Fossil Softwood') not null default
                'Modern Hardwood',
                featureNumber int not null comment 'IAWA feature number (not PK because of woodType)',
                featureDescription text not null,
                unique key compoundKey (featureNumber, woodType)
            );
             */
            JdbiUtils.batchThis(handle,
                    // don't insert a new feature if it already exists (and don't fail if the unique compoundKey constraint fires)
                    h -> h.prepareBatch("insert ignore into iawa_feature (woodType, featureNumber, featureDescription) " +
                            "values (:woodType, :featureNumber, :featureDescription)"),
                    featureMap.entrySet(),
                    (b, r) -> b.bind("woodType", r.getKey().getType().getDisplayName())
                            .bind("featureNumber", r.getKey().getFeatureNumber())
                            .bind("featureDescription", r.getValue())
                            .add(),
                    r -> logResults("iawa_feature", r),
                    maxBatchSize);

            // now we need to get the IDs assigned to the features
            Map<FeatureKey, Integer> featureIdMap = new HashMap<>();
            for (FeatureKey key : featureMap.keySet()) {
                Integer id = handle
                        .select("select featureId from iawa_feature where woodType = ? and featureNumber = ?",
                                key.getType().getDisplayName(), key.getFeatureNumber())
                        .mapTo(Integer.class)
                        .one();
                featureIdMap.put(key, Preconditions.checkNotNull(id, "unable to find ID for iawa_feature: %s", key));
            }
            log.info("first 10 features: {}", featureMap.entrySet().stream().limit(10).toList());

            /*
            create table if not exists insidewood_import (
                importId int auto_increment primary key,
                woodType enum('Modern Hardwood', 'Modern Softwood') not null,
                taxon varchar(1000) unique comment 'family binomial authority [common-name*] [synonym*]; indexed (pseudo-PK)',
                insidewoodUrl varchar(500),
                importDate datetime default current_timestamp,
                processed boolean default false,
                index idx_taxon (taxon)
            );
             */
            // now that we have the IDs we can insert the import records (for this we probably want to support batching)
            JdbiUtils.batchThis(handle,
                    (h) -> h.prepareBatch("insert ignore into insidewood_import (woodType, taxon, insidewoodUrl) " +
                            "values (:woodType, :taxon, :insidewoodUrl)"),
                    records,
                    (b, r) -> b.bind("woodType", r.getType().getDisplayName())
                            .bind("taxon", r.getTaxon())
                            .bind("insidewoodUrl", r.getLink())
                            .add(),
                    null, //r -> logResults("insidewood_import", r),
                    maxBatchSize);

            // and now we read back their auto-increment PK values
            for (InsideWoodRecord record : records) {
                try {
                    record.setImportId(handle
                            .select("select importId from insidewood_import where taxon = ?", record.getTaxon())
                            .mapTo(Integer.class)
                            .one());
                } catch (IllegalStateException isx) {
                    log.error("unable to find ID for taxon {}", record.getTaxon(), isx);
                }
            }

            log.info("first 10 records: {}", records.stream().limit(10).toList());

            // and now we link the import records to their features
            for (InsideWoodRecord record : records) {
                /*
                create table if not exists insidewood_import_feature (
                    importId int not null,
                    featureId int not null,
                    status enum ('present', 'varies', 'unknown') not null,
                    primary key (importId, featureId),
                    foreign key (importId) references insidewood_import(importId) on delete cascade,
                    foreign key (featureId) references iawa_feature(featureId) on delete cascade
                );
                 */
                int importId = record.getImportId();
                if (importId == 0) {
                    log.warn("unable to insert features for record without id - {}", record);
                    continue;
                }
                JdbiUtils.batchThis(handle,
                        h -> h.prepareBatch("insert ignore into insidewood_import_feature(importId, featureId, status) " +
                                "values (:importId, :featureId, :status)"),
                        record.getFeatures(),
                        (b, r) -> b
                                .bind("importId", importId)
                                .bind("featureId", featureIdMap.get(r.getKey()))
                                .bind("status", r.getValue())
                                .add(),
                        null, //r -> logResults("insidewood_import_feature", r),
                        maxBatchSize);
            }
        });
    }

    private static long nonZeroCount(int[] intArray) {
        return IntStream.of(intArray).filter(v -> v != 0).count();
    }
    private static void logResults(String table, int[] intArray) {
        log.info("{}: {} of {} ", table, nonZeroCount(intArray), intArray.length);
    }
}

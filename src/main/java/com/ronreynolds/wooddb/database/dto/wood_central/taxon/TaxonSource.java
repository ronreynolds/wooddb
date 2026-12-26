package com.ronreynolds.wooddb.database.dto.wood_central.taxon;

import lombok.Data;

@Data
public class TaxonSource {
    int    sourceId;
    int    taxonId;
    String sourceDatabase;
    int    sourceRecordId;
    String sourceString;
}
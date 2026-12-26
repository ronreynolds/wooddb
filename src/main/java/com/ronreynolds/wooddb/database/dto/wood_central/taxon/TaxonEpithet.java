package com.ronreynolds.wooddb.database.dto.wood_central.taxon;

import lombok.Data;

@Data
public class TaxonEpithet {
    int    epithetId;
    int    genusId;
    String epithet;
}
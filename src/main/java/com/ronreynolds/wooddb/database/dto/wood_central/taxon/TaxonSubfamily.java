package com.ronreynolds.wooddb.database.dto.wood_central.taxon;

import lombok.Data;

@Data
public class TaxonSubfamily {
    int    subfamilyId;
    int    familyId;
    String subfamilyName;
}

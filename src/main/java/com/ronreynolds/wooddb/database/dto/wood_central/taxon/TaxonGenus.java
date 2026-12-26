package com.ronreynolds.wooddb.database.dto.wood_central.taxon;

import lombok.Data;

@Data
public class TaxonGenus {
    int     genusId;
    Integer familyId;
    Integer subfamilyId;
    String  genusName;
}
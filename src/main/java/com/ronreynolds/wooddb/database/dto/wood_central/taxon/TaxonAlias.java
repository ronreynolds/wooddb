package com.ronreynolds.wooddb.database.dto.wood_central.taxon;

import lombok.Data;

@Data
public class TaxonAlias {
    enum Type {
        synonym,
        common_name,
        binomial
    }

    int    aliasId;
    int    taxonId;
    Type   aliasType;
    String aliasName;
}
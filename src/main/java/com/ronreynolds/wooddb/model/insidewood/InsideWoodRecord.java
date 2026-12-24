package com.ronreynolds.wooddb.model.insidewood;

import lombok.Data;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

@Data
public class InsideWoodRecord {
    private final WoodType                              type;
    private final String                                link;
    private final String                                taxon;
    private final List<Pair<FeatureKey, FeatureStatus>> features;
    // we don't know this until the record is inserted into the DB (which is why this can't be a record)
    private       int                                   importId;
}

package com.ronreynolds.wooddb.model.insidewood;

import lombok.Data;
import lombok.NonNull;

import java.util.Objects;

// not a record because need to set the ID after this record is inserted
@Data
public class FeatureKey {
    private final @NonNull WoodType type;
    private final          int      featureNumber;
    // this ID has to be retrieved from the DB (the other fields we can get from the source data)
    private int featureId;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        FeatureKey that = (FeatureKey) o;
        // if they have IDs then compare by ID; otherwise use the other 2 fields
        if (featureId != 0 && that.featureId != 0) {
            return featureId == that.featureId;
        }
        return featureNumber == that.featureNumber && type == that.type;
    }
    @Override
    public int hashCode() {
        // if our featureId is set use that as the hashCode; otherwise hash the other 2 fields
        if (featureId != 0) {
            return featureId;
        }
        return Objects.hash(type, featureNumber);
    }
}

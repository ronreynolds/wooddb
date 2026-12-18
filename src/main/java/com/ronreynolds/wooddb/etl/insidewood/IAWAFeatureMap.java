package com.ronreynolds.wooddb.etl.insidewood;

import com.google.common.base.Preconditions;
import com.ronreynolds.wooddb.etl.insidewood.IAWAFeatureCategory.WoodType;
import lombok.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * used to look up IAWAFeatureCategory objects given the wood-type and feature-id
 */
public class IAWAFeatureMap {
    private static final EnumMap<WoodType, Map<Integer, IAWAFeatureCategory>> typeAndFeatureIdToFeatureMap =
            new EnumMap<>(WoodType.class);
    static {
        try {
            // force-load these 2 types to ensure the feature map is fully populated before any methods here are called (hacky)
            Class.forName(IAWAFeatureCategory.HardwoodFeatureCategory.class.getName());
            Class.forName(IAWAFeatureCategory.SoftwoodFeatureCategory.class.getName());
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
    // called by sibling IAWAFeatureCategory enums
    static void addFeatures(WoodType type, IAWAFeatureCategory feature, List<Integer> featureIds) {
        var typeFeatureMap = typeAndFeatureIdToFeatureMap.computeIfAbsent(type, ignore -> new HashMap<>());
        featureIds.forEach(id -> {
            // we MUST NOT have duplicate featureId mappings for the same wood type to different features
            Preconditions.checkState(!typeFeatureMap.containsKey(id),
                    "duplicate feature-id found for type:%s featureId:%s feature1:%s feature2:%s",
                    type, id, typeFeatureMap.get(id), feature);
            typeFeatureMap.put(id, feature);
        });
    }

    /**
     * called by anyone wanting to look up a feature type wood type and feature id
     *
     * @param type      type of the wood (hardwood or softwood)
     * @param featureId the ID of the feature for which the caller wants the category
     * @return the category for the feature or null if no such feature was found
     */
    @Nullable
    public static IAWAFeatureCategory getFeature(@NonNull WoodType type, @NonNull Integer featureId) {
        var typeMap = typeAndFeatureIdToFeatureMap.get(type);
        Preconditions.checkState(typeMap != null, "unable to find type map for type %s", type);
        return typeMap.get(featureId);
    }

}

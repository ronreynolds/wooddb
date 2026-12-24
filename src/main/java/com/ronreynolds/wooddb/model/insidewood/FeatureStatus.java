package com.ronreynolds.wooddb.model.insidewood;

/**
 * used in insidewood_import_feature table to indicate whether a feature is present, varies, or unknown for a species
 */
public enum FeatureStatus {
    present,
    varies,
    unknown;
    public static FeatureStatus fromCode(String code) {
        if (code == null || code.isEmpty()) {
            return present;
        }
        if ("v".equals(code)) {
            return varies;
        }
        if ("?".equals(code)) {
            return unknown;
        }
        throw new IllegalArgumentException("unrecognized code:" + code);
    }
}

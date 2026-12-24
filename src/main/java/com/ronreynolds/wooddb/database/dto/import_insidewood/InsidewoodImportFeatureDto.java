package com.ronreynolds.wooddb.database.dto.import_insidewood;

import com.ronreynolds.wooddb.model.insidewood.FeatureStatus;
import lombok.Data;

/**
 * data transfer object for <code>import_insidewood.insidewood_import_feature</code>
 */
@Data
public class InsidewoodImportFeatureDto {
    int           importId;
    int           featureId;
    FeatureStatus status;
}

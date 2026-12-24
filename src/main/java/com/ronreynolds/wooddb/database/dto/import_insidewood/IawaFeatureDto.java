package com.ronreynolds.wooddb.database.dto.import_insidewood;

import com.ronreynolds.wooddb.model.insidewood.WoodType;
import lombok.Data;

/* import_insidewood.iawa_feature data-transfer object */
@Data
public class IawaFeatureDto {
    int      featureId;
    WoodType woodType;
    int      featureNumber;
    String   featureDescription;
}

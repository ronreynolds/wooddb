package com.ronreynolds.wooddb.database.dto.import_insidewood;

import com.ronreynolds.wooddb.model.insidewood.WoodType;
import lombok.Data;

import java.time.LocalDateTime;

/* import_insidewood.insidewood_import data-transfer object */
@Data
public class InsidewoodImportDto {
    int           importId;
    WoodType      woodType;
    String        taxon;
    String        insideWoodUrl;
    LocalDateTime createdAt;
}

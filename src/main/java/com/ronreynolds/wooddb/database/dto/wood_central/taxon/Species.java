package com.ronreynolds.wooddb.database.dto.wood_central.taxon;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Species {
    int           speciesId;
    LocalDateTime createdAt;
}
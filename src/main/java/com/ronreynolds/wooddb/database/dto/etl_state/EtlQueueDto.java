package com.ronreynolds.wooddb.database.dto.etl_state;

import lombok.Data;

import java.time.LocalDateTime;

/* matches etl_state.etl_queue */
@Data
public class EtlQueueDto {
    int           queueId;
    String        sourceDb;
    String        sourceTable;
    int           sourceRecordId;
    LocalDateTime createdAt;
}

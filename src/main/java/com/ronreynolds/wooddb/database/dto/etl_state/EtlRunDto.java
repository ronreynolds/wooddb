package com.ronreynolds.wooddb.database.dto.etl_state;

import com.ronreynolds.wooddb.database.dao.EtlStateDao.RunStatus;
import lombok.Data;

import java.time.LocalDateTime;

/* matches etl_state.etl_run */
@Data
public class EtlRunDto {
    int           runId;
    String        runName;
    String        sourceDb;
    LocalDateTime startedAt;
    LocalDateTime finishedAt;
    RunStatus     status;
    String        statusMessage;
}

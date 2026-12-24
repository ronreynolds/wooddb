package com.ronreynolds.wooddb.database.dto.etl_state;

import com.ronreynolds.wooddb.database.dao.EtlStateDao.JobStatus;
import lombok.Data;

/* matches etl_state.etl_job */
@Data
public class EtlJobDto {
    int       jobId;
    int       runId;
    String    sourceDb;
    String    sourceTable;
    int       sourceRecordId;
    JobStatus status;
    String    statusMessage;
}

package com.ronreynolds.wooddb.etl.base;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class JobDescriptor {
    String sourceDbName;
    String sourceTableName;
    int    sourcePrimaryKey;
    int    jobId;

    public JobDescriptor(String sourceDb, String sourceTable, int sourcePrimaryKey) {
        this.sourceDbName = sourceDb;
        this.sourceTableName = sourceTable;
        this.sourcePrimaryKey = sourcePrimaryKey;
        // jobId = 0
    }

    public boolean hasJobId() {
        return jobId != 0;
    }
}

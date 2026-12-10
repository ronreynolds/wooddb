package com.ronreynolds.wooddb.etl.insidewood;

/**
 * take a single insidewood_import record and all it's associate data and migrate it to the wood_db schema
 */
public class ETLJob implements Runnable {
    final int etlJobId;
    public ETLJob(int etlJobId) {
        this.etlJobId = etlJobId;
    }
    @Override
    public void run() {

    }
}

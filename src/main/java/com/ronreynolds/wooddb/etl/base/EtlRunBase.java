package com.ronreynolds.wooddb.etl.base;

import com.google.common.annotations.VisibleForTesting;
import com.ronreynolds.util.collections.Pair;
import com.ronreynolds.util.jdbi.DB;
import com.ronreynolds.util.logging.LogVar;
import com.ronreynolds.wooddb.database.dao.EtlStateDao;
import com.ronreynolds.wooddb.database.dao.EtlStateDao.RunStatus;
import lombok.CustomLog;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@CustomLog
public abstract class EtlRunBase implements Runnable {
    protected static final LogVar JOB_ID = LogVar.ofName("job.id");
    protected static final LogVar SRC_ID = LogVar.ofName("src.pk");

    protected record EtlRunData(int runId, String runName, String sourceDb) {
    }

    private final DB sourceDb;
    protected EtlRunBase(DB sourceDb) {
        this.sourceDb = sourceDb;
    }

    private EtlRunData runData;
    protected EtlRunData getRunData() {
        return runData;
    }

    @Override
    public void run() {
        RunStatus status        = RunStatus.failure;   // if we don't succeed we failed
        String    statusMessage = null;

        beforeJobs();
        try {
            Pair<Boolean, CharSequence> result = runJobs();
            status = result.getV1() ? RunStatus.completed_success : RunStatus.completed_issues;
            statusMessage = result.getV2().toString();
        } catch (Throwable t) {
            statusMessage = t.toString();
            log.error("failure - {}", t, t);
        } finally {
            afterJobs(status, statusMessage);
        }
    }

    /**
     * setup phase - record the start of the ETL run
     */
    protected void beforeJobs() {
        String sourceName = sourceDb.name();
        String runName    = generateRunName(sourceName);
        int    runId      = EtlStateDao.get().insertRunAndGetId(runName, sourceName);
        runData = new EtlRunData(runId, runName, sourceName);
        log.info("created {}", runData);
    }

    /**
     * process the jobs phase
     *
     * @return a Pair containing the success-flag and the optional result message
     */
    protected abstract Pair<Boolean, CharSequence> runJobs();

    /**
     * cleanup/wrap-up phase - record the end result of the ETL run
     */
    protected void afterJobs(RunStatus status, String message) {
        EtlStateDao.get().endRunWithStatus(runData.runId, status, message);
    }

    /**
     * @return the name of an ETL run as source + timestamp (no nanoseconds - it's just noise)
     */
    @VisibleForTesting
    static String generateRunName(String source) {
        return source + "@" + DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(LocalDateTime.now().withNano(0)); // drop nanoseconds
    }
}

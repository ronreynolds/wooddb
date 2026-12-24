package com.ronreynolds.wooddb.etl.base;

import com.ronreynolds.util.jdbi.DB;
import com.ronreynolds.util.logging.LogContext;
import com.ronreynolds.util.logging.LogVar;
import com.ronreynolds.util.validation.Checker;
import com.ronreynolds.wooddb.database.dao.EtlStateDao;
import com.ronreynolds.wooddb.database.dto.etl_state.EtlJobDto;
import com.ronreynolds.wooddb.database.dto.etl_state.EtlQueueDto;
import lombok.CustomLog;
import lombok.NonNull;
import org.jdbi.v3.core.Jdbi;

import java.util.List;
import java.util.Set;

/**
 * implemented by all handlers of ETL jobs
 */
@CustomLog
public abstract class EtlJobRunner {
    protected static final LogVar RUNNER = LogVar.ofName("job-runner");
    protected static final LogVar SRC_DB = LogVar.ofName("src-db");
    protected static final LogVar SRC_TBL = LogVar.ofName("src-table");
    protected static final LogVar TGT_DB = LogVar.ofName("tgt-db");
    protected static final LogVar SRC_ID = LogVar.ofName("src-id");

    protected final DB sourceDb;
    protected final DB targetDb;
    protected final String sourceTable;
    protected final String sourceTablePk;

    protected EtlJobRunner(DB sourceDb, DB targetDb, String sourceTable, String sourceTablePk) {
        this.sourceDb = sourceDb;
        this.targetDb = targetDb;
        this.sourceTable = sourceTable;
        this.sourceTablePk = sourceTablePk;
    }

    public void addToLogContext(@NonNull LogContext context) {
        context.addVars(
                RUNNER.withValue(this.getClass()),
                SRC_DB.withValue(sourceDb),
                TGT_DB.withValue(targetDb),
                SRC_TBL.withValue(sourceTable));
    }

    protected void validateJob(@NonNull JobDescriptor job) throws IllegalArgumentException {
        Checker.arg(job.hasJobId(), "missing job id in %s", job);
        Checker.arg(sourceDb.name().equals(job.getSourceDbName()), "wrong database in %s", job);
        Checker.arg(sourceTable.equals(job.getSourceTableName()), "wrong source table in %s", job);
        Checker.arg(job.getSourcePrimaryKey() > 0, "invalid PK in %s", job);
    }

    private static Set<JobDescriptor> getAllPrimaryKeyValues(DB sourceDb, String sourceTableName, String sourcePkColumn) {
        Jdbi srcDb = sourceDb.getJdbi(); // to find source records in the specified sourceTable
        // use a set for faster find-and-remove (and also ensure no duplicates)
        return srcDb.withHandle(handle -> {
            // all PKs from the source table
            String sql = String.format("select %s as pk from %s", sourcePkColumn, sourceTableName);
            return handle.createQuery(sql)
                    .map(row -> new JobDescriptor(sourceDb.name(), sourceTableName, row.getColumn("pk", Integer.class)))
                    .set();
        });
    }

    /**
     * find and return all records in the source-table that don't have a corresponding etl_job record in a completed state;
     * and to that add all etl_queue records.
     *
     * @return the set of descriptors of all jobs eligable to be run from the specified source-db
     */
    public @NonNull Set<@NonNull JobDescriptor> findEligibleJobs() {
        Set<JobDescriptor> allPotentialJobs = getAllPrimaryKeyValues(sourceDb, sourceTable, sourceTablePk);
        log.info("found {} potential jobs", allPotentialJobs.size());

        // find completed jobs to remove them from the potential list
        EtlStateDao etlState = EtlStateDao.get();

        // FIXME - this feels really inefficient (read all possible record IDs then find all finished records and remove them?)
        List<EtlJobDto> finishedJobs = etlState.getCompletedJobsForSourceDb(sourceDb.name());
        log.info("removing {} completed jobs", finishedJobs.size());
        for (EtlJobDto finishedJob : finishedJobs) {
            allPotentialJobs.remove(
                    new JobDescriptor(finishedJob.getSourceDb(), sourceTable, finishedJob.getSourceRecordId()));
        }
        // etl_queue records
        List<EtlQueueDto> queuedJobs = etlState.getAllQueuedJobs(sourceDb.name());
        log.info("adding {} queued jobs", queuedJobs.size());
        allPotentialJobs.addAll(queuedJobs.stream()
                .map(q -> new JobDescriptor(sourceDb.name(), sourceTable, q.getSourceRecordId()))
                .toList());

        log.info("returning {} jobs to run", allPotentialJobs.size());
        return allPotentialJobs;
    }

    /** process the provided job and return the result */
    public abstract @NonNull JobResult processJob(JobDescriptor jobDesc);
}

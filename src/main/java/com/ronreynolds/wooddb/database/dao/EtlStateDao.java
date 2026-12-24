package com.ronreynolds.wooddb.database.dao;

import com.ronreynolds.util.jdbi.DB;
import com.ronreynolds.wooddb.database.dto.etl_state.EtlJobDto;
import com.ronreynolds.wooddb.database.dto.etl_state.EtlQueueDto;
import com.ronreynolds.wooddb.etl.base.JobDescriptor;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.statement.SqlBatch;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * this data-access object handles all queries to the etl_state database
 */
@RegisterBeanMapper(EtlJobDto.class)
@RegisterBeanMapper(EtlQueueDto.class)
public interface EtlStateDao {
    enum JobStatus {
        pending,
        processing,
        completed,
        failed;
    }
    enum RunStatus {
        running,
        completed_success,
        completed_issues,
        failure;
    }

    /** return an EtlStateDao for the etl_state database */
    static EtlStateDao get() {
        return DB.etl_state.get(EtlStateDao.class);
    }

    // etl_run methods
    @SqlUpdate("insert into etl_run (run_name, source_db, status) VALUES (:run_name, :source_db, 'running')")
    @GetGeneratedKeys
    int insertRunAndGetId(@Bind("run_name") String runName, @Bind("source_db") String sourceDb);

    @SqlUpdate(
            "update etl_run set status = :status, status_message = :message, completed_at = current_timestamp" +
                    " where run_id = :run_id")
    void endRunWithStatus(@Bind("run_id") int runId, @Bind("status") RunStatus status, @Bind("message") @Nullable String message);

    // etl_job methods
    @SqlUpdate("insert into etl_job (run_id, source_db, source_record_id, status) VALUES (:runId, :srcDb, :srcPk, 'pending')")
    @GetGeneratedKeys
    int insertJobAndGetId(@Bind("runId") int runId, @Bind("srcDb") String sourceDb, @Bind("srcPk") int srcPk);

    @SqlUpdate("update etl_job set status = :status, status_message = :message where job_id = :jobId")
    void updateJobStatus(@Bind("jobId") int jobId, @Bind("status") JobStatus status, @Bind("message") @Nullable String message);

    @SqlQuery("select * from etl_job where run_id = :runId")
    List<EtlJobDto> getJobsForRun(@Bind("runId") int runId);

    @SqlQuery("select * from etl_job where source_db = :srcDb and source_record_id = :srcRecordId")
    List<EtlJobDto> getJobsForSourceRecord(@Bind("srcDb") String srcDb, @Bind("srcRecordId") int srcRecordId);

    @SqlQuery("select * from etl_job where source_db = :srcDb and status = 'completed'")
    List<EtlJobDto> getCompletedJobsForSourceDb(@Bind("srcDb") String srcDb);

    default int insertJobAndGetId(int runId, JobDescriptor jobDesc) {
        return insertJobAndGetId(runId, jobDesc.getSourceTableName(), jobDesc.getSourcePrimaryKey());
    }

    // etl_queue methods
    default void deleteTheseQueuedJobs(List<EtlQueueDto> jobs) {
        deleteQueuedJobsByIds(jobs.stream().map(EtlQueueDto::getQueueId).toList());
    }

    @SqlQuery("select * from etl_queue where source_db = :srcDb")
    List<EtlQueueDto> getAllQueuedJobs(@Bind("srcDb") String sourceDb);

    @SqlBatch("delete from etl_queue where queue_id = :id")
    @SuppressWarnings("UnusedReturnValue")
    int[] deleteQueuedJobsByIds(@Bind("id") Iterable<Integer> ids);
}
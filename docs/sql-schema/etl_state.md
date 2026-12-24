# the etl_state table schema
used for tracking ETL state (and ONLY ETL state); no source data and no target data.
reads from a import source database which contains one or more source tables, at least one of which is a root source import table (with associated other records) and writes to the canonical target wood_central database.  
that's it.

**as of 2026-12-23**

## SQL
```sql 
-- one record per ETL process run
create table if not exists etl_run (
    run_id          int auto_increment primary key,
    run_name        tinytext not null unique comment "unique name for run: <src-db>-<ISO-8601 timestamp in local time>",
    source_db       tinytext not null comment 'insidewood_import, wooddb_import, etc',
    started_at      timestamp default current_timestamp,
    finished_at     timestamp null,
    status          enum('running', 'completed_success', 'completed_issues', 'failure') not null,
    status_message  tinytext null
);

-- one record per ETL job/task (likely many per run)
create table if not exists etl_job (
    job_id              int auto_increment primary key,
    run_id              int not null references etl_run(run_id),
    source_db           tinytext not null comment "name of source DB",
    source_table        tinytext not null comment "name of source table within source-db",
    source_record_id    int not null comment "PK of the source table record",
    status              enum('pending', 'processing', 'completed', 'failed') not null,
    status_message      text null
);

-- used to inject additional jobs into an ETL run; e.g., to force re-import of an already imported source record
create table if not exists etl_queue (
    queue_id            int auto_increment primary key,
    source_db           tinytext not null comment "import_insidewood, import_wooddatabase, etc",
    source_table        tinytext not null comment "insidewood_import, iawa_feature, wooddatabase_import, etc",
    source_record_id    int not null comment "PK of source record",
    created_at          timestamp default current_timestamp,
    unique key uq_queue(source_db, source_table, source_record_id)
);
```

## ERD
```mermaid
erDiagram
subgraph import_db
etl_run {
    int         run_id PK "auto_increment"
    tinytext    run_name UK "e.g., insidewood-2026-12-20T06:22:25"
    tinytext    source_db "import_insidewood, import_wooddatabase, ..."
    timestamp   started_at "default current_timestamp"
    timestamp?  finished_at
    enum        status "('running', 'completed_success', 'completed_issues', 'failure')"
    tinytext?   status_message "details behind job completion"
}
etl_job {
    int         job_id PK
    int         run_id FK
    tinytext    source_db "name of source DB"
    tinytext    source_table "name of table in source DB from which this job reads"
    int         source_record_id "interpetted based on etl_run.source_db"
    enum        status "('pending', 'processing', 'completed', 'failed')"
    tinytext?   status_message "details behind job completion"
}
etl_queue {
    int         queue_id PK
    tinytext    source_db
    tinytext    source_table
    int         source_record_id
    timestamp   created_at "default current_timestamp"
    binary uq_queue UK "(source_db, source_table, source_record_id)"
}
etl_run ||--|{ etl_job : run_id
etl_queue ||..|| etl_job : "created from"
end
```

## table comments
### `etl_run`
created each time the ETL process is run to track the overall results of the process.

the `run_name` is generated on startup with a timestamp to make it unique and the record is inserted with status `running`.  the `source_db` identifies what type of ETL pipeline this is (i.e., from which DB we are importing).

once all of the associated jobs have finished the `completed_at` timestamp is updated and the `status` is set to either `completed_success` (all jobs finished successfully), `completed_issues` (at least 1 job failed), or `failure` (a fatal exception was thrown during processing; jobs may or may not have failed).  the `status_message` contains details on the results in a JSON format.

note, the type of ETL process created (insidewood, wooddatabase, hobbithouse) dictates what types of job-handlers are created (it also dictates the top-level flow for prep job tasks like migrating insidewood's `iawa_feature` records before any `taxon_feature` records can be created).

### `etl_job`
created for each record to be imported as part of an ETL run.  

`source_record_id` identifies which root source record this job is processing in `source_db`.`source_table`.  when first created the `status` is `pending` (unstarted); as soon as the job processing starts the status is updated to `processing` and, upon completion, it is updated to either `completed` or `failed` depending on whether any KNOWN errors occurred during the job.  `status_message` contains job-level details.

### `etl_queue`
the purpose of this table is to be able to force specific source records to be reprocessed.  this is implemented using a query of the form (AFTER the run's `etl_run` record has been created, since we need the run-id to create the `etl_job` records))
```sql
insert into etl_job (run_id, source_db, source_record_id, status, created_at)
select 
    <run-id>,
    q.source_db,
    q.source_record_id,
    'pending',
    now()
from etl_queue q
where not exists (
    select 1 
    from etl_job j 
    where j.source_db = q.source_db 
    and j.source_record_id = q.source_record_id 
    and j.status != 'completed'
);
```
we then delete the newly created jobs from the `etl_queue`
```sql
delete q from 
    etl_queue q inner join etl_job j on 
    q.source_db = j.source_db and q.source_record_id = j.source_record_id
where j.run_id = <run-id>;
```

using this schema we no longer need `processed` booleans on the source records and we have a clean way to reprocess source records without losing the status of previous attempts to import that record.  

### `etl_job` cleanup job
eventually we'll need a cleanup job for `etl_job` (to remove old `etl_job` records for completed ETL runs) but, honestly, that's not going to be any time soon (especially if i keep nuking the database to rebuild it when i change the schema).
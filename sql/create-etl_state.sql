use etl_state;
set default_storage_engine = InnoDB;

drop table etl_queue;
drop table etl_job;
drop table etl_run;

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

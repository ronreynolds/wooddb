use insidewood_import_db;
set default_storage_engine = InnoDB;

create table if not exists insidewood_import (
    importId int auto_increment primary key,
    woodType enum('Modern Hardwood', 'Modern Softwood') not null,
    taxon varchar(2000) unique comment 'family binomial authority [common-name*] [synonym*]; indexed (pseudo-PK)',
    insidewoodUrl varchar(500),
    importDate datetime default current_timestamp,
    processed boolean default false,
    index idx_taxon (taxon),
    index idx_processed (processed)
);

create table if not exists iawa_feature (
    featureId int auto_increment primary key,
    woodType enum('Modern Hardwood', 'Modern Softwood', 'Fossil Hardwood', 'Fossil Softwood') not null default 'Modern Hardwood',
    featureNumber int not null comment 'IAWA feature number (not PK because of woodType)',
    featureDescription text not null,
    unique key compoundKey (featureNumber, woodType)
);

-- link a insidewood_import record to its many iawa_feature records
create table if not exists insidewood_import_feature (
    importId int not null references insidewood_import(importId),
    featureId int not null references iawa_feature(featureId),
    status enum ('present', 'varies', 'unknown') not null,
    primary key (importId, featureId),
    foreign key (importId) references insidewood_import(importId) on delete cascade,
    foreign key (featureId) references iawa_feature(featureId) on delete cascade
);

-- ETL state tables
create table if not exists etl_batch (
    batchId int primary key auto_increment,
    batchName varchar(100) unique comment "host + pid + timestamp + type?",
    waitingJobs int not null comment "number of import records waiting to be imported when this batch started",
    successfulJobs int comment "set after all batch jobs finish",
    failedJobs int comment "set after all batch jobs finish",
    createdDate datetime default current_timestamp,
    finishedDate datetime null "set after all batch jobs finish"
);

create table if not exists etl_job (
    jobId int primary key auto_increment,
    batchId int references etl_batch(batchId),
    importId int references insidewood_import(importId),
    targetRootId int comment "virtual FK; unconstrained and can't be set till target records created; ID of the root of imported records",
    success boolean default false,
    errorText text null comment "start with an error reason/code followed with the details of the failure",
    createdDate datetime default current_timestamp,
    finishedDate datetime null,
    unique key compoundKey(batchId, importId) comment "only 1 job per batch per import record",
    foreign key (batchId) references etl_batch(batchId) on delete cascade,
    foreign key (importId) references insidewood_import(importId) on delete null,
);

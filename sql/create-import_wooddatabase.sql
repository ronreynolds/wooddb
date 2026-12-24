use import_wooddatabase;
set default_storage_engine = InnoDB;

-- these fields mirror the section names of most wooddatabase.com pages
create table if not exists wooddatabase_import (
    importId                int auto_increment primary key,
    latinBinomial           varchar(500) not null comment 'binomial + synonyms, akas, formerly-known-as, etc.',
    woodDatabaseUrl         varchar(500) unique comment 'as this identifies the source document it MUST be unique',
    imageUrl                varchar(500) comment 'the main image show in thumbnails, typically of side-grain',
    commonName              varchar(100) comment 'main comment name show in title',
    binomial                varchar(100),
    commonNamesJson         varchar(1000) check (json_valid(commonNamesJson)) comment "a CSV of all the common names",
    distribution            varchar(200),
    treeSize                varchar(200),
    colorAndAppearance      varchar(1000),
    grainAndTexture         varchar(1000),
    rotResistance           varchar(1000),
    workability             varchar(1000),
    odor                    varchar(1000),
    allergiesAndToxicity    varchar(2000),
    pricingAndAvailability  varchar(1000),
    sustainability          varchar(1000),
    commonUses              varchar(1000),
    comments                varchar(2000),
    endGrainImage           varchar(500),
    endGrain10xImage        varchar(500),
    edgeGrainImage          varchar(500),
    averageDryWeight        varchar(100),
    specificGravity         varchar(100),
    jankaHardness           varchar(100),
    ruptureModulus          varchar(100),
    elasticModulus          varchar(100),
    crushingStrength        varchar(100),
    shrinkage               varchar(200),
    porosity                varchar(1000),
    arrangement             varchar(1000),
    vessels                 varchar(1000),
    parenchyma              varchar(1000),
    rays                    varchar(1000),
    lookalikes              varchar(1000),
    notes                   varchar(1000),
    -- bookkeeping
    imported                boolean not null default false comment 'set to true after fully imported'
    importedDate            datetime null
);

-- this table tracks the per-row import status
create table if not exists row_import_status (
    importId int primary key comment 'references wooddatabase_import(importId)',
    speciesId int comment "virtual FK - references wood_central.species(speciesId) but without constraint",
    status enum('pending', 'processing', 'complete', 'skipped', 'needs_review') default 'pending',
    errorMessage text comment 'non-null for records that failed to fully import',
    foreign key (importId) references wooddatabase_import(importId) on delete cascade
);

-- Workflow State Table (for your ETL engine)
create table if not exists etl_job_state (
    jobId int auto_increment primary key comment 'DB-assigned job id',
    jobName varchar(64) not null comment 'how the job identifies itself',
    status enum('initialized', 'parsing', 'normalizing', 'inserting', 'complete', 'failed'),
    rowsProcessed int default 0,
    rowsTotal int default 0,
    startedAt timestamp default current_timestamp,
    completedAt timestamp null default null,
    errorLog text
);


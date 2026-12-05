-- create all the tables in the wood_db; delete them if they already exist
use wood_db;
set default_storage_engine = InnoDB;

-- only slightly cooked import table; consumed to populate all other tables by other ETL processes
--drop table if exists wood_yaml_import;
create table if not exists wood_yaml_import (
    id                      int auto_increment primary key,
    latinBinomial           varchar(500) not null comment 'YAML map key (but not unique)',
    importDate              datetime not null default current_timestamp,
    sourceJson              text not null comment 'JSON from YAML data for the wood species',
    -- extracted fields
    woodDatabaseUrl         varchar(500),
    imageUrl                varchar(500),
    commonName              varchar(100),
    binomial                varchar(100),
    commonNamesJson         varchar(1000) check (json_valid(commonNamesJson)),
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
    processed               boolean not null default false comment 'set to true after import completed'
);
rename table wood_yaml_import to wooddatabase_import;

--drop table species;
create table if not exists species (
    speciesId int auto_increment primary key,
    binomial varchar(100) unique comment "always lower-case"
);

--drop table import_status;
-- overall status for the etl pipeline
create table if not exists import_status (
    yamlId int primary key comment "references wood_yaml_import(id)",
    speciesId int references species(speciesId),
    status enum('pending', 'processing', 'complete', 'skipped', 'needs_review') default 'pending',
    errorMessage text,

    foreign key (yamlId) references wood_yaml_import(id) on delete cascade,
    foreign key (speciesId) references species(speciesId) on delete set null,
    index idx_status (status, yamlId)
);
rename table import_status to wooddatabase_import_status;

--drop table etl_batch_state;
-- Workflow State Table (for your ETL engine)
create table if not exists etl_batch_state (
    batchRunId int auto_increment primary key,
    batchName varchar(64) not null comment 'identifies the source (wooddatabase, insidewood, hobbithouse, etc.) and the type of ETL (import, normalize, etc.)',
    status enum('initialized', 'parsing', 'normalizing', 'inserting', 'complete', 'failed'),
    rowsProcessed int default 0,
    rowsTotal int default 0,
    startedAt timestamp default current_timestamp,
    completedAt timestamp null default null,
    errorLog text,

    index idx_batch (batchName)
);

create table if not exists insidewood_import (
    importId int auto_increment primary key,
    woodType enum('Modern Hardwood', 'Modern Softwood') not null,
    taxon varchar(1000) unique comment 'family binomial authority [common-name*] [synonym*]; indexed (pseudo-PK)',
    insidewoodUrl varchar(500),
    importDate datetime default current_timestamp,
    processed boolean default false,
    index idx_taxon (taxon)
);

create table if not exists iawa_feature (
    featureId int auto_increment primary key,
    woodType enum('Modern Hardwood', 'Modern Softwood') not null default 'Modern Hardwood',
    featureNumber int not null comment 'IAWA feature number (not PK because of woodType)',
    featureDescription text not null,
    unique key compoundKey (featureNumber, woodType)
);

--drop table insidewood_import_feature;
create table if not exists insidewood_import_feature (
    importId int not null,
    featureId int not null,
    status enum ('present', 'varies', 'unknown') not null,
    primary key (importId, featureId),
    foreign key (importId) references insidewood_import(importId) on delete cascade,
    foreign key (featureId) references iawa_feature(featureId) on delete cascade
);
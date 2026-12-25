use import_wooddatabase;
set default_storage_engine = InnoDB;

--drop table wooddatabase_import;
-- these fields mirror the section names of most wooddatabase.com pages
create table if not exists wooddatabase_import (
    importId                int auto_increment primary key,
    latinBinomial           varchar(500) not null comment "binomial + synonyms, akas, formerly-known-as, etc.",
    woodDatabaseUrl         varchar(500) not null unique comment "as this identifies the source document it MUST be unique",
    imageUrl                varchar(500) comment "the main image show in thumbnails, typically of side-grain",
    commonName              varchar(100) comment "main comment name show in title",
    binomial                varchar(100),
    commonNamesJson         text comment "a CSV of all the common names",
    distribution            varchar(200),
    treeSize                varchar(200),
    colorAndAppearance      text,
    grainAndTexture         text,
    rotResistance           text,
    workability             text,
    odor                    text,
    allergiesAndToxicity    text,
    pricingAndAvailability  text,
    sustainability          text,
    commonUses              text,
    comments                text,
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
    porosity                text,
    arrangement             text,
    vessels                 text,
    parenchyma              text,
    rays                    text,
    lookalikes              text,
    notes                   text
);

-- SELECT COLUMN_NAME, DATA_TYPE, CHARACTER_MAXIMUM_LENGTH, (CHARACTER_MAXIMUM_LENGTH * 3) AS max_bytes_in_row FROM information_schema.COLUMNS WHERE TABLE_NAME = 'wooddatabase_import' AND TABLE_SCHEMA = 'import_wooddatabase' ORDER BY max_bytes_in_row DESC;
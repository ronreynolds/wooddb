use import_wooddatabase;
set default_storage_engine = InnoDB;

-- these fields mirror the section names of most wooddatabase.com pages
create table if not exists wooddatabase_import (
    importId                int auto_increment primary key,
    latinBinomial           varchar(500) not null comment 'binomial + synonyms, akas, formerly-known-as, etc.',
    woodDatabaseUrl         varchar(500) unique comment 'as this identifies the source document it MUST be unique',
    imageUrl                varchar(500) comment 'the main image show in thumbnails, typically of side-grain',
    commonName              tinytext comment 'main comment name show in title',
    binomial                tinytext,
    commonNamesJson         text comment "a CSV of all the common names",
    distribution            tinytext,
    treeSize                tinytext,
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
    averageDryWeight        tinytext,
    specificGravity         tinytext,
    jankaHardness           tinytext,
    ruptureModulus          tinytext,
    elasticModulus          tinytext,
    crushingStrength        tinytext,
    shrinkage               tinytext,
    porosity                text,
    arrangement             text,
    vessels                 text,
    parenchyma              text,
    rays                    text,
    lookalikes              text,
    notes                   text
);

-- SELECT COLUMN_NAME, DATA_TYPE, CHARACTER_MAXIMUM_LENGTH, (CHARACTER_MAXIMUM_LENGTH * 3) AS max_bytes_in_row FROM information_schema.COLUMNS WHERE TABLE_NAME = 'wooddatabase_import' AND TABLE_SCHEMA = 'import_wooddatabase' ORDER BY max_bytes_in_row DESC;
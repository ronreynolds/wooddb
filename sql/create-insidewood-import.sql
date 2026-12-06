use insidewood_import_db;
set default_storage_engine = InnoDB;

--ALTER DATABASE insidewood_import_db CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci;
--ALTER TABLE insidewood_import CONVERT TO CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci;
--ALTER TABLE iawa_feature CONVERT TO CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci;
--ALTER TABLE insidewood_import_feature CONVERT TO CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci;

create table if not exists insidewood_import (
    importId int auto_increment primary key,
    woodType enum('Modern Hardwood', 'Modern Softwood') not null,
    taxon varchar(2000) unique comment 'family binomial authority [common-name*] [synonym*]; indexed (pseudo-PK)',
    insidewoodUrl varchar(500),
    importDate datetime default current_timestamp,
    processed boolean default false,
    index idx_taxon (taxon)
);

--drop table insidewood_import_feature, iawa_feature;
create table if not exists iawa_feature (
    featureId int auto_increment primary key,
    woodType enum('Modern Hardwood', 'Modern Softwood', 'Fossil Hardwood', 'Fossil Softwood') not null default 'Modern Hardwood',
    featureNumber int not null comment 'IAWA feature number (not PK because of woodType)',
    featureDescription text not null,
    unique key compoundKey (featureNumber, woodType)
);
-- link a insidewood_import record to its many iawa_feature records
create table if not exists insidewood_import_feature (
    importId int not null,
    featureId int not null,
    status enum ('present', 'varies', 'unknown') not null,
    primary key (importId, featureId),
    foreign key (importId) references insidewood_import(importId) on delete cascade,
    foreign key (featureId) references iawa_feature(featureId) on delete cascade
);
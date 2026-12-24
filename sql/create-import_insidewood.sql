use import_insidewood;
set default_storage_engine = InnoDB;

drop table insidewood_import_feature;
drop table iawa_feature;
drop table insidewood_import;

create table if not exists insidewood_import (
    import_id       int auto_increment primary key,
    wood_type       enum('Modern_Hardwood', 'Modern_Softwood') not null,
    taxon           varchar(2000) unique comment 'family binomial authority [common-name*] [synonym*]',
    insidewood_url  varchar(500),
    created_at      datetime default current_timestamp
);

create table if not exists iawa_feature (
    feature_id          int auto_increment primary key,
    wood_type           enum('Modern_Hardwood', 'Modern_Softwood', 'Fossil_Hardwood', 'Fossil_Softwood') not null default 'Modern_Hardwood',
    feature_number      int not null comment 'IAWA feature number (not PK because of wood_type)',
    feature_description text not null,
    unique key compound_key (feature_number, wood_type)
);

-- link a insidewood_import record to its many iawa_feature records
create table if not exists insidewood_import_feature (
    import_id   int not null references insidewood_import(import_id),
    feature_id  int not null references iawa_feature(feature_id),
    status      enum ('present', 'varies', 'unknown') not null,
    primary key (import_id, feature_id),
    foreign key (import_id) references insidewood_import(import_id) on delete cascade,
    foreign key (feature_id) references iawa_feature(feature_id) on delete cascade
);
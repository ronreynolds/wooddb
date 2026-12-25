# current as of 2026-12-23
## SQL
```sql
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
```
## ERD
```mermaid
erDiagram
direction TB
insidewood_import {
    int         import_id PK "auto_increment"
    enum        wood_type "Modern_Hardwood, Modern_Softwood"
    string      taxon UK "family binomial authority [common-name*] [synonym*]"
    string      insidewood_url
    datetime    created_at "default current_timestamp"
}

iawa_feature {
    int     feature_id PK "auto_increment; easier to reference than feature_number + wood_type"
    enum    wood_type "'Modern_Hardwood', 'Modern_Softwood', 'Fossil_Hardwood', 'Fossil_Softwood'; default: Modern_Hardwood"
    int     feature_number "IAWA feature number (within the context of wood_type)"
    string  feature_description
    binary  compound_key UK "(feature_number, wood_type)"
}

insidewood_import_feature {
    int     import_id FK "references insidewood_import(id) on delete cascade"
    int     feature_id FK "references iawa_feature(id) on delete cascade"
    enum    status "('present', 'varies', 'unknown')"
    binary  compound_key PK "(import_id, feature_id)"
}
insidewood_import ||--o{ insidewood_import_feature: "import_id"
insidewood_import_feature  }|--||  iawa_feature: "feature_id"
    
```
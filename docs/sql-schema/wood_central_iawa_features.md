# Wood-Central IAWA-Feature Schema
## SQL (as of 2026-12-30)
```sql
use wood_central;    -- these are part of the canonical table structure
set default_storage_engine = InnoDB;

-- the species root to the rest of the wood_central tables
-- (created as part of the taxon create script; publicated here for clarity)
create table if not exists species (
    species_id  int not null auto_increment primary key,
    created_at  timestamp not null default current_timestamp
);

-- so we can group categories by category-group (vessels, growth-rings, etc)
create table if not exists iawa_feature_category_group (
    group_id    int not null auto_increment primary key,
    group_name  varchar(200) not null unique
);

-- so we can group features by category (endgrain-vessel-distribution, endgrain-vessel-size, growth-ring-visiblity, etc. - enum?)
create table if not exists iawa_feature_category (
    category_id     int not null auto_increment primary key,
    group_id        int not null references iawa_feature_category_group(group_id),
    category_name   varchar(200) not null unique
);

create table if not exists iawa_feature (
    feature_id          int not null auto_increment primary key,
    feature_wood_type   enum('hardwood', 'softwood') not null,  -- no fossil features are imported so no need to track that
    feature_number      int not null comment 'IAWA feature number (not PK because of wood_type)',
    feature_description text not null,
    feature_category_id int not null references iawa_feature_category(category_id),
    unique key compound_key (feature_number, feature_wood_type)
);

create table if not exists species_iawa_feature (
    species_id  int not null references species(species_id),
    feature_id  int not null references iawa_feature(feature_id),
    status      enum ('present', 'varies', 'unknown') not null,
    primary key (species_id, feature_id)
);
```
## ERD
```mermaid
erDiagram
species {
    int         species_id PK
    timestamp   created_at
}
    
iawa_feature_category_group {
    int     group_id PK
    string  group_name UK
}

iawa_feature_category {
    int category_id PK
    int group_id FK
}
iawa_feature_category }|--|| iawa_feature_category_group: "group_id"

iawa_feature {
    int     feature_id PK
    enum    feature_wood_type "('hardwood', 'softwood')"
    string  feature_description
    int     feature_category_id FK
    binary  compound_key UK "(feature_number, feature_wood_type)"
}
iawa_feature }|--|| iawa_feature_category: "feature_category_id"

species_iawa_feature {
    int     species_id FK
    int     feature_id FK
    enum    status "('present', 'varies', 'unknown')"
    binary  primary_key PK "(species_id, feature_id)"
} 
species_iawa_feature }o--|| species: "species_id"
species_iawa_feature }o--|| iawa_feature: "feature_id"
```
## Table notes
### species_iawa_feature
* totally possible for a `species` to have NO `species_iawa_feature` records; e.g., if it was imported from WoodDatabase and no corresponding record exists in InsideWood (this is already known to be true)
* it is also totally possible for a `iawa_feature` to not have any `species_iawa_feature` records (tho that seems less likely; if there were no species with a feature according to InsideWood then why does the feature exist in the IAWA feature list?)
### iawa_feature_category_group
* this table needs to be pre-populated, either by SQL or Java (enum)
### iawa_feature_category
* this table needs to be pre-populated, either by SQL or Java (enum)
* as SQL this was too massive (there are 364 features - 215 hardwood, 115 softwood, and 34 fossil-hardwood that we're going to ignore - which means we have to be ready for a feature to not exist for a particular species being imported from `insidewood_import` db)
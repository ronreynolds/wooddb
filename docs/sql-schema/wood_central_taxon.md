# Wood_Central Taxonomy Schema
## SQL (as of 2026-12-30)
```sql
use wood_central;

-- taxonomy hierarchy
create table if not exists taxon_family (
    family_id     int not null auto_increment primary key,
    family_name   varchar(255) not null unique
);
create table if not exists taxon_subfamily (
    subfamily_id    int not null auto_increment primary key,
    family_id       int not null references taxon_family(family_id),
    subfamily_name  varchar(255) not null,
    unique key (family_id, subfamily_name)
);
create table if not exists taxon_genus (
    genus_id        int not null auto_increment primary key,
    family_id       int null references taxon_family(family_id), --  could be null if we don't know the family of a genus
    subfamily_id    int null references taxon_subfamily(subfamily_id), --  could be null if we don't know the subfamily of a genus
    genus_name      varchar(255) not null,
    unique key (family_id, genus_name)
);
create table if not exists taxon_epithet (
    epithet_id    int not null auto_increment primary key,
    genus_id      int not null references taxon_genus(genus_id), -- every epithet MUST have a genus
    epithet       varchar(255) not null,
    unique key (genus_id, epithet)
);

-- brings all the taxonomy bits together
create table if not exists taxon (
    taxon_id        int not null auto_increment primary key,
    family_id       int null references taxon_family(family_id),
    subfamily_id    int null references taxon_subfamily(subfamily_id),
    genus_id        int null references taxon_genus(genus_id),
    epithet_id      int null references taxon_epithet(epithet_id),
    taxon_rank  enum('family', 'subfamily', 'genus', 'species_unknown', 'species') not null,
    -- Enforce hierarchy logic
    check (
        -- any taxon with a subfamily MUST also have a family
        (subfamily_id is null or family_id is not null) and
        -- a family taxon MUST have a family and MUST NOT have a subfamily, genus, or epithet
        (taxon_rank = 'family' and family_id is not null and subfamily_id is null and genus_id is null and epithet_id is null) or
        -- a subfamily taxon MUST have a family and subfamily and MUST NOT have a genus or epithet
        (taxon_rank = 'subfamily' and family_id is not null and subfamily_id is not null and genus_id is null and epithet_id is null) or
        -- a genus taxon MUST have a genus and MUST NOT have an epithet (and it MAY have a family and subfamily)
        (taxon_rank = 'genus' and genus_id is not null and epithet_id is null) or
        -- a species/species_unknown (spp.) taxon MUST have a genus and an epithet('sp.'/'spp.') (and it MAY have a family and subfamily)
        (taxon_rank in ('species', 'species_unknown') and genus_id is not null and epithet_id is not null)
    )
);

-- other names for the same taxon (synonym is a non-primary binomial)
create table if not exists taxon_alias (
    alias_id    int not null auto_increment primary key,
    taxon_id    int not null references taxon(taxon_id), -- the main taxon for this alias
    alias_type  enum ('synonym', 'common_name', 'binomial') not null,
    alias_name  varchar(255) not null
);

-- historical source data
create table if not exists taxon_source (
    source_id           int not null auto_increment primary key,
    taxon_id            int not null references taxon(taxon_id),
    source_database     varchar(50) not null, -- name of source database
    source_record_id    int not null, -- PK of source record
    source_string       text not null -- the raw line from which this taxon was built
);

-- the species root to the rest of the wood_central tables
create table if not exists species (
    species_id  int not null auto_increment primary key,
    created_at  timestamp not null default current_timestamp
);

-- linking a specific species to its potentially many taxa
create table if not exists species_taxon (
    species_id  int not null references species(species_id),
    taxon_id    int not null references taxon(taxon_id),
    primary key (species_id, taxon_id)
);
```

## ERD
```mermaid
erDiagram
direction TB
taxon_family {
    int     family_id PK
    string  family_name UK
}
taxon_subfamily {
    int     subfamily_id PK
    int     family_id FK
    string  subfamily_name
    binary  compound_key UK "(family_id, subfamily_name)"
}
taxon_family |o--o{ taxon_subfamily: "family_id"

taxon_genus {
    int     genus_id PK
    int?    family_id "could be null if we don't know the family of a genus"
    int?    subfamily_id "could be null if we don't know the subfamily of a genus"
    string  genus_name
    binary  compount_key UK "(family_id, genus_name)"
}
taxon_subfamily |o--o{ taxon_genus: "subfamily_id"
taxon_family    |o--o{ taxon_genus: "family_id"

taxon_epithet {
    int     epithet_id PK
    int     genus_id "every epithet MUST have a genus"
    string  epithet
    binary  compound_key UK "(genus_id, epithet)"
}
taxon_genus ||--o{ taxon_epithet: "genus_id"

taxon {
    int     taxon_id PK
    int?    family_id  "not null if taxon_rank = 'family' or subfamily_id != null"
    int?    subfamily_id "not null if taxon_rank = 'subfamily'"
    int?    genus_id   "not null if taxon_rank in ('genus', 'species', 'species_unknown')"
    int?    epithet_id "not null if taxon_rank in ('species', 'species_unknown')"
    enum    taxon_rank "('family', 'subfamily', 'genus', 'species_unknown', 'species')"
}
taxon_family    |o--o{ taxon: "family_id"
taxon_subfamily |o--o{ taxon: "subfamily_id"
taxon_genus     |o--o{ taxon: "genus_id"
taxon_epithet   |o--o{ taxon: "epithet_id"

taxon_alias {
    int     alias_id PK
    int     taxon_id "the main taxon for this alias"
    enum    alias_type "('binomial', 'common_name', 'synonym')"
    string  alias_name
}
taxon ||--o{ taxon_alias: "taxon_id"

taxon_source {
    int     source_id PK
    int     taxon_id
    string  source_database "name of source database"
    int     source_record_id "PK of source record"
    string  source_string "the raw line from which this taxon was built"
}
taxon ||--|{ taxon_source: "taxon_id"

species {
    int         species_id PK
    timestamp   created_at
}

species_taxon {
    int species_id PK,FK "compound PK"
    int taxon_id PK,FK "compound PK"
}
taxon ||--|{ species_taxon: "taxon_id"
species ||--|{ species_taxon: "species_id"

subgraph species_data
    "the species-specific data tables"
end
species_data }o--|| species: "species_id"
```

## Data Example
- `import_insidewood.insidwood_import(1)`
    - taxon: `ACANTHACEAE Justicia adhatoda L. (AWN-PEELE-MUL, BRENKAR, MALABAR NU, VASAK)|Synonym: ACANTHACEAE Adhatoda vasica Nees`
- taxon tree 1
   - taxon_family (1)
      - family_name: `acanthaceae`
   - taxon_genus (1)
      - family_id: 1
      - genus_name: `justicia`
   - taxon_epithet (1)
      - genus_id: 1
      - epithet: `adhatoda`
   - taxon (1)
      - family_1: 1
      - genus_id: 1
      - epithet_id: 1
      - taxon_rank: `species`
   - taxon_source (1)
      - taxon_id: 1
      - source_database: `import_insidewood`
      - source_record_id: 1
      - source_string: `ACANTHACEAE Justicia adhatoda L. (AWN-PEELE-MUL, BRENKAR, MALABAR NU, VASAK)|Synonym: ACANTHACEAE Adhatoda vasica Nees`
   - taxon_alias (1)
      - taxon_id: 1
      - alias_type: `binomial`
      - alias_name: `justicia adhatoba`
   - taxon_alias (2)
      - taxon_id: 1
      - alias_type: `common_name`
      - alias_name: `awn-peele-mul`
   - taxon_alias (3)
      - taxon_id: 1
      - alias_type: `common_name`
      - alias_name: `brenkar`
   - taxon_alias (4)
      - taxon_id: 1
      - alias_type: `common_name`
      - alias_name: `malabar nu`
   - taxon_alias (5)
      - taxon_id: 1
      - alias_type: `common_name`
      - alias_name: `vasak`
   - taxon_alias (6)
      - taxon_id: 1
      - alias_type: `synonym`
      - alias_name: `adhatoda vasica`
   - species_taxon (1,1)
      - species_id: 1
      - taxon_id: 1
   - species (1)
      - ... (connects to all species property tables for species:1)
- taxon tree 2
   - taxon_family (1)
      - family_name: `acanthaceae`
   - taxon_genus (2)
      - family_id: 1
      - genus_name: `adhatoda`
   - taxon_epithet (2)
      - genus_id: 2
      - epithet: `vasica`
   - taxon (2)
      - family_1: 1
      - genus_id: 2
      - epithet_id: 2
      - taxon_rank: `species`
   - taxon_source (2)
      - taxon_id: 2
      - source_database: `import_insidewood`
      - source_record_id: 1
      - source_string: `ACANTHACEAE Justicia adhatoda L. (AWN-PEELE-MUL, BRENKAR, MALABAR NU, VASAK)|Synonym: ACANTHACEAE Adhatoda vasica Nees`
   - species_taxon (1,2)
      - species_id: 1 <-- this links this second tree to the same species as tree 1
      - taxon_id: 2


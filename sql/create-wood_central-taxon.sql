use wood_central;    -- these are part of the canonical table structure
set default_storage_engine = InnoDB;

-- drop table species_taxon, taxon_source, taxon_alias, taxon, taxon_epithet, taxon_genus, taxon_subfamily, taxon_family;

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
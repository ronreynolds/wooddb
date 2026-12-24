use wood_central;    -- these are part of the canonical table structure
set default_storage_engine = InnoDB;

-- drop table species_common_name, common_name, taxon_synonym, taxon_species, taxon_genus, taxon_family;

-- Family level
create table if not exists taxon_family (
    family_id     int auto_increment primary key,
    family_name   varchar(255) not null unique
);

-- Genus level
create table if not exists taxon_genus (
    genus_id      int auto_increment primary key,
    family_id     int not null references taxon_family(family_id),
    genus_name    varchar(255) not null,
    unique key (family_id, genus_name)
);

-- Species / infraspecific level
create table if not exists taxon_species (
    species_id    int auto_increment primary key,
    genus_id      int not null references taxon_genus(genus_id),
    epithet       varchar(255) not null,
    author        varchar(255),          -- "l.", "nees", etc.
    binomial      varchar(500) not null unique comment "genus + epiphet",
    unique key (genus_id, epithet, author)
);

-- Synonyms (references species by name/author, not by ID, because
-- synonym resolution is a research question, not a structural one)
create table if not exists taxon_synonym (
    synonym_id    int auto_increment primary key,
    species_id    int not null references taxon_species(species_id),   -- the accepted name it maps to
    family_name   varchar(255) not null,   -- family of the synonym (for lookup)
    genus_name    varchar(255) not null,   -- genus of the synonym
    species_name  varchar(255) not null,   -- the synonym's full epithet
    unique key (family_name, genus_name, species_name)
);

-- Local/common names
create table if not exists common_name (
    name_id       int auto_increment primary key,
    name          varchar(255) unique   -- "awn-peele-mul", "brenkar", etc.
);

-- maps common-name to species (supports many-to-many relationship)
create table if not exists species_common_name (
    name_id       int not null references common_name(name_id),
    species_id    int not null references taxon_species(species_id),
    unique key (name_id, species_id)
);
use wood_db;    -- probably not worth it to create a whole separate DB for these tables
set default_storage_engine = InnoDB;

-- Family level
create table taxon_family (
    family_id     int auto_increment primary key,
    family_name   varchar(255) not null unique
);

-- Genus level
create table taxon_genus (
    genus_id      int auto_increment primary key,
    family_id     int not null references taxon_family(family_id),
    genus_name    varchar(255) not null,
    unique key (family_id, genus_name),
    foreign key (family_id) references taxon_family(family_id)
);

-- Species / infraspecific level
create table taxon_species (
    species_id    int auto_increment primary key,
    genus_id      int not null references taxon_genus(genus_id),
    species_name  varchar(255) not null,
    author        varchar(255),          -- "l.", "nees", etc.
    unique key (genus_id, species_name, author),
    foreign key (genus_id) references taxon_genus(genus_id)
);

-- Synonyms (references species by name/author, not by ID, because
-- synonym resolution is a research question, not a structural one)
create table taxon_synonym (
    synonym_id    int auto_increment primary key,
    species_id    int not null references taxon_species(species_id),   -- the accepted name it maps to
    family_name   varchar(255) not null,   -- family of the synonym (for lookup)
    genus_name    varchar(255) not null,   -- genus of the synonym
    species_name  varchar(255) not null,   -- the synonym's full epithet
    unique key (family_name, genus_name, species_name),
    foreign key (species_id) references taxon_species(species_id)
);

-- Local/common names
create table common_name (
    name_id       int auto_increment primary key,
    name          varchar(255) unique   -- "awn-peele-mul", "brenkar", etc.
);

-- maps common-name to species (supports many-to-many relationship)
create table species_common_name (
    name_id       int not null references common_name(name_id),
    species_id    int not null references taxon_species(species_id),
    foreign key (name_id) references common_name(name_id),
    foreign key (species_id) references taxon_species(species_id),
    unique key (name_id, species_id)
);
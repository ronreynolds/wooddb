-- create all the tables in the wood_db; delete them if they already exist
use wood_db;
set default_storage_engine = InnoDB;

-- nuke all the tables (easier than alter table in early days)
drop table species_metadata;
drop table species_name;
drop table species_material_property;
drop table species_feature;
drop table species_endgrain_property;

-- general, not really actionable info, about a species
create table if not exists species_metadata (
    speciesId int primary key comment 'references species(speciesId) on delete cascade',
    rotResistance varchar(1000),
    workability varchar(1000),
    allergiesAndToxicity varchar(2000),
    pricingAndAvailability varchar(1000),
    sustainability varchar(1000),
    comments varchar(2000),
    foreign key (speciesId) references species(speciesId) on delete cascade -- can't put on PK line
);

create table if not exists species_name (
    speciesNameId int auto_increment primary key,
    speciesId int references species(speciesId) on delete cascade,
    name varchar(100) not null comment 'always lower-case',
    type enum ('common', 'trade', 'botanical', 'synonym', 'group'),
    ordinal tinyint not null comment '0 = most common, 1 = second, etc.'
);

create table if not exists species_material_property (
    speciesId int primary key comment 'references species(speciesId) on delete cascade',

    densityMin float comment 'kg/m³',
    densityMax float comment 'kg/m³',

    specificGravBasicMin float,
    specificGravBasicMax float,
    specificGrav12MCMin float,
    specificGrav12MCMax float,

    jankaMin float comment 'kN',
    jankaMax float comment 'kN',
    ruptureModMin float comment 'mPa',
    ruptureModMax float comment 'mPa',
    elasticModMin float comment 'mPa',
    elasticModMax float comment 'mPa',
    crushStrengthMin float comment 'mPa',
    crushStrengthMax float comment 'mPa',

    shrinkRadialMin float comment '%',
    shrinkRadialMax float comment '%',
    shrinkTangentMin float comment '%',
    shrinkTangentMax float comment '%',
    shrinkTotalMin float comment '%',
    shrinkTotalMax float comment '%',
    tangRadRatioMin float comment '%',
    tangRadRatioMax float comment '%',

    foreign key (speciesId) references species(speciesId) on delete cascade -- can't put on PK line
);

create table if not exists species_feature (
    speciesId int primary key comment 'references species(speciesId) on delete cascade',

    woodType enum ('hardwood', 'softwood', 'monocot'),

    heartwoodColor varchar(100),
    sapwoodColor varchar(100),
    sapwoodDistinctFromHeartwood boolean,

    grainDirection enum('straight', 'wavy', 'interlocked', 'irregular'),
    textureQuality enum('fine', 'medium', 'coarse', 'uniform'),

    hasDistinctOdor boolean,

    odorQuality varchar(200) comment 'mild, pungent, unpleasant, sweet, fruity',
    uvFluorescence varchar(200) comment 'null if none; otherwise a semi-objective color/region description',

    colorProse varchar(1000),
    grainProse varchar(1000),
    odorProse varchar(1000),

    foreign key (speciesId) references species(speciesId) on delete cascade -- can't put on PK line
);

create table if not exists species_endgrain_property (
    speciesId int primary key comment 'references species(speciesId) on delete cascade',
    
    ringPorosity enum('ring_porous', 'semi_ring_porous', 'diffuse_porous', 'none'), -- null = unknown/TBD
    vesselArrangements set('exclusively_solitary', 'tangential_band', 'radial_multiseriate', 'diffuse', 'cluster', 'variable',
    'chain', 'dendritic', 'diagonal_radial', 'radial_multiple', 'solitary_and_radial_multiple', 'random'),
    earlyVesselSize enum ('small', 'medium', 'large', 'very_large'),
    lateVesselSize enum ('small', 'medium', 'large', 'very_large'),
    vesselFrequency enum ('very_few', 'few', 'moderate', 'many', 'very_many'),
    hasVesselContents boolean,
    hasTyloses boolean,
    vesselContentColor enum ('dark', 'light', 'reddish', 'reddish_brown'),

    bool?   hasChristmasTrees 'paratracheal parenchyma, vasicentric-triangular'
    enum?   parenchymaType ''apotracheal', 'paratracheal', 'banded', 'diffuse''
    set?    parenchyma ''diffuse_in_aggregates', 'vasicentric', 'winged', 'lozenge', 'confluent', 'unilateral', 'banded', 'marginal', 'reticulate', 'scalariform''

    set?    rayWidth 'narrow, medium, wide, very_wide'
    enum?   secondaryRayWidth 'narrow, medium, wide, very_wide'
    enum?   raySpacing 'close, normal, wide'

    bool?   aggregateRaysPresent 'clusters of many narrow rays that appear as one'
    bool?   nodedRaysPresent 'rays that swell (have nodes) at each annual ring boundary'

    bool?   hasAxialResinCanals 'that can be seen on the axial face'
    bool?   hasRadialResinCanals 'that can be seen on the axial face'
    enum?   latewoodContrast 'none, gradual, abrupt'

    text?   porosityProse
    text?   arrangementProse
    text?   vesselProse
    text?   rayProse
    text?   parenchymaProse
    text?   endgrainProse

    foreign key (speciesId) references species(speciesId) on delete cascade -- can't put on PK line
);

create table species_sidegrain_property (
    int     speciesId PK, FK 'references species(speciesId) on delete cascade'

    bool?   hasInterlockedGrain
    bool?   hasRayFleck
    bool?   hasFiguredGrain
    bool?   hasHighLuster
    bool?   hasAxialResinCanals 'that can be seen on the tangential face'
    bool?   hasRadialResinCanals 'that can be seen on the tangential face'

    enum?   rayVisibility 'invisible, faint, visible, prominent'
    enum?   rayHeight 'fine, medium, coarse, variable'
    enum?   rayStory 'non_storied, coarse, medium, fine'

    text?   grainDescription
)
species ||--|| species_sidegrain_property: 'speciesId'

create table species_resource (
    int             referenceId PK 'table stores external (URL) references to/for a species'
    int             speciesId FK 'references species(speciesId) on delete cascade'
    enum            source 'wood_database, hobbit_house, got_wood'
    varchar(512)    url
    varchar(255)?   title 'title of page; easier to grok than the URL most likely'
    varchar(255)?   notes 'personal notes on the page'
)
species ||--|( species_resource: 'speciesId'

create table species_image (
    int     speciesId FK 'references species(id) on delete cascade'
    int     imageId FK 'references image(imageId) on delete cascade'
    blob    compoundKey PK '(speciesId, imageId)'
)
species ||--o( species_image: 'speciesId'

create table image (
    int             imageId PK
    varchar(512)    sourceUrl
    varchar(512)?   filePath 'null if it hasn't been fetched yet'
    text            mimeType
    int             sizeBytes
    datetime?       lastFetched 'null if it hasn't been fetched yet'
)
species_image )|--|| image: 'imageId'

create table use_category (
    int             categoryId PK
    varchar(100)    categoryName UK 'INDEX idxCategoryName (categoryName)'
)
create table species_use (
    int     speciesId FK 'references species(id) on delete cascade'
    int     categoryId FK 'references use_category(categoryId) on delete cascade'
    blob    compoundKey PK '(speciesId, categoryId)'
)
species_use )o--|| use_category: 'categoryId'
species ||--|( species_use: 'speciesId'

create table taxon (
        int         taxonId PK
        enum        rank 'family, genus, species'
        tinytext    taxonName UK
        int?        parentId
        tinytext?   acceptedName 'for synonyms at any rank'
    )

====

CREATE TABLE speciesMetadata (
    speciesId int unsigned not null primary key,

    -- Physical Description
    colorAndAppearance text default null,
    grainAndTexture text default null,

    -- Performance & Behavior
    rotResistance text default null,
    workability text default null,
    allergiesAndToxicity text default null,
    odor text default null,

    -- Commercial & Context
    pricingAndAvailability text default null,
    sustainability text default null,
    commonUses text default null,

    -- Notes
    comments text default null,

    -- Link to original source for full context
    sourceUrl varchar(512) default null,

    foreign key (speciesId) references species(id) on delete cascade
);

create table speciesName (
    id          int unsigned auto_increment primary key,
    speciesId   int unsigned not null,
    name        varchar(100) not null,  -- lower-case
    type        enum ('common', 'trade', 'botanical', 'synonym', 'group') default null,
    ordinal     tinyint unsigned default 0, -- 0 = most common, 1 = second, etc.

    foreign key (speciesId) references species(id) on delete cascade
);

create table speciesMaterialProperty (
    speciesId           int unsigned not null primary key,

    -- density
    densityMin          decimal(8, 2) default null, -- kg/m³
    densityMax          decimal(8, 2) default null,

    -- specific gravity
    specificGravBasicMin decimal(6, 4) default null,
    specificGravBasicMax decimal(6, 4) default null,
    specificGrav12MCMin decimal(6, 4) default null,
    specificGrav12MCMax decimal(6, 4) default null,

    -- hardness & strength
    jankaMin            decimal(10, 0) default null, -- newtons
    jankaMax            decimal(10, 0) default null,
    ruptureModMin       decimal(10, 2) default null, -- mPa
    ruptureModMax       decimal(10, 2) default null,
    elasticModMin       decimal(10, 2) default null, -- mPa
    elasticModMax       decimal(10, 2) default null,
    crushStrengthMin    decimal(10, 2) default null, -- mPa
    crushStrengthMax    decimal(10, 2) default null,

    -- shrinkage
    shrinkRadialMin     decimal(5, 2) default null, -- %
    shrinkRadialMax     decimal(5, 2) default null,
    shrinkTangentMin    decimal(5, 2) default null,
    shrinkTangentMax    decimal(5, 2) default null,
    shrinkTotalMin      decimal(5, 2) default null,
    shrinkTotalMax      decimal(5, 2) default null,
    tangRadRatioMin     decimal(5, 2) default null,
    tangRadRatioMax     decimal(5, 2) default null,

    odorDescription text null,

    foreign key (speciesId) references species(id) on delete cascade
);

create table speciesFeatures (
    speciesId     INT UNSIGNED NOT NULL PRIMARY KEY,

    -- Extracted Color Categories (from prose)
    heartwoodColorCategory ENUM(
        'pale', 'yellow', 'golden', 'orange', 'red', 'brown', 'dark_brown',
        'purple', 'black', 'green', 'blue', 'multi_colored', 'streaked', 'unknown'
    ) DEFAULT NULL,

    sapwoodColorCategory ENUM(
        'white', 'pale', 'yellow', 'brown', 'distinct_from_heartwood', 'unknown'
    ) DEFAULT NULL,

    -- Texture/Figure Flags
    hasHighLuster boolean default false,
    hasFiguredGrain boolean default false, -- curly, quilted, burl, etc.
    grainDirection ENUM('straight', 'wavy', 'interlocked', 'irregular', 'unknown') DEFAULT NULL,
    textureQuality ENUM('fine', 'medium', 'coarse', 'uniform', 'unknown') DEFAULT NULL,

    -- Odor Flags
    hasDistinctOdor boolean default false,
    odorQuality ENUM('mild', 'pungent', 'unpleasant', 'sweet', 'fruity') null,

    -- Raw Prose (for reference and re-parsing)
    colorProse TEXT DEFAULT NULL,
    grainProse TEXT DEFAULT NULL,
    odorProse TEXT DEFAULT NULL,

    FOREIGN KEY (speciesId) REFERENCES species(id) ON DELETE CASCADE
);

create table speciesEndgrain (
    speciesId int unsigned not null primary key,

    -- Porosity
    porosity enum('ring_porous', 'semi_ring_porous', 'diffuse_porous', 'vesselless') DEFAULT NULL,
    poreArrangement enum('tangential_bands', 'radial_multiseriate', 'diffuse', 'clustered', 'variable') DEFAULT NULL,

    -- Key Identifiers
    hasTyloses boolean default false,
    hasChristmasTrees boolean default false,
    hasRayFleck boolean default false,
    hasInterlockedGrain boolean default false,

    -- Parenchyma & Rays
    parenchymaType ENUM('apotracheal', 'paratracheal', 'banded', 'diffuse', 'unknown') DEFAULT NULL,
    rayWidth ENUM('fine', 'medium', 'coarse', 'variable') DEFAULT NULL,
    rayHeight ENUM('fine', 'medium', 'coarse', 'variable') DEFAULT NULL,

    -- Free-text descriptions for detailed ID
    endgrainDescription TEXT DEFAULT NULL,
    grainDescription TEXT DEFAULT NULL,

    FOREIGN KEY (speciesId) REFERENCES species(id) ON DELETE CASCADE,
    INDEX idxPorosity (porosity),
    INDEX idxTyloses (hasTyloses),
    INDEX idxPoreArrangement (poreArrangement)
);

create table species_references (
    id int unsigned auto_increment primary key,
    speciesId int unsigned not null,
    sourceName varchar(64) not null, -- e.g., 'wood-database', 'hobbithouse'
    url varchar(512) not null,
    title varchar(255),
    notes varchar(255),

    foreign key (speciesId) references species(id) on delete cascade
);

create table species_images (
    id int unsigned auto_increment primary key,
    speciesId int unsigned not null,
    filename varchar(255) not null,
    filePath varchar(512) not null, -- relative path on nginx
    imageType enum('endgrain', 'tangential', 'radial', 'sawn', 'bark', 'other') default null,

    foreign key (speciesId) references species(id) on delete cascade
);

CREATE TABLE useCategories (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    categoryName VARCHAR(100) NOT NULL UNIQUE,
    INDEX idxCategoryName (categoryName)
) ENGINE=InnoDB;

CREATE TABLE speciesUses (
    speciesId INT UNSIGNED NOT NULL,
    categoryId INT UNSIGNED NOT NULL,

    FOREIGN KEY (speciesId) REFERENCES species(id) ON DELETE CASCADE,
    FOREIGN KEY (categoryId) REFERENCES useCategories(id) ON DELETE CASCADE,
    PRIMARY KEY (speciesId, categoryId)
) ENGINE=InnoDB;

-- ETL/Normalization book-keeping tables
create table import_status (
    yamlId int unsigned not null primary key,
    speciesId int unsigned default null,
    status enum('pending', 'processing', 'complete', 'skipped', 'needs_review') default 'pending',
    errorMessage text default null,
    reviewedAt timestamp null default null,
    reviewedBy varchar(50) default null,

    foreign key (yamlId) references wood_yaml_import(id) on delete cascade,
    foreign key (speciesId) references species(id) on delete set null,
    index idx_status (status)
);

-- Workflow State Table (for your ETL engine)
create table etl_state (
    id int unsigned auto_increment primary key,
    batchName varchar(64) not null,
    status enum('initialized', 'parsing', 'normalizing', 'inserting', 'complete', 'failed') default 'initialized',
    rowsProcessed int unsigned default 0,
    rowsTotal int unsigned default 0,
    startedAt timestamp default current_timestamp,
    completedAt timestamp null default null,
    errorLog text default null,
    index idx_batch (batchName)
);

-- TODO - create derivative tables with better normalization
-- e.g.,
-- species, common_name, species_common_name (rel), distribution, image (to externalize BLOBs), material_props,
-- vessel_porosity (enum), vessel_arrangement (enum), parenchyma_* (enum), ray_width (enum), ...

-- information about a species group
create table taxon (
    id          int auto_increment primary key,
    rank        enum('family','genus','species') not null,
    name        varchar(255) not null,
    parentId    int null references taxon(id),
    acceptedName varchar(255) null,  -- for synonyms at any rank
    unique key uq_taxon (name)
);

create table ring_porosity (
    id int auto_increment primary key,
    name enum('diffuse-porous','ring-porous','semi-ring-porous') unique not null
);

create table vessel_arrangement (
    id int auto_increment primary key,
    name enum('chains', 'clusters', 'dendritic', 'diagonal/radial', 'exclusively solitary', 'radial multiples', 'solitary and radial multiples', 'tangential bands') unique not null
);

create table vessel_size (
    id int auto_increment primary key,
    name enum('small', 'medium', 'large', 'very large') unique not null
);

create table vessel_frequency (
    id int auto_increment primary key,
    name enum('very few', 'few', 'moderately numerous', 'numerous', 'very numerous') unique not null
);

create table vessel_contents (
    id int auto_increment primary key,
    name enum('dark-colored deposits', 'light-colored deposits', 'reddish deposits', 'reddish/brown deposits', 'tyloses') unique not null
);
insert into vessel_contents (name) values ();

create table parenchyma (
    id int auto_increment primary key,
    name char(20) not null
);
insert into parenchyma (name) 
    values ('diffuse-in-aggregates'), ('vasicentric'), ('winged'), ('lozenge'), ('confluent'), ('unilateral'), ('banded'), ('marginal'), ('reticulate'), ('scalariform');

create table ray_width (
    id int auto_increment primary key,
    name char(20) not null
);
insert into ray_width (name) values ('aggregate rays present'), ('medium'), ('narrow'), ('noded rays present'), ('very wide'), ('wide');

create table ray_spacing (
    id int auto_increment primary key,
    name char(20) not null
);
insert into ray_spacing (name) values ('wide'), ('normal'), ('close');

create table misc_property (
    id int auto_increment primary key,
    name char(20) not null
);
insert into misc_property (name) values ('distinctive odor'), ('froth test positive'), ('uv fluorescent');

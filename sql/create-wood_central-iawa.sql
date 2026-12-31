use wood_central;    -- these are part of the canonical table structure
set default_storage_engine = InnoDB;

--drop table species_iawa_feature, iawa_feature, iawa_feature_category, iawa_feature_category_group;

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
    category_name   varchar(200) not null unique,
    index idx_group_id (group_id) -- Fast lookups: "what categories are in group X?"
);

create table if not exists iawa_feature (
    feature_id          int not null auto_increment primary key,
    feature_wood_type   enum('hardwood', 'softwood') not null,  -- no fossil features are imported so no need to track that
    feature_number      int not null comment 'IAWA feature number (not PK because of wood_type)',
    feature_description text not null,
    feature_category_id int not null references iawa_feature_category(category_id),
    unique key compound_key (feature_number, feature_wood_type),
    index idx_category_id (feature_category_id) -- Fast lookups: "what features are in category X?"
);

create table if not exists species_iawa_feature (
    species_id  int not null references species(species_id),
    feature_id  int not null references iawa_feature(feature_id),
    status      enum ('present', 'varies', 'unknown') not null,
    primary key (species_id, feature_id),
    index idx_feature_id (feature_id) -- Fast lookups: "what species have feature X?"
);
```mermaid
erDiagram
direction TB

subgraph import
    wood_yaml_import {
        int             id PK
        varchar(500)    latinBinomial           "YAML map key (but not unique)"
        datetime        importDate              "default current_timestamp"
        text            sourceJson              "JSON from YAML data for the wood species"
        varchar(500)    woodDatabaseUrl         
        varchar(500)    imageUrl                
        varchar(100)    commonName              
        varchar(100)    binomial                
        varchar(1000)   commonNamesJson         "check (json_valid(commonNamesJson))"
        varchar(200)    distribution            
        varchar(200)    treeSize                
        varchar(1000)   colorAndAppearance      
        varchar(1000)   grainAndTexture         
        varchar(1000)   rotResistance           
        varchar(1000)   workability             
        varchar(1000)   odor                    
        varchar(2000)   allergiesAndToxicity    
        varchar(1000)   pricingAndAvailability  ""  
        varchar(1000)   sustainability          
        varchar(1000)   commonUses              
        varchar(2000)   comments                
        varchar(500)    endGrainImage           
        varchar(500)    endGrain10xImage        
        varchar(500)    edgeGrainImage          
        varchar(100)    averageDryWeight        
        varchar(100)    specificGravity         
        varchar(100)    jankaHardness           
        varchar(100)    ruptureModulus          
        varchar(100)    elasticModulus          
        varchar(100)    crushingStrength        
        varchar(200)    shrinkage               
        varchar(1000)   porosity                
        varchar(1000)   arrangement             
        varchar(1000)   vessels                 
        varchar(1000)   parenchyma              
        varchar(1000)   rays                    
        varchar(1000)   lookalikes              
        varchar(1000)   notes
        boolean         processed               "default false"
    }
    
    subgraph etl
    import_status {
        int         yamlId PK, FK "foreign key (yamlId) references wood_yaml_import(id) on delete cascade"
        int         speciesId FK "foreign key (speciesId) references species(id) on delete set null"
        int         speciesId
        enum        status "indexed; 'pending', 'processing', 'complete', 'skipped', 'needs_review'"
        text        errorMessage
        timestamp   reviewedAt
        varchar(50) reviewedBy
    }
    wood_yaml_import ||--|| import_status: "yamlId"

    etl_state {
        int         id PK
        varchar(64) batchName "index idx_batch (batchName)"
        enum        status "'initialized', 'parsing', 'normalizing', 'inserting', 'complete', 'failed'"
        int         rowsProcessed
        int         rowsTotal
        timestamp   startedAt
        timestamp   completedAt
        text        errorLog
    }
    end
end

species {
    int id PK
    varchar(100) binomial UK "lower-case"
}
import_status ||--|| species: "speciesId"

speciesMetadata {
    int speciesId PK, FK "foreign key (speciesId) references species(id) on delete cascade"

    text colorAndAppearance
    text grainAndTexture

    text rotResistance
    text workability
    text allergiesAndToxicity
    text odor

    text pricingAndAvailability
    text sustainability
    text commonUses

    text comments
    varchar(512) sourceUrl
}
species ||--|| speciesMetadata: "speciesId"

speciesName {
    int             id PK
    int             speciesId FK "foreign key (speciesId) references species(id) on delete cascade"
    varchar(100)    name "not null; lower-case"
    enum            type "common, trade, botanical, synonym, group"
    tinyint         ordinal "0 = most common, 1 = second, etc."
}
species ||--|{ speciesName: "speciesId"

speciesMaterialProperty {
    int     speciesId PK, FK "foreign key (speciesId) references species(id) on delete cascade"
    decimal densityMin "kg/m³"
    decimal densityMax
    decimal specificGravBasicMin
    decimal specificGravBasicMax
    decimal specificGrav12MCMin 
    decimal specificGrav12MCMax

    decimal jankaMin "kN"
    decimal jankaMax
    decimal ruptureModMin  
    decimal ruptureModMax
    decimal elasticModMin "mPa"
    decimal elasticModMax
    decimal crushStrengthMin "mPa"
    decimal crushStrengthMax
    
    decimal shrinkRadialMin "%" 
    decimal shrinkRadialMax  
    decimal shrinkTangentMin 
    decimal shrinkTangentMax 
    decimal shrinkTotalMin   
    decimal shrinkTotalMax   
    decimal tangRadRatioMin  
    decimal tangRadRatioMax  
    
    text    odorDescription
}
species ||--|| speciesMaterialProperty: "speciesId"

speciesFeature {
    int     speciesId PK, FK "foreign key (speciesid) references species(id) on delete cascade"
    enum    heartwoodColorCategory "'pale', 'yellow', 'golden', 'orange', 'red', 'brown', 'dark_brown', 'purple', 'black', 'green', 'blue', 'multi_colored', 'streaked', 'unknown'"
    text    sapwoodColorCategory "'white', 'pale', 'yellow', 'brown', 'distinct_from_heartwood', 'unknown'"
    boolean hasHighLuster
    boolean hasFiguredGrain "curly, quilted, burl, etc."
    boolean hasRayFleck
    enum    grainDirection "'straight', 'wavy', 'interlocked', 'irregular', 'unknown'"
    enum    textureQuality "'fine', 'medium', 'coarse', 'uniform', 'unknown'"

    boolean hasDistinctOdor
    text    odorQuality "'mild', 'pungent', 'unpleasant', 'sweet', 'fruity'"
    
    text    colorProse
    text    grainProse
    text    odorProse
}
species ||--|| speciesFeature: "speciesId"

speciesGrainProperty { 
    int     speciesId PK, FK "foreign key (speciesid) references species(id) on delete cascade"

    enum    ringPorosity "indexed; 'ring_porous', 'semi_ring_porous', 'diffuse_porous', 'vesselless'"
    enum    vesselArrangement "indexed; 'tangential_bands', 'radial_multiseriate', 'diffuse', 'clustered', 'variable'"
    
    boolean hasTyloses "indexed"
    boolean hasChristmasTrees
    boolean hasInterlockedGrain

    enum    parenchymaType "'apotracheal', 'paratracheal', 'banded', 'diffuse', 'unknown'"
    enum    rayWidth "'fine', 'medium', 'coarse', 'variable'"
    enum    rayHeight "'fine', 'medium', 'coarse', 'variable'"
    enum    rayStory "..."

    boolean hasResinCanals
    enum    resinCanalType "'axial', 'radial', 'both'"
    enum    rayVisibility "'invisible', 'faint', 'visible', 'prominent'"
    enum    latewoodContrast "'none', 'gradual', 'abrupt'"

    text    endgrainDescription
    text    grainDescription
}
species ||--|| speciesGrainProperty: "speciesId"

speciesReference {
    int             id PK
    int             speciesId FK    "foreign key (speciesId) references species(id) on delete cascade"
    varchar(64)     sourceName      "'wood-database', 'hobbit-house', 'got-wood'"
    varchar(512)    url
    varchar(255)    title
    varchar(255)    notes
}
species ||--|{ speciesReference: "speciesId"

speciesImage {
    int             id PK
    int             speciesId FK "foreign key (speciesId) references species(id) on delete cascade"
    varchar(512)    sourceUrl
    varchar(512)    filePath
}
species ||--|{ speciesImage: "speciesId"

useCategory {
    int             id PK
    varchar(100)    categoryName UK "INDEX idxCategoryName (categoryName)"
}
speciesUse { 
    int     speciesId FK "foreign key (speciesid) references species(id) on delete cascade"
    int     categoryId FK "foreign key (categoryid) references usecategories(id) on delete cascade"
    blob    compoundKey PK "(speciesId, categoryId)"
}
speciesUse }o--|| useCategory: "categoryId"
species ||--|{ speciesUse: "speciesId"

```
[Mermaid ER Doc](https://mermaid.js.org/syntax/entityRelationshipDiagram.html)
```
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

create table porosity (
id int auto_increment primary key,
name char(20) not null
);
insert into porosity (name) values ('diffuse-porous'), ('ring-porous'), ('semi-ring-porous');

create table vessel_arrangement (
id int auto_increment primary key,
name char(20) not null
);
insert into vessel_arrangement (name)
values ('chains'), ('clusters'), ('dendritic'), ('diagonal/radial'), ('exclusively solitary'), ('radial multiples'), ('solitary and radial multiples'), ('tangential bands');

create table vessel_size (
id int auto_increment primary key,
name char(20) not null
);
insert into vessel_size (name) values ('small'), ('medium'), ('large'), ('very large');

create table vessel_frequency (
id int auto_increment primary key,
name char(20) not null
);
insert into vessel_frequency (name) values ('very few'), ('few'), ('moderately numerous'), ('numerous'), ('very numerous');

create table vessel_contents (
id int auto_increment primary key,
name char(20) not null
);
insert into vessel_contents (name) values ('dark-colored deposits'), ('light-colored deposits'), ('reddish deposits'), ('reddish/brown deposits'), ('tyloses');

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
```
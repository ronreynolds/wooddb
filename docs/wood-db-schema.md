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
        bool         processed               "default false"
    }
    
    subgraph etl
    import_status {
        int         yamlId PK, FK "foreign key (yamlId) references wood_yaml_import(id) on delete cascade"
        int         speciesId FK "foreign key (speciesId) references species(id) on delete set null"
        int         speciesId
        enum        status "indexed; 'pending', 'processing', 'complete', 'skipped', 'needs_review'"
        text        errorMessage
    }
    wood_yaml_import ||--|| import_status: "yamlId"

    etl_state {
        int         etlStateId PK
        varchar(64) batchName "index idx_batch (batchName)"
        enum?       status "initialized, parsing, normalizing, inserting, complete, failed"
        int?        rowsProcessed
        int?        rowsTotal
        timestamp?  startedAt
        timestamp?  completedAt
        text?       errorLog
    }
    end
end

species {
    int speciesId PK
    varchar(100) binomial UK "lower-case"
}
import_status ||--|| species: "speciesId"

speciesMetadata {
    int     speciesId PK, FK "foreign key (speciesId) references species(speciesId) on delete cascade"
    text?   rotResistance
    text?   workability
    text?   allergiesAndToxicity
    text?   pricingAndAvailability
    text?   sustainability
    text?   comments
}
species ||--|| speciesMetadata: "speciesId"

speciesName {
    int             speciesNameId PK
    int             speciesId FK "foreign key (speciesId) references species(speciesId) on delete cascade"
    varchar(100)    name "lower-case"
    enum?           type "common, trade, botanical, synonym, group"
    tinyint         ordinal "0 = most common, 1 = second, etc."
}
species ||--|{ speciesName: "speciesId"

speciesMaterialProperty {
    int         speciesId PK, FK "foreign key (speciesId) references species(speciesId) on delete cascade"
    decimal?    densityMin "kg/m³"
    decimal?    densityMax
    decimal?    specificGravBasicMin
    decimal?    specificGravBasicMax
    decimal?    specificGrav12MCMin 
    decimal?    specificGrav12MCMax

    decimal?    jankaMin "kN"
    decimal?    jankaMax
    decimal?    ruptureModMin  
    decimal?    ruptureModMax
    decimal?    elasticModMin "mPa"
    decimal?    elasticModMax
    decimal?    crushStrengthMin "mPa"
    decimal?    crushStrengthMax
    
    decimal?    shrinkRadialMin "%" 
    decimal?    shrinkRadialMax  
    decimal?    shrinkTangentMin 
    decimal?    shrinkTangentMax 
    decimal?    shrinkTotalMin   
    decimal?    shrinkTotalMax   
    decimal?    tangRadRatioMin  
    decimal?    tangRadRatioMax  
    
    text?       odorDescription
}
species ||--|| speciesMaterialProperty: "speciesId"

speciesFeature {
    int     speciesId PK, FK "foreign key (speciesid) references species(speciesId) on delete cascade"
    enum?   heartwoodColorCategory "'pale', 'yellow', 'golden', 'orange', 'red', 'brown', 'dark_brown', 'purple', 'black', 'green', 'blue', 'multi_colored', 'streaked'"
    text?   sapwoodColorCategory "'white', 'pale', 'yellow', 'brown'"
    bool?   sapwoodDistinctFromHeartwood

    bool?   hasHighLuster
    bool?   hasFiguredGrain "curly, quilted, burl, etc."
    bool?   hasRayFleck
    
    enum?   grainDirection "'straight', 'wavy', 'interlocked', 'irregular'"
    enum?   textureQuality "'fine', 'medium', 'coarse', 'uniform'"

    bool?   hasDistinctOdor
    text?   odorQuality "'mild', 'pungent', 'unpleasant', 'sweet', 'fruity'"

    text?   uvFluorescence "null if none; otherwise a semi-objective color/region description"
    
    text?   colorProse
    text?   grainProse
    text?   odorProse
}
species ||--|| speciesFeature: "speciesId"

speciesGrainProperty { 
    int     speciesId PK, FK "foreign key (speciesid) references species(speciesId) on delete cascade"

    enum?   ringPorosity "indexed; 'ring_porous', 'semi_ring_porous', 'diffuse_porous', 'vesselless'"
    enum?   vesselArrangement "indexed; exclusively_solitary, 'tangential_band', 'radial_multiseriate', 'diffuse', 'cluster', 'variable', 'chain', 'dendritic', 'diagonal_radial', 'radial_multiple', 'solitary_and_radial_multiple', 'random'"
    enum?   vesselSize "'small', 'medium', 'large', 'very_large'"
    enum?   vesselFrequency "'very_few', 'few', 'moderate', 'many', 'very_many'"
    enum?   vesselContents "'dark_deposits', 'light_deposits', 'reddish_deposits', 'reddish_brown_deposits', 'tyloses', 'none'"

    bool?   hasChristmasTrees "paratracheal parenchyma, vasicentric-triangular"
    enum?   parenchymaType "'apotracheal', 'paratracheal', 'banded', 'diffuse'"
    enum?   parenchyma "'diffuse_in_aggregates', 'vasicentric', 'winged', 'lozenge', 'confluent', 'unilateral', 'banded', 'marginal', 'reticulate', 'scalariform'"

    bool?   hasInterlockedGrain

    enum?   rayWidth "narrow, medium, wide, very_wide, variable"
    bool?   aggregateRaysPresent
    bool?   nodedRaysPresent
    enum?   rayHeight "fine, medium, coarse, variable"
    enum?   raySpacing "close, normal, wide"
    enum?   rayStory "non_storied, coarse, medium, fine"

    bool?   hasResinCanals "true for many softwoods; false for all hardwoods"
    enum?   resinCanalType "axial, radial, axial_and_radial"
    enum?   rayVisibility "invisible, faint, visible, prominent"
    enum?   latewoodContrast "none, gradual, abrupt"

    text?   endgrainDescription
    text?   grainDescription
}
species ||--|| speciesGrainProperty: "speciesId"

speciesReference {
    desc            ription "stores external (URL) references to/for this species"
    int             referenceId PK
    int             speciesId FK "foreign key (speciesId) references species(speciesId) on delete cascade"
    enum            source "wood_database, hobbit_house, got_wood"
    varchar(512)    url
    varchar(255)?   title "title of page; easier to grok than the URL most likely"
    varchar(255)?   notes "personal notes on the page"
}
species ||--|{ speciesReference: "speciesId"

speciesImage {
    int     speciesId FK "foreign key (speciesId) references species(id) on delete cascade"
    int     imageId FK "foreign key (imageId) references image(imageId) on delete cascade"
    blob    compoundKey PK "(speciesId, imageId)"
}
species ||--o{ speciesImage: "speciesId"

image {
    int             imageId PK
    varchar(512)    sourceUrl
    varchar(512)?   filePath "null if it hasn't been fetched yet"
    text            mimeType
    int             sizeBytes
    datetime?       lastFetched "null if it hasn't been fetched yet"
}
speciesImage }|--|| image: "imageId"

useCategory {
    int             categoryId PK
    varchar(100)    categoryName UK "INDEX idxCategoryName (categoryName)"
}
speciesUse { 
    int     speciesId FK "foreign key (speciesid) references species(id) on delete cascade"
    int     categoryId FK "foreign key (categoryid) references useCategory(categoryId) on delete cascade"
    blob    compoundKey PK "(speciesId, categoryId)"
}
speciesUse }o--|| useCategory: "categoryId"
species ||--|{ speciesUse: "speciesId"

subgraph WIP
    taxon {
        int         taxonId PK
        enum        rank "family, genus, species"
        tinytext    taxonName UK
        int?        parentId
        tinytext?   acceptedName "for synonyms at any rank"
    }
end
```
[Mermaid ERD Doc](https://mermaid.js.org/syntax/entityRelationshipDiagram.html)
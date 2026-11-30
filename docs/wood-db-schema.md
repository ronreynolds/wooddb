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
        bool            processed               "default false"
    }
    
    subgraph etl
    import_status {
        int         yamlId PK, FK "references wood_yaml_import(id) on delete cascade"
        int         speciesId FK "references species(speciesId) on delete set null"
        int         speciesId
        enum        status "indexed; pending, processing, complete, skipped, needs_review"
        text        errorMessage
    }
    wood_yaml_import ||--|| import_status: "yamlId"

    etl_batch_state {
        int         batchRunId PK "auto_increment"
        varchar(64) batchName "index idx_batch (batchName)"
        enum?       status "initialized, parsing, normalizing, inserting, complete, failed"
        int         rowsProcessed "default 0"
        int         rowsTotal "default 0"
        timestamp   startedAt "default current_timestamp"
        timestamp?  completedAt
        text?       errorLog
    }
    end
end

species {
    int speciesId PK "auto_increment"
    varchar(100) binomial UK "lower-case"
}
import_status ||--|| species: "speciesId"

species_metadata {
    int     speciesId PK, FK "references species(speciesId) on delete cascade"
    text?   rotResistance
    text?   workability
    text?   allergiesAndToxicity
    text?   pricingAndAvailability
    text?   sustainability
    text?   comments
}
species ||--|| species_metadata: "speciesId"

species_mame {
    int             speciesNameId PK
    int             speciesId FK "references species(speciesId) on delete cascade"
    varchar(100)    name "lower-case"
    enum?           type "common, trade, botanical, synonym, group"
    tinyint         ordinal "0 = most common, 1 = second, etc."
}
species ||--|{ species_name: "speciesId"

species_material_property {
    int         speciesId PK, FK "references species(speciesId) on delete cascade"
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
species ||--|| species_material_property: "speciesId"

species_feature {
    int     speciesId PK, FK "references species(speciesId) on delete cascade"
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
species ||--|| species_feature: "speciesId"

species_grain_property { 
    int     speciesId PK, FK "references species(speciesId) on delete cascade"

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
species ||--|| species_grain_property: "speciesId"

species_reference {
    desc            ription "stores external (URL) references to/for this species"
    int             referenceId PK
    int             speciesId FK "references species(speciesId) on delete cascade"
    enum            source "wood_database, hobbit_house, got_wood"
    varchar(512)    url
    varchar(255)?   title "title of page; easier to grok than the URL most likely"
    varchar(255)?   notes "personal notes on the page"
}
species ||--|{ species_reference: "speciesId"

species_image {
    int     speciesId FK "references species(id) on delete cascade"
    int     imageId FK "references image(imageId) on delete cascade"
    blob    compoundKey PK "(speciesId, imageId)"
}
species ||--o{ species_image: "speciesId"

image {
    int             imageId PK
    varchar(512)    sourceUrl
    varchar(512)?   filePath "null if it hasn't been fetched yet"
    text            mimeType
    int             sizeBytes
    datetime?       lastFetched "null if it hasn't been fetched yet"
}
species_image }|--|| image: "imageId"

use_category {
    int             categoryId PK
    varchar(100)    categoryName UK "INDEX idxCategoryName (categoryName)"
}
species_use { 
    int     speciesId FK "references species(id) on delete cascade"
    int     categoryId FK "references use_category(categoryId) on delete cascade"
    blob    compoundKey PK "(speciesId, categoryId)"
}
species_use }o--|| use_category: "categoryId"
species ||--|{ species_use: "speciesId"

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
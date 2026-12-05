```mermaid
erDiagram
direction TB

subgraph wooddatabase
    wooddatabase_import {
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

    wooddatabase_import_status {
        int         yamlId PK, FK "references wooddatabase_import(id) on delete cascade"
        int         speciesId FK "references species(speciesId) on delete set null"
        int         speciesId
        enum        status "indexed; pending, processing, complete, skipped, needs_review"
        text        errorMessage
    }
    wooddatabase_import ||--|| wooddatabase_import_status: "yamlId"
end

subgraph insidewood 
    insidewood_import {
        int             importId PK "auto_increment"
        enum            woodType "Modern Hardwood, Modern Softwood"
        varchar(1000)   taxon UK "family binomial authority [common-name*] [synonym*]; indexed"
        varchar(500)    insidewoodUrl
        datetime        importDate "default current_timestamp"
        bool            processed "default false"
    }

    insidewood_import_feature {
        int     importId FK "references insidewood_import(id) on delete cascade"
        int     featureId FK "references iawa_feature(id) on delete cascade"
        enum    status "present, varies, unknown"
        binary  compoundKey PK "(importId, featureId)"
    }
    insidewood_import ||--o{ insidewood_import_feature: "importId"
    insidewood_import_feature  }|--||  iawa_feature: "featureId"
    
    iawa_feature {
        int     featureId PK "auto_increment; easier to reference than featureNumber + woodType"
        enum    woodType "Modern Hardwood, Modern Softwood; default: Modern Hardwood" 
        int     featureNumber "IAWA feature number"
        text    featureDescription
        binary  compoundKey UK "(featureNumber, woodType)"
    }
    
    insidewood_import_status {
        int         importId PK, FK "references insidewood_import(id) on delete cascade"
        int         speciesId FK "references species(speciesId) on delete set null"
        int         speciesId
        enum        status "indexed; pending, processing, complete, skipped, needs_review"
        text        errorMessage
    }
    insidewood_import ||--|| insidewood_import_status: "importId"
end

subgraph etl
etl_batch_state {
    int             batchRunId PK "auto_increment"
    varchar(64)     batchName "index idx_batch (batchName); e.g. 'wooddatabase-import', 'hobbithouse-normalize', 'insidewood-import'"
    varchar(200)    batchDescription "description of the records processed in this batch"
    enum?           status "initialized, parsing, normalizing, inserting, complete, failed"
    int             rowsProcessed "default 0"
    int             rowsTotal "default 0"
    timestamp       startedAt "default current_timestamp"
    timestamp?      completedAt
    text?           errorLog
}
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

species_name {
    int             speciesNameId PK
    int             speciesId FK "references species(speciesId) on delete cascade"
    varchar(100)    name "lower-case"
    enum?           type "common, trade, botanical, synonym, group"
    tinyint         ordinal "0 = most common, 1 = second, etc."
}
species }|--|{ species_name: "speciesId"

species_material_property {
    int     speciesId PK, FK "references species(speciesId) on delete cascade"
    
    float?  densityMin "kg/m³"
    float?  densityMax
    float?  specificGravBasicMin
    float?  specificGravBasicMax
    float?  specificGrav12MCMin 
    float?  specificGrav12MCMax

    float?  jankaMin "kN"
    float?  jankaMax
    float?  ruptureModMin  
    float?  ruptureModMax
    float?  elasticModMin "mPa"
    float?  elasticModMax
    float?  crushStrengthMin "mPa"
    float?  crushStrengthMax
    
    float?  shrinkRadialMin "%" 
    float?  shrinkRadialMax  
    float?  shrinkTangentMin 
    float?  shrinkTangentMax 
    float?  shrinkTotalMin   
    float?  shrinkTotalMax   
    float?  tangRadRatioMin  
    float?  tangRadRatioMax  
}
species ||--|| species_material_property: "speciesId"

species_feature {
    int     speciesId PK, FK "references species(speciesId) on delete cascade"
    
    enum    woodType "hardwood, softwood, monocot"
    enum?   heartwoodColorCategory "'pale', 'yellow', 'golden', 'orange', 'red', 'brown', 'dark_brown', 'purple', 'black', 'green', 'blue', 'multi_colored', 'streaked'"
    text?   sapwoodColorCategory "'white', 'pale', 'yellow', 'brown'"
    bool?   sapwoodDistinctFromHeartwood
 
    enum?   grainDirection "'straight', 'wavy', 'interlocked', 'irregular'"
    enum?   textureQuality "'fine', 'medium', 'coarse', 'uniform'"

    bool?   hasDistinctOdor
    text?   odorQuality "mild, pungent, unpleasant, sweet, fruity"

    text?   uvFluorescence "null if none; otherwise a semi-objective color/region description"
    
    text?   colorProse
    text?   grainProse
    text?   odorProse
}
species ||--|| species_feature: "speciesId"

species_endgrain_property { 
    int     speciesId PK, FK "references species(speciesId) on delete cascade"

    enum?   ringPorosity "indexed; 'ring_porous', 'semi_ring_porous', 'diffuse_porous', 'vesselless'"
    enum?   primaryVesselArrangement "indexed; exclusively_solitary, tangential_band, radial_multiseriate, diffuse, cluster, variable, chain, dendritic, diagonal_radial, radial_multiple, solitary_and_radial_multiple, random"
    enum?   secondaryVesselArrangement "indexed; exclusively_solitary, tangential_band, radial_multiseriate, diffuse, cluster, variable, chain, dendritic, diagonal_radial, radial_multiple, solitary_and_radial_multiple, random"

    enum?   earlyVesselSize "'small', 'medium', 'large', 'very_large'"
    enum?   lateVesselSize "'small', 'medium', 'large', 'very_large'"
    enum?   vesselFrequency "'very_few', 'few', 'moderate', 'many', 'very_many'"
    bool?   hasVesselContents
    enum?   vesselContentColor "dark, light, reddish, reddish_brown, tyloses (white/grey?)"

    bool?   hasChristmasTrees "paratracheal parenchyma, vasicentric-triangular"
    enum?   parenchymaType "'apotracheal', 'paratracheal', 'banded', 'diffuse'"
    set?    parenchyma "'diffuse_in_aggregates', 'vasicentric', 'winged', 'lozenge', 'confluent', 'unilateral', 'banded', 'marginal', 'reticulate', 'scalariform'"

    set?    rayWidth "narrow, medium, wide, very_wide"
    enum?   secondaryRayWidth "narrow, medium, wide, very_wide"
    enum?   raySpacing "close, normal, wide"
    
    bool?   aggregateRaysPresent "clusters of many narrow rays that appear as one"
    bool?   nodedRaysPresent "rays that swell (have nodes) at each annual ring boundary"

    bool?   hasAxialResinCanals "that can be seen on the axial face"
    bool?   hasRadialResinCanals "that can be seen on the axial face"
    enum?   latewoodContrast "none, gradual, abrupt"

    text?   porosityProse
    text?   arrangementProse
    text?   vesselProse
    text?   rayProse
    text?   parenchymaProse
    text?   endgrainProse
}
species ||--|| species_endgrain_property: "speciesId"

species_sidegrain_property {
    int     speciesId PK, FK "references species(speciesId) on delete cascade"

    bool?   hasInterlockedGrain
    bool?   hasRayFleck
    bool?   hasFiguredGrain
    bool?   hasHighLuster
    bool?   hasAxialResinCanals "that can be seen on the tangential face"
    bool?   hasRadialResinCanals "that can be seen on the tangential face"
    
    enum?   rayVisibility "invisible, faint, visible, prominent"
    enum?   rayHeight "fine, medium, coarse, variable"
    enum?   rayStory "non_storied, coarse, medium, fine"

    text?   grainDescription
}
species ||--|| species_sidegrain_property: "speciesId"

species_resource {
    int             referenceId PK "table stores external (URL) references to/for a species"
    int             speciesId FK "references species(speciesId) on delete cascade"
    enum            source "wood_database, hobbit_house, got_wood"
    varchar(512)    url
    varchar(255)?   title "title of page; easier to grok than the URL most likely"
    varchar(255)?   notes "personal notes on the page"
}
species ||--|{ species_resource: "speciesId"

species_image {
    int     speciesId FK "references species(id) on delete cascade"
    int     imageId FK "references image(imageId) on delete cascade"
    binary  compoundKey PK "(speciesId, imageId)"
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
    binary  compoundKey PK "(speciesId, categoryId)"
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
# import_wooddatabase schema
## SQL (as of 2026-12-24)
```sql
create table if not exists wooddatabase_import (
    importId                int auto_increment primary key,
    latinBinomial           varchar(500) not null comment 'binomial + synonyms, akas, formerly-known-as, etc.',
    woodDatabaseUrl         varchar(500) not null unique comment 'as this identifies the source document it MUST be unique',
    imageUrl                varchar(500) comment 'the main image show in thumbnails, typically of side-grain',
    commonName              varchar(100) comment 'main comment name show in title',
    binomial                varchar(100),
    commonNamesJson         text comment 'a CSV of all the common names',
    distribution            varchar(200),
    treeSize                varchar(200),
    colorAndAppearance      text,
    grainAndTexture         text,
    rotResistance           text,
    workability             text,
    odor                    text,
    allergiesAndToxicity    text,
    pricingAndAvailability  text,
    sustainability          text,
    commonUses              text,
    comments                text,
    endGrainImage           varchar(500),
    endGrain10xImage        varchar(500),
    edgeGrainImage          varchar(500),
    averageDryWeight        varchar(100),
    specificGravity         varchar(100),
    jankaHardness           varchar(100),
    ruptureModulus          varchar(100),
    elasticModulus          varchar(100),
    crushingStrength        varchar(100),
    shrinkage               varchar(200),
    porosity                text,
    arrangement             text,
    vessels                 text,
    parenchyma              text,
    rays                    text,
    lookalikes              text,
    notes                   text
);
```
## ERD (as of 2026-12-24)
```mermaid
erDiagram
wooddatabase_import {
int     importId PK
string  latinBinomial "binomial + synonyms, akas, formerly-known-as, etc."
string  woodDatabaseUrl UK "as this identifies the source document it MUST be unique"
string? imageUrl "the main image show in thumbnails, typically of side-grain"
string  commonName "main comment name show in title"
string? binomial
string? commonNamesJson "a CSV of all the common names"
string? distribution            
string? treeSize                
string? colorAndAppearance      
string? grainAndTexture         
string? rotResistance           
string? workability             
string? odor                    
string? allergiesAndToxicity    
string? pricingAndAvailability  
string? sustainability          
string? commonUses              
string? comments                
string? endGrainImage           
string? endGrain10xImage        
string? edgeGrainImage          
string? averageDryWeight        
string? specificGravity         
string? jankaHardness           
string? ruptureModulus          
string? elasticModulus          
string? crushingStrength        
string? shrinkage               
string? porosity                
string? arrangement             
string? vessels                 
string? parenchyma              
string? rays                    
string? lookalikes              
string? notes                   
}
```
[Mermaid ERD Doc](https://mermaid.js.org/syntax/entityRelationshipDiagram.html)
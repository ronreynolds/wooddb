```mermaid
erDiagram
direction TB

insidewood_import {
    int             importId PK "auto_increment"
    enum            woodType "Modern Hardwood, Modern Softwood"
    varchar(1000)   taxon UK "family binomial authority [common-name*] [synonym*]; indexed"
    varchar(500)    insidewoodUrl
    datetime        createDate "default current_timestamp"
    enum            processStatus "('created', 'validated', 'imported', 'failed'); default:created"
    datetime        lastUpdate "default current_timestamp"
}

insidewood_import_feature {
    int     importId FK "references insidewood_import(id) on delete cascade"
    int     featureId FK "references iawa_feature(id) on delete cascade"
    enum    status "('present', 'varies', 'unknown')"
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
```
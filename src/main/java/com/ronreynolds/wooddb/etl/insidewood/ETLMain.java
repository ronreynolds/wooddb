package com.ronreynolds.wooddb.etl.insidewood;

public class ETLMain {
    public static void main(String[] args) {

/*
 - entry point for the insidewood_import ETL process
   1. migrates iawa_features to wood_db database if they haven't been migrated yet
     1. map each iawa_feature to a iawa_feature_category
     1. insert new iawa_feature record with proper category id
   1. invokes ETLBatch
     1. creates etl_batch record
     1. creates etl_job records for each import record to be processed
     1. creates n ETLJob workers (w/ jobId)
       1. takes ownership of single etl_job record with jobId
       1. which moves record from the insidewood_import database to the wood_db database
         1. converts import record into a more digestable and canonical form
         1. recreates iawa_feature links
         1. populates human-readable fields by feature-category
         1. normalizes taxon into family/genus/species/synonym/common-name hierarchy
*/
    }
}

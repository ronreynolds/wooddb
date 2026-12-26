package com.ronreynolds.wooddb.database.dto.wood_central.taxon;

import lombok.Data;

@Data
public class Taxon {
    public enum TaxonRank {
        family,
        subfamily,
        genus,
        species_unknown,
        species
    }

    int taxonId;
    Integer familyId;
    Integer subfamilyId;
    Integer genusId;
    Integer epithetId;
    TaxonRank taxonRank;
}
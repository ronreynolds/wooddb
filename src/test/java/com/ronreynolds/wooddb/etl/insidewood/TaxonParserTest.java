package com.ronreynolds.wooddb.etl.insidewood;

import com.ronreynolds.wooddb.database.dto.wood_central.taxon.Taxon.TaxonRank;
import com.ronreynolds.wooddb.etl.insidewood.TaxonParser.Taxon;
import org.assertj.core.api.ThrowingConsumer;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.ronreynolds.wooddb.database.dto.wood_central.taxon.Taxon.TaxonRank.genus;
import static com.ronreynolds.wooddb.database.dto.wood_central.taxon.Taxon.TaxonRank.species;
import static com.ronreynolds.wooddb.database.dto.wood_central.taxon.Taxon.TaxonRank.species_unknown;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TaxonParserTest {
    @Test
    void throwsNPEForNull() {
        assertThrows(NullPointerException.class, () -> TaxonParser.parseTaxon(null));
    }

    @Test
    void parsesBasicTaxa() {
        assertThat(TaxonParser.parseTaxon("JUGLANDACEAE Carya cathayensis Sarg."))
                .singleElement()
                .satisfies(taxon -> assertTaxon(taxon, species, "JUGLANDACEAE", "Carya", "cathayensis"))
                .satisfies(taxon -> assertThat(taxon.source()).isEqualTo("JUGLANDACEAE Carya cathayensis Sarg."))
        ;

        assertThat(TaxonParser.parseTaxon("JUGLANDACEAE Carya SPP. (TRUE HICKORY)"))
                .singleElement()
                .satisfies(taxon -> assertTaxon(taxon, genus, "JUGLANDACEAE", "Carya", null, "TRUE HICKORY"))
                .satisfies(taxon -> assertThat(taxon.source()).isEqualTo("JUGLANDACEAE Carya SPP. (TRUE HICKORY)"));
        ;

        assertThat(TaxonParser.parseTaxon(
                "ROSACEAE Cercocarpus ledifolius Nutt. (CURLLEAF MOUNTAIN MAHOGANY, MOUNTAIN MAHOGANY)"))
                .singleElement()
                .satisfies(taxon -> assertTaxon(taxon, species, "ROSACEAE", "Cercocarpus", "ledifolius",
                        "CURLLEAF MOUNTAIN MAHOGANY", "MOUNTAIN MAHOGANY"))
                .satisfies(taxon -> assertThat(taxon.source()).isEqualTo(
                        "ROSACEAE Cercocarpus ledifolius Nutt. (CURLLEAF MOUNTAIN MAHOGANY, MOUNTAIN MAHOGANY)"));
        ;
    }

    @Test
    void parsesMultipleSimpleTaxa() {
        List<Taxon> taxonList = TaxonParser.parseTaxon("GENTIANACEAE Anthocleista djalonensis A. Chev.|" +
                "GENTIANACEAE Anthocleista liebrechtsiana De Wild. & T.Durand|" +
                "GENTIANACEAE Anthocleista nobilis G. Don|" +
                "GENTIANACEAE Anthocleista schweinfurthii Gilg");
        assertThat(taxonList).hasSize(4);
        assertTaxon(taxonList.get(0), species, "GENTIANACEAE", "Anthocleista", "djalonensis");
        assertTaxon(taxonList.get(1), species, "GENTIANACEAE", "Anthocleista", "liebrechtsiana");
        assertTaxon(taxonList.get(2), species, "GENTIANACEAE", "Anthocleista", "nobilis");
        assertTaxon(taxonList.get(3), species, "GENTIANACEAE", "Anthocleista", "schweinfurthii");
    }

    @Test
    void parsesMultipleComplexTaxa_GENTIANACEAE() {
        List<Taxon> taxonList = TaxonParser.parseTaxon("GENTIANACEAE Anthocleista cf. grandiflora|" +
                "GENTIANACEAE Anthocleista grandiflora Gilg (FOREST BIG-LEAF, FOREST FEVER TREE, MUTUNGURU)|" +
                "Synonym: GENTIANACEAE Anthocleista zambesiaca Baker");

        assertThat(taxonList).hasSize(2);
        assertTaxon(taxonList.get(0), species, "GENTIANACEAE", "Anthocleista", "grandiflora");
        assertTaxon(taxonList.get(1), species, "GENTIANACEAE", "Anthocleista", "grandiflora",
                s -> assertThat(s).singleElement()
                        .satisfies(syn -> assertTaxon(syn, species, "GENTIANACEAE", "Anthocleista", "zambesiaca")),
                "FOREST BIG-LEAF", "FOREST FEVER TREE", "MUTUNGURU");
        assertThat(taxonList.get(0)).hasSameHashCodeAs(taxonList.get(1));   // only differ by synonyms and common-names
    }

    @Test
    void parsesMultipleComplexTaxa_HAMAMELIDACEAE() {
        assertThat(TaxonParser.parseTaxon(
                "HAMAMELIDACEAE Exbucklandia populnea (R.Br. ex Griff.) R.W.Br. (MALAYAN ASPEN, PIPLI)|" +
                        "Synonym: HAMAMELIDACEAE Bucklandia populnea"))
                .singleElement()
                .satisfies(taxon -> assertTaxon(taxon, species, "HAMAMELIDACEAE", "Exbucklandia", "populnea",
                        s -> assertThat(s)
                                .singleElement()
                                .satisfies(s0 -> assertTaxon(s0, species, "HAMAMELIDACEAE", "Bucklandia", "populnea")),
                        "MALAYAN ASPEN", "PIPLI"));
    }
    @Test
    void parsesMultipleComplexTaxa_JUGLANDACEAE() {
        List<Taxon> taxonList = TaxonParser.parseTaxon("JUGLANDACEAE Carya ovata (Mill.) K.Koch (SHAGBARK HICKORY)|" +
                "JUGLANDACEAE Carya ovata (Mill.) K.Koch var. australis|" +
                "Synonym: JUGLANDACEAE Carya carolinae-septentrionalis (Ashe) Engl. & Graebn.|" +
                "JUGLANDACEAE Carya tomentosa (Lam. ex Poir.) Nutt. (SHAGBARK HICKORY)|" +
                "Synonym: JUGLANDACEAE Carya alba (L.) Nutt. ex Elliott");

        assertThat(taxonList).hasSize(3);
        assertTaxon(taxonList.get(0), species, "JUGLANDACEAE", "Carya", "ovata", "SHAGBARK HICKORY");
        assertTaxon(taxonList.get(1), species, "JUGLANDACEAE", "Carya", "ovata", // we don't store "var. australis"
                s -> assertThat(s).singleElement().satisfies(s0 ->
                        assertTaxon(s0, species, "JUGLANDACEAE", "Carya", "carolinae-septentrionalis")));
        assertTaxon(taxonList.get(2), species, "JUGLANDACEAE", "Carya", "tomentosa",
                s -> assertThat(s).singleElement().satisfies(s0 -> assertTaxon(s0, species, "JUGLANDACEAE", "Carya", "alba")),
                "SHAGBARK HICKORY");
    }

    @Test
    void parsesMultipleComplexTaxa_RHAMNACEAE() {
        List<Taxon> taxonList = TaxonParser.parseTaxon(
                "RHAMNACEAE Frangula californica (Eschsch.) A.Gray (CALIFORNIA BUCKTHORN, COFFEE-BERRY)|" +
                        "Synonym: RHAMNACEAE Rhamnus californica Eschsch.|" +
                        "RHAMNACEAE Frangula californica (Eschsch.) A.Gray subsp. tomentella (HOARY COFFEEBERRY)|" +
                        "Synonym: RHAMNACEAE Rhamnus tomentella Benth.|" +
                        "RHAMNACEAE Frangula californica (Eschsch.) A.Gray subsp. ursina|" +
                        "Synonym: RHAMNACEAE Rhamnus ursina");
        assertThat(taxonList).hasSize(3);
        assertTaxon(taxonList.get(0), species, "RHAMNACEAE", "Frangula", "californica",
                s -> assertThat(s).singleElement()
                        .satisfies(s0 -> assertTaxon(s0, species, "RHAMNACEAE", "Rhamnus", "californica")),
                "CALIFORNIA BUCKTHORN", "COFFEE-BERRY");
        assertTaxon(taxonList.get(1), species, "RHAMNACEAE", "Frangula", "californica", // we don't store "subsp. tomentella"
                s -> assertThat(s).singleElement()
                        .satisfies(s0 -> assertTaxon(s0, species, "RHAMNACEAE", "Rhamnus", "tomentella")),
                "HOARY COFFEEBERRY");
        assertTaxon(taxonList.get(2), species, "RHAMNACEAE", "Frangula", "californica", // we don't store "subsp. ursina"
                s -> assertThat(s).singleElement()
                        .satisfies(s0 -> assertTaxon(s0, species, "RHAMNACEAE", "Rhamnus", "ursina")));
        // these are all functionally equivalent (same rank, family, genus, and epithet)
        assertThat(taxonList.get(0)).hasSameHashCodeAs(taxonList.get(1)).hasSameHashCodeAs(taxonList.get(2));
        assertThat(taxonList.get(0)).isEqualTo(taxonList.get(1)).isEqualTo(taxonList.get(2));
    }
    @Test
    void parsesMultipleComplexTaxa_RUBIACEAE() {
        List<Taxon> taxonList = TaxonParser.parseTaxon("RUBIACEAE Airosperma SP.|Synonym: RUBIACEAE Abramsia SP.");
        assertThat(taxonList).hasSize(1);
        assertTaxon(taxonList.get(0), species_unknown, "RUBIACEAE", "Airosperma", null,
                s -> assertThat(s).singleElement()
                        .satisfies(s0 -> assertTaxon(s0, species_unknown, "RUBIACEAE", "Abramsia", null)));

        taxonList = TaxonParser.parseTaxon("RUBIACEAE Belonophora coffeoides subsp. hypoglauca S.E.Dawson & Cheek|" +
                "RUBIACEAE Belonophora sp.");
        assertThat(taxonList).hasSize(2);
        // don't care about "subsp. hypoglauca"
        assertTaxon(taxonList.get(0), species, "RUBIACEAE", "Belonophora", "coffeoides");
        assertTaxon(taxonList.get(1), species_unknown, "RUBIACEAE", "Belonophora", null);
    }
    @Test
    void parsesMultipleComplexTaxa_ANACARDIACEAE() {
        List<Taxon> taxonList = TaxonParser.parseTaxon("ANACARDIACEAE Abrahamia aff. nitida (Engl.) Randrianasolo & Lowry|" +
                "ANACARDIACEAE Abrahamia ditimena (H.Perrier) Randrianasolo & Lowry|" +
                "ANACARDIACEAE Abrahamia grandidieri (Engl.) Randrianasolo & Lowry|" +
                "ANACARDIACEAE Abrahamia humbertii (H.Perrier) Randrianasolo & Lowry|" +
                "ANACARDIACEAE Abrahamia louveli (H.Perrier) Randrianasolo & Lowry|" +
                "ANACARDIACEAE Abrahamia sericea|" +
                "Synonym: ANACARDIACEAE Protorhus sericea Engl.|" +
                "ANACARDIACEAE Abrahamia thouvenotii (Lecomte) Randrian. & Lowry|" +
                "Synonym: ANACARDIACEAE Protorhus thouvenotii Lecomte|" +
                "ANACARDIACEAE Abrahamia viguieri Randrianasolo & Lowry|" +
                "Synonym: ANACARDIACEAE Protorhus viguieri H. Perrier");
        assertThat(taxonList).hasSize(8);
        assertTaxon(taxonList.get(0), species, "ANACARDIACEAE", "Abrahamia", "nitida");
        assertTaxon(taxonList.get(1), species, "ANACARDIACEAE", "Abrahamia", "ditimena");
        assertTaxon(taxonList.get(2), species, "ANACARDIACEAE", "Abrahamia", "grandidieri");
        assertTaxon(taxonList.get(3), species, "ANACARDIACEAE", "Abrahamia", "humbertii");
        assertTaxon(taxonList.get(4), species, "ANACARDIACEAE", "Abrahamia", "louveli");
        assertTaxon(taxonList.get(5), species, "ANACARDIACEAE", "Abrahamia", "sericea",
                s -> assertThat(s).singleElement()
                        .satisfies(syn -> assertTaxon(syn, species, "ANACARDIACEAE", "Protorhus", "sericea")));
        assertTaxon(taxonList.get(6), species, "ANACARDIACEAE", "Abrahamia", "thouvenotii",
                s -> assertThat(s).singleElement()
                        .satisfies(syn -> assertTaxon(syn, species, "ANACARDIACEAE", "Protorhus", "thouvenotii")));
        assertTaxon(taxonList.get(7), species, "ANACARDIACEAE", "Abrahamia", "viguieri",
                s -> assertThat(s).singleElement()
                        .satisfies(syn -> assertTaxon(syn, species, "ANACARDIACEAE", "Protorhus", "viguieri")));
    }

    @Test
    void parseMultipleWithSubfamily() {
        List<Taxon> taxonList = TaxonParser.parseTaxon("LEGUMINOSAE DETARIOIDEAE Heterostemon conjugatus Benth." +
                "|Synonym: LEGUMINOSAE DETARIOIDEAE Heterostemon cauliflorus Pittier" +
                "|LEGUMINOSAE DETARIOIDEAE Heterostemon mimosoides Desf.");
        assertThat(taxonList).hasSize(2);
        assertTaxonWithSubfamily(taxonList.get(0), species, "LEGUMINOSAE", "DETARIOIDEAE", "Heterostemon", "conjugatus",
                s -> assertThat(s).singleElement()
                        .satisfies(syn -> assertTaxonWithSubfamily(syn, species, "LEGUMINOSAE", "DETARIOIDEAE", "Heterostemon",
                                "cauliflorus")));
        assertTaxon(taxonList.get(1), species, "LEGUMINOSAE", "Heterostemon", "mimosoides");
    }

    //
    // static assertion helper functions
    //

    private static void assertTaxon(Taxon taxon, TaxonRank rank, String family, String genus, String epithet,
                                    String... commonNames) {
        assertTaxon(taxon,
                r -> assertThat(r).isSameAs(rank),
                f -> assertThat(f).isEqualTo(family),
                g -> assertThat(g).isEqualTo(genus),
                epithet == null ? e -> assertThat(e).isEmpty() : e -> assertThat(e).isEqualTo(epithet),
                commonNames == null ? c -> assertThat(c).isEmpty() : c -> assertThat(c).containsOnly(commonNames),
                s -> assertThat(s).isEmpty());
    }

    private static void assertTaxonWithSubfamily(Taxon taxon, TaxonRank rank, String family, String subFamily, String genus,
                                                 String epithet, String... commonNames) {
        assertTaxon(taxon, rank, family, genus, epithet, commonNames);
        assertThat(taxon.subFamily()).isEqualTo(subFamily);
    }

    private static void assertTaxonWithSubfamily(Taxon taxon, TaxonRank rank, String family, String subFamily, String genus,
                                                 String epithet, ThrowingConsumer<List<Taxon>> synonymsAssert,
                                                 String... commonNames) {
        assertTaxon(taxon, rank, family, genus, epithet, synonymsAssert, commonNames);
        assertThat(taxon.subFamily()).isEqualTo(subFamily);
    }

    // shorthand for a common use-case with synonyms
    private static void assertTaxon(Taxon taxon, TaxonRank rank, String family, String genus, String epithet,
                                    ThrowingConsumer<List<Taxon>> synonymsAssert, String... commonNames) {
        assertTaxon(taxon,
                r -> assertThat(r).isSameAs(rank),
                f -> assertThat(f).isEqualTo(family),
                g -> assertThat(g).isEqualTo(genus),
                epithet == null ? e -> assertThat(e).isEmpty() : e -> assertThat(e).isEqualTo(epithet),
                commonNames == null ? c -> assertThat(c).isEmpty() : c -> assertThat(c).containsOnly(commonNames),
                synonymsAssert);
    }

    /**
     * the Taxon assert that accepts assertions for every field (and which the short-hand methods call)
     *
     * @param taxon             the Taxon on which we want to make assertions
     * @param rankAssert        assertion on the Taxon's rank
     * @param familyAssert      assertion on the Taxon's family
     * @param genusAssert       assertion on the Taxon's genus
     * @param epithetAssert     assertion on the Taxon's epithet
     * @param commonNamesAssert assertion on the Taxon's common-names list
     * @param synonymsAssert    assertion on the Taxon's synonyms list
     */
    private static void assertTaxon(Taxon taxon,
                                    ThrowingConsumer<? super TaxonRank> rankAssert,
                                    ThrowingConsumer<String> familyAssert,
                                    ThrowingConsumer<String> genusAssert,
                                    ThrowingConsumer<String> epithetAssert,
                                    ThrowingConsumer<List<String>> commonNamesAssert,
                                    ThrowingConsumer<List<Taxon>> synonymsAssert) {
        assertThat(taxon).as("rank").satisfies(t -> rankAssert.acceptThrows(t.rank()))
                .as("family").satisfies(t -> familyAssert.acceptThrows(t.family()))
                .as("genus").satisfies(t -> genusAssert.acceptThrows(t.genus()))
                .as("epithet").satisfies(t -> epithetAssert.acceptThrows(t.epithet()))
                .as("common-names").satisfies(t -> commonNamesAssert.acceptThrows(t.commonNames()))
                .as("synonyms").satisfies(t -> synonymsAssert.acceptThrows(t.synonyms()))
        ;
    }
}
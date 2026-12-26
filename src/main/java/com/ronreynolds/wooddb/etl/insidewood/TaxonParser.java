package com.ronreynolds.wooddb.etl.insidewood;

import com.google.common.base.Preconditions;
import com.ronreynolds.wooddb.database.dto.wood_central.taxon.Taxon.TaxonRank;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Slf4j
public class TaxonParser {
    public record Taxon(TaxonRank rank, String family, String subFamily, String genus, String epithet, List<String> commonNames,
                        List<Taxon> synonyms,
                        String source) {
        public Taxon {
            // ensure lists are never null
            commonNames = commonNames != null ? commonNames : List.of();// we don't add common names after the Taxon is created
            synonyms = synonyms != null ? synonyms : new ArrayList<>(); // needs to be a mutable list we can add to
        }

        /**
         * compare Taxon without regard to common names or synonyms so we can deduplicate otherwise equivalent Taxon objects
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof Taxon other)) return false;
            return rank == other.rank
                    && Objects.equals(family, other.family)
                    && Objects.equals(subFamily, other.subFamily)
                    && Objects.equals(genus, other.genus)
                    && Objects.equals(epithet, other.epithet);
        }

        @Override
        public int hashCode() {
            return Objects.hash(rank, family, subFamily, genus, epithet); // keep consistent with equals
        }
    }

    private static final Pattern PIPE_SPLITTER            = Pattern.compile("\\|");
    private static final Pattern COMMA_SPLITTER           = Pattern.compile(",");
    // family [subfamily] genus epithet [author+common-names...]
    private static final Pattern TAXON_PATTERN            = Pattern.compile("^([A-Z]+) (?:([A-Z]+) )?(\\S+) (\\S+)(.*)$");
    // [author and other stuff][(common-names)]
    private static final Pattern AUTHOR_AND_NAMES_PATTERN = Pattern.compile("^.*\\((.*)\\)$"); // only capture common names

    /**
     * parse an InsideWood database key into a hierarchy of one or more taxa
     *
     * @param source an entry key from the InsideWood database
     * @return one or more Taxa as described by the source string with associated synonyms and common names if available
     */
    public static List<Taxon> parseTaxon(@NonNull String source) {
        String[] taxaList = PIPE_SPLITTER.split(source);    // the source can contain many taxa separated by |
        Preconditions.checkArgument(taxaList.length > 0, "no taxa found in %s", source);

        List<Taxon> taxonList    = new ArrayList<>();
        Taxon       currentTaxon = null;

        for (String taxonString : taxaList) {
            // if this is a synonym add it to the current main taxon
            if (taxonString.startsWith("Synonym: ")) {
                Preconditions.checkState(currentTaxon != null, "found synonym taxon without a current taxon");
                // add this as a synonym of the current top-level taxon
                currentTaxon.synonyms.add(parseSingleTaxon(taxonString.substring("Synonym: ".length())));
            } else {
                // start of a top-level taxon
                currentTaxon = parseSingleTaxon(taxonString);
                taxonList.add(currentTaxon);    // once the taxon is basically populated (sans synonyms) add it to our results
            }
        }
        return taxonList;
    }

    private static Taxon parseSingleTaxon(final String taxonString) {
        Matcher mat = TAXON_PATTERN.matcher(taxonString.trim()
                // these sometimes appear between genus and epithet; we don't care if the taxon is provisional or only close
                .replace(" cf. ", " ")
                .replace(" aff. ", " ")
        );
        // this means our taxon parsing has a bug; this is not something we want to ignore
        Preconditions.checkArgument(mat.matches(), "invalid taxon string '%s'", taxonString);

        String       family         = mat.group(1);
        String       subFamily      = mat.group(2);
        String       genus          = mat.group(3);
        String       epithet        = mat.group(4);
        List<String> commonNameList = null;

        // if there are bits after the family, subfamily, genus, and epithet parse out any common-names (if any)
        if (mat.groupCount() > 4) {
            String authorsAndNames = mat.group(5);
            // common names are ALWAYS the last bit of the taxon, wrapped in ()s
            if (authorsAndNames.endsWith(")")) {
                mat = AUTHOR_AND_NAMES_PATTERN.matcher(authorsAndNames);
                if (mat.matches()) {
                    commonNameList = Stream.of(COMMA_SPLITTER.split(mat.group(1)))
                            .map(String::trim)
                            .toList();
                } else {
                    log.info("author-and-names didn't match pattern: {}", authorsAndNames);
                }
            }
        }
        TaxonRank rank = TaxonRank.species;
        if ("sp.".equalsIgnoreCase(epithet)) {
            rank = TaxonRank.species_unknown;
            epithet = "";
        } else if ("spp.".equalsIgnoreCase(epithet)) {
            rank = TaxonRank.genus;
            epithet = "";
        }
        return new Taxon(rank, family, subFamily, genus, epithet, commonNameList, null, taxonString);
    }
}
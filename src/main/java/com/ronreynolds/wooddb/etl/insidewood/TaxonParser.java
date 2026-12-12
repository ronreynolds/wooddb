package com.ronreynolds.wooddb.etl.insidewood;


import com.google.common.base.Preconditions;
import lombok.NonNull;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TaxonParser {
    public record Taxon(
            String family, String genus, String epithet, String author, List<Taxon> synonyms, List<String> commonNames) {
    }

    private static final Pattern PIPE_SPLITTER = Pattern.compile("\\|");
    private static final Pattern TAXON_PATTERN = Pattern.compile("SCROPHULARIACEAE Buddleja sessiliflora Kunth ([^)]*)");

    public static Taxon parseTaxon(@NonNull String source) {
        String[] parts = PIPE_SPLITTER.split(source);
        Preconditions.checkArgument(parts.length > 0, "no parts found in %s", source);

        // prepare our state variables
        List<Taxon> synonymList = new ArrayList<>();
        List<String> commonNameList = new ArrayList<>();
        String family = null;
        String genus = null;
        String epithet = null;
        String author = null;

        for (String part : parts) {
            if (part.startsWith("Synonym: ")) {

            } else {
                // top-level taxon
                Matcher mat = TAXON_PATTERN.matcher(part);
                Preconditions.checkArgument(mat.matches(), "part doesn't match regex: '%s'", part);
                Preconditions.checkState(family == null, "multiple parts are top-level in '%s'", source);
                family = mat.group(1);
                genus = mat.group(2);
                epithet = mat.group(3);
                author = mat.group(4);
                String commonNames = mat.group(5);
                if (StringUtils.isNotBlank(commonNames)) {

                }
            }
        }
        return new Taxon(family, genus, epithet, author, synonymList, commonNameList);
    }
}
//You need two parsers: one for the primary record and one for the synonym line.
//
//#### Primary Record Parser
//**Input:** `SCROPHULARIACEAE Buddleja sessiliflora Kunth (RIO GRANDE BUTTERFLY-BUSH, TEPOZÁN)`
//
//        **Step-by-step:**
//        1. **Extract Common Names:** Everything inside the last set of parentheses `(...)`.
//        - Regex: `/^(.*)\((.+)\)$/`
//        - Group 1: `SCROPHULARIACEAE Buddleja sessiliflora Kunth`
//        - Group 2: `RIO GRANDE BUTTERFLY-BUSH, TEPOZÁN`
//        - Split Group 2 by `,` or `&` to get individual common names.
//   - Normalize: `strtolower`, `str_replace('-', ' ')`, `trim`.
//
//        2. **Parse the Taxonomic Part:** `SCROPHULARIACEAE Buddleja sessiliflora Kunth`
//        - **Family:** The first word. `SCROPHULARIACEAE` -> `scrophulariaceae`.
//        - **Author:** The last word(s) after the epithet. `Kunth`.
//        - **Binomial:** Everything between Family and Author. `Buddleja sessiliflora`.
//        - **Genus:** First word of Binomial. `Buddleja`.
//        - **Epithet:** Second word of Binomial. `sessiliflora`.
//
//        **Regex for Taxonomic Part:**
//        ```php
/// / Match: FAMILY GENUS EPITHET AUTHOR
/// / Family is usually all caps, Genus starts with cap, Epithet is lowercase, Author is mixed/cap.
/// / But this can be tricky. A safer bet is to split by space and work backwards.
//```
//
//A more robust approach for the taxonomic string:
//        1. Split by spaces: `['SCROPHULARIACEAE', 'Buddleja', 'sessiliflora', 'Kunth']`
//        2. **Family:** Index 0.
//        3. **Author:** Last index. (Note: sometimes authors have initials like "L." or "H.B.K.", or multiple authors "Smith &
//        Jones"). You might need a list of common author abbreviations to detect if the last word is actually part of the
//        epithet or an author. *Kunth* is a known author. *sessiliflora* is not.
//        4. **Binomial:** Everything between Index 1 and the last index (exclusive).
//
//        **Handling Authors:**
//If you have `Buddleja sessiliflora Kunth`, the author is `Kunth`.
//If you have `Buddleja globosa Hook.`, the author is `Hook.`.
//If you have `Buddleja davidii Franch.`, the author is `Franch.`.
//
//You can use a list of known author abbreviations to help identify the author. If the last word is in the list, it’s the
// author. If not, it might be part of the epithet (e.g., if the epithet is a multi-word name like *sessiliflora* is single,
// but some are *officinalis var. typica*).
//
//For wood ID, most species have a single epithet. So:
//        - **Family:** Word 0
//        - **Genus:** Word 1
//        - **Epithet:** Word 2
//        - **Author:** Word 3+ (if exists)
//
//        #### Synonym Parser
//**Input:** `Synonym: SCROPHULARIACEAE Buddleja wrightii B.L.Rob.`
//
//        **Step-by-step:**
//        1. Strip `Synonym: ` prefix.
//2. Parse the rest exactly like the primary record (Family, Genus, Epithet, Author).
//        3. Store the full string `SCROPHULARIACEAE Buddleja wrightii B.L.Rob.` as the synonym, or store the parts. Since
//        you’re storing it as text in `taxon_synonym`, just store the cleaned version: `scrophulariaceae buddleja wrightii b.l
//        .rob.` (lowercased, hyphens replaced).
//
//        ### 3. Example Code Structure
//
//```php
//function parsePrimaryLine($line) {
//    // 1. Extract common names
//    if (preg_match('/^(.*)\((.+)\)$/', $line, $matches)) {
//        $taxonomicPart = $matches[1];
//        $commonNamesRaw = $matches[2];
//        $commonNames = array_map(function($name) {
//            return strtolower(str_replace('-', ' ', trim($name)));
//        }, explode(',', $commonNamesRaw));
//    } else {
//        $taxonomicPart = $line;
//        $commonNames = [];
//    }
//
//    // 2. Parse taxonomic part
//    $parts = preg_split('/\s+/', trim($taxonomicPart));
//    $family = strtolower($parts[0]);
//    $genus = strtolower($parts[1]);
//    $epithet = strtolower($parts[2]);
//    $author = isset($parts[3]) ? strtolower($parts[3]) : null;
//
//    // 3. Build binomial
//    $binomial = $genus . ' ' . $epithet;
//
//    return [
//    'family' => $family,
//            'genus' => $genus,
//            'epithet' => $epithet,
//            'author' => $author,
//            'binomial' => $binomial,
//            'common_names' => $commonNames
//    ];
//}
//
//function parseSynonymLine($line) {
//    // Strip "Synonym: " prefix
//    $taxonomicPart = preg_replace('/^Synonym:\s*/i', '', $line);
//
//    // Parse similarly to primary
//    $parts = preg_split('/\s+/', trim($taxonomicPart));
//    $family = strtolower($parts[0]);
//    $genus = strtolower($parts[1]);
//    $epithet = strtolower($parts[2]);
//    $author = isset($parts[3]) ? strtolower($parts[3]) : null;
//
//    return [
//    'family' => $family,
//            'genus' => $genus,
//            'epithet' => $epithet,
//            'author' => $author,
//            'synonym_string' => strtolower(str_replace('-', ' ', $taxonomicPart))
//    ];
//}
//```
//
//        ### 4. ETL Strategy
//
//1. **Load Families/Genera:** First, load all unique families and genera. Use `INSERT IGNORE` or `ON DUPLICATE KEY UPDATE` to
// avoid errors.
//2. **Load Species:** For each primary record, insert into `taxon_species`. Use the binomial as the unique key for lookups.
//3. **Load Synonyms:** For each synonym record, look up the `species_id` by the primary binomial (if it’s a synonym of the
// primary), then insert into `taxon_synonym`.
//        4. **Load Common Names:** For each common name, insert into `common_name` (using `INSERT IGNORE` to handle
//        duplicates). Then link to `species_common_name`.
//
//        ### 5. Dealing with "Una" vs "Uña"
//
//Since you’re using `utf8mb3_general_ci`, accents are case-insensitive but **not** accent-insensitive. `una` and `uña` are
// different.
//
//        **Post-ETL Cleanup:**
//Write a script that:
//        1. Finds all common names that are identical except for accents.
//2. Groups them.
//        3. Lets you manually decide which one to keep (or merge them into one record with both spellings as aliases? No, your
//        schema doesn’t support that. So pick one).
//
//This is a one-time manual task, which is much better than trying to automate it incorrectly.
//
//        ### 6. Final Schema Check
//
//Your schema is solid. The only thing I’d add is a `FOREIGN KEY` on `species_common_name` to ensure referential integrity,
// which you already have.

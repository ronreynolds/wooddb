# Wood-Central IAWA-Feature Schema
## SQL (as of 2026-12-30)
```sql
use wood_central;    -- these are part of the canonical table structure
set default_storage_engine = InnoDB;

-- the species root to the rest of the wood_central tables
-- (created as part of the taxon create script; publicated here for clarity)
create table if not exists species (
    species_id  int not null auto_increment primary key,
    created_at  timestamp not null default current_timestamp
);

-- so we can group categories by category-group (vessels, growth-rings, etc)
create table if not exists iawa_feature_category_group (
    group_id    int not null auto_increment primary key,
    group_name  varchar(200) not null unique
);

-- so we can group features by category (endgrain-vessel-distribution, endgrain-vessel-size, growth-ring-visiblity, etc. - enum?)
create table if not exists iawa_feature_category (
    category_id     int not null auto_increment primary key,
    group_id        int not null references iawa_feature_category_group(group_id),
    category_name   varchar(200) not null unique
);

create table if not exists iawa_feature (
    feature_id          int not null auto_increment primary key,
    feature_wood_type   enum('hardwood', 'softwood') not null,  -- no fossil features are imported so no need to track that
    feature_number      int not null comment 'IAWA feature number (not PK because of wood_type)',
    feature_description text not null,
    feature_category_id int not null references iawa_feature_category(category_id),
    unique key compound_key (feature_number, feature_wood_type)
);

create table if not exists species_iawa_feature (
    species_id  int not null references species(species_id),
    feature_id  int not null references iawa_feature(feature_id),
    status      enum ('present', 'varies', 'unknown') not null,
    primary key (species_id, feature_id)
);
```
## ERD
```mermaid
erDiagram
species {
    int         species_id PK
    timestamp   created_at
}
    
iawa_feature_category_group {
    int     group_id PK
    string  group_name UK
}

iawa_feature_category {
    int category_id PK
    int group_id FK
}
iawa_feature_category }|--|| iawa_feature_category_group: "group_id"

iawa_feature {
    int     feature_id PK
    enum    feature_wood_type "('hardwood', 'softwood')"
    string  feature_description
    int     feature_category_id FK
    binary  compound_key UK "(feature_number, feature_wood_type)"
}
iawa_feature }|--|| iawa_feature_category: "feature_category_id"

species_iawa_feature {
    int     species_id FK
    int     feature_id FK
    enum    status "('present', 'varies', 'unknown')"
    binary  primary_key PK "(species_id, feature_id)"
} 
species_iawa_feature }o--|| species: "species_id"
species_iawa_feature }o--|| iawa_feature: "feature_id"
```
## Table notes
### species_iawa_feature
* totally possible for a `species` to have NO `species_iawa_feature` records; e.g., if it was imported from WoodDatabase and no corresponding record exists in InsideWood (this is already known to be true)
* it is also totally possible for a `iawa_feature` to not have any `species_iawa_feature` records (tho that seems less likely; if there were no species with a feature according to InsideWood then why does the feature exist in the IAWA feature list?)
### iawa_feature_category_group
* this table needs to be pre-populated by SQL
### iawa_feature_category
* this table needs to be pre-populated by SQL

# IAWA Feature Groups
these are the official InsideWood feature categories; we populate our own feature-category tables from them via a [separate SQL script](/blob/main/sql/insert-wood_central-iawa-features.sql) run after the tables are created.

## Hardwood
source: [InsideWood Modern Hardwood Menu](https://insidewood.lib.ncsu.edu/menu/type/MH)
| Category Group | Feature Category | IAWA Feature# | Feature Description |
| --- | --- | --- | --- |
Growth Rings | Growth Rings | 1 | Growth ring boundaries distinct   
" | " | 2 | Growth ring boundaries indistinct or absent  
Vessels | Porosity | 3 | Wood ring-porous  
" | " | 4 | Wood semi-ring-porous  
" | " | 5 | Wood diffuse-porous  
" | Vessel arangement | 6 | Vessels in tangential bands  
" | " | 7 | Vessels in diagonal and/or radial pattern  
" | " | 8 | Vessels in dendritic pattern  
" | Vessel groupings | 9 | Vessels exclusively solitary (90% or more)
" | " | 10 | Vessels in radial multiples of 4 or more common  
" | " | 11 | Vessel clusters common  
" | Solitary vessel outline | 12 | Solitary vessel outline angular  
" | Perforation plates | 13 | Simple perforation plates  
" | " | 14 | Scalariform perforation plates  
" | " | 15 | Scalariform perforation plates with <= 10 bars  
" | " | 16 | Scalariform perforation plates with 10 - 20 bars  
" | " | 17 | Scalariform perforation plates with 20 - 40 bars  
" | " | 18 | Scalariform perforation plates with >= 40 bars  
" | " | 19 | Reticulate, foraminate, and / or other types of multiple perforation plates  
" | Intervessel pits: arrangement and size | 20 | Intervessel pits scalariform  
" | " | 21 | Intervessel pits opposite  
" | " | 22 | Intervessel pits alternate  
" | " | 23 | Shape of alternate pits polygonal  
" | " | 24 | Minute - <= 4 µm  
" | " | 25 | Small - 4 - 7 µm  
" | " | 26 | Medium - 7 - 10 µm  
" | " | 27 | Large - >= 10 µm  
" | Vestured pits | 29 | Vestured pits  
" | Vessel - ray pitting | 30 | Vessel-ray pits with distinct borders; similar to intervessel pits in size and shape throughout the ray cell  
" | " | 31 | Vessel-ray pits with much reduced borders to apparently simple: pits rounded or angular
" | " | 32 | Vessel-ray pits with much reduced borders to apparently simple: pits horizontal (scalariform, gash-like) to vertical (palisade)  
" | " | 33 | Vessel-ray pits of two distinct sizes or types in the same ray cell  
" | " | 34 | Vessel-ray pits unilaterally compound and coarse (over 10 µm)  
" | " | 35 | Vessel-ray pits restricted to marginal rows  
" | Helical thickenings | 36 | Helical thickenings in vessel elements present  
" |" | 37 | Helical thickenings throughout body of vessel element  
" |" | 38 | Helical thickenings only in vessel element tails  
" |" | 39 | Helical thickenings only in narrower vessel elements  
" | Mean tangential diameter of vessel lumina | 40 | <= 50 µm
" | " | 41 | 50 - 100 µm  
" | " | 42 | 100 - 200 µm  
" | " | 43 | >= 200 µm  
" | Tangential diameter of vessel lumina | 45 | Vessels of two distinct diameter classes, wood not ring-porous  
" | Vessels per square millimetre | 46 | <= 5 vessels per square millimetre  
" | " | 47 | 5 - 20 vessels per square millimetre  
" | " | 48 | 20 - 40 vessels per square millimetre  
" | " | 49 | 40 - 100 vessels per square millimetre  
" | " | 50 | >= 100 vessels per square millimetre  
" | Mean vessel element length | 52 | <= 350 µm  
" | " | 53 | 350 - 800 µm  
" | " | 54 | >= 800 µm  
" | Tyloses and deposits in vessels | 56 | Tyloses common  
" | " | 57 | Tyloses sclerotic  
" | " | 58 | Gums and other deposits in heartwood vessels  
" | Wood vesselless | 59 | Wood vesselless  
Tracheids and fibers | Tracheids and fibers | 60 | Vascular / vasicentric tracheids present  
" | Ground tissue fibers | 61 | Fibers with simple to minutely bordered pits  
" | " | 62 | Fibers with distinctly bordered pits  
" | " | 63 | Fiber pits common in both radial and tangential walls  
" | " | 64 | Helical thickenings in ground tissue fibers  
" | Septate fibers and parenchyma-like fiber bands | 65 | Septate fibers present  
" | " | 66 | Non-septate fibers present  
" | " | 67 | Parenchyma-like fiber bands alternating with ordinary fibers  
" | Fiber wall thickness | 68 | Fibers very thin-walled  
" | " | 69 | Fibers thin- to thick-walled  
" | " | 70 | Fibers very thick-walled  
" | Mean fiber lengths | 71 | <= 900 µm  
" | " | 72 | 900-1600 µm  
" | " | 73 | >= 1600 µm  
Axial parenchyma | Axial parenchyma | 75 | Axial parenchyma absent or extremely rare  
" | Apotracheal axial parenchyma | 76 | Axial parenchyma diffuse  
" | " | 77 | Axial parenchyma diffuse-in-aggregates  
" | Paratracheal axial parenchyma | 78 | Axial parenchyma scanty paratracheal  
" | " | 79 | Axial parenchyma vasicentric  
" | " | 80 | Axial parenchyma aliform  
" | " | 81 | Axial parenchyma lozenge-aliform  
" | " | 82 | Axial parenchyma winged-aliform  
" | " | 83 | Axial parenchyma confluent  
" | " | 84 | Axial parenchyma unilateral paratracheal  
" | Banded parenchyma | 85 | Axial parenchyma bands more than three cells wide  
" | " | 86 | Axial parenchyma in narrow bands or lines up to three cells wide  
" | " | 87 | Axial parenchyma reticulate  
" | " | 88 | Axial parenchyma scalariform  
" | " | 89 | Axial parenchyma in marginal or in seemingly marginal bands  
" | Axial parenchyma cell type / strand length | 90 | Fusiform parenchyma cells  
" | " | 91 | Two cells per parenchyma strand  
" | " | 92 | Four (3-4) cells per parenchyma strand  
" | " | 93 | Eight (5-8) cells per parenchyma strand  
" | " | 94 | Over eight cells per parenchyma strand  
" | " | 95 | Unlignified parenchyma  
Rays | Ray width | 96 | Rays exclusively uniseriate  
" | " | 97 | Ray width 1 to 3 cells  
" | " | 98 | Larger rays commonly 4 - to 10 seriate  
" | " | 99 | Larger rays commonly > 10-seriate  
" | " | 100 | Rays with multiseriate portion(s) as wide as uniseriate portions  
" | Aggregate rays | 101 | Aggregate rays  
" | Ray height | 102 | Ray height > 1 mm  
" | Rays of two distinct sizes | 103 | Rays of two distinct sizes  
" | Rays: cellular composition | 104 | All ray cells procumbent  
" | " | 105 | All ray cells upright and / or square  
" | " | 106 | Body ray cells procumbent with one row of upright and / or square marginal cells  
" | " | 107 | Body ray cells procumbent with mostly 2-4 rows of upright and / or square marginal cells  
" | " | 108 | Body ray cells procumbent with over 4 rows of upright and / or square marginal cells  
" | " | 109 | Rays with procumbent, square and upright cells mixed throughout the ray  
" | Sheath cells | 110 | Sheath cells  
" | Tile cells | 111 | Tile cells  
" | Perforated ray cells | 112 | Perforated ray cells  
" | Disjunctive ray parenchyma cell walls | 113 | Disjunctive ray parenchyma cell walls  
" | Rays per millimetre | 114 | <= 4 / mm  
" | " | 115 | 4-12 / mm  
" | " | 116 | >= 12 /mm  
" | Wood rayless | 117 | Wood rayless  
" | Storied structure | 118 | All rays storied  
" | " | 119 | Low rays storied, high rays non-storied.  
" | " | 120 | Axial parenchyma and / or vessel elements storied  
" | " | 121 | Fibers storied  
" | " | 122 | Rays and / or axial elements irregularly storied  
Secretory elements and cambial variants | Oil and mucilage cells | 124 | Oil and / or mucilage cells associated with ray parenchyma  
" | " | 125 | Oil and / or mucilage cells associated with axial parenchyma  
" | " | 126 | Oil and / or mucilage cells present among fibers  
" | Intercellular canals | 127 | Axial canals in long tangential lines  
" | " | 128 | Axial canals in short tangential lines  
" | " | 129 | Axial canals diffuse  
" | " | 130 | Radial canals  
" | " | 131 | Intercellular canals of traumatic origin  
" | Tubes / tubules | 132 | Laticifers or tanniniferous tubes  
" | Cambial variants | 133 | Included phloem, concentric  
" | " | 134 | Included phloem, diffuse  
" | " | 135 | Other cambial variants  
Mineral inclusions | Prismatic crystals | 136 | Prismatic crystals present  
" | " | 137 | Prismatic crystals in upright and / or square ray cells  
" | " | 138 | Prismatic crystals in procumbent ray cells  
" | " | 139 | Prismatic crystals in radial alignment in procumbent ray cells  
" | " | 140 | Prismatic crystals in chambered upright and / or square ray cells  
" | " | 141 | Prismatic crystals in non-chambered axial parenchyma cells  
" | " | 142 | Prismatic crystals in chambered axial parenchyma cells  
" | " | 143 | Prismatic crystals in fibers  
" | Druses | 144 | Druses present  
" | " | 145 | Druses in ray parenchyma cells  
" | " | 146 | Druses in axial parenchyma cells  
" | " | 147 | Druses in fibers  
" | " | 148 | Druses in chambered cells  
" | Other crystal types | 149 | Raphides  
" | " | 150 | Acicular crystals  
" | " | 151 | Styloids and / or elongate crystals  
" | " | 152 | Crystals of other shapes (mostly small)  
" | " | 153 | Crystal sand  
" | Other diagnostic crystal features | 154 | More than one crystal of about the same size per cell or chamber  
" | " | 155 | Two distinct sizes of crystals per cell or chamber  
" | " | 156 | Crystals in enlarged cells  
" | " | 157 | Crystals in tyloses  
" | " | 158 | Cystoliths  
" | Silica | 159 | Silica bodies present  
" | " | 160 | Silica bodies in ray cells  
" | " | 161 | Silica bodies in axial parenchyma cells  
" | " | 162 | Silica bodies in fibers  
" | " | 163 | Vitreous silica  
Geo distribution | Geo distribution | 164 | Europe and temperate Asia (B&F:75)  
" | " | 165 | Europe, excluding Mediterranean  
" | " | 166 | Mediterranean including Northern Africa and Middle East  
" | " | 167 | Temperate Asia (China), Japan, Russia  
" | " | 168 | Central South Asia (B&F:75)  
" | " | 169 | India, Pakistan, Sri Lanka  
" | " | 170 | Burma  
" | " | 171 | Southeast Asia and Pacific (B&F:76)  
" | " | 172 | Thailand, Laos, Vietnam, Cambodia (Indochina)  
" | " | 173 | Indomalesia: Indonesia, Philippines, Malaysia, Brunei, Papua, New Guinea, and Solomon Islands  
" | " | 174 | Pacific Islands (including New Caledonia, Samoa, Hawaii, and Fiji)  
" | " | 175 | Australia and New Zealand (B&F:77)  
" | " | 176 | Australia  
" | " | 177 | New Zealand  
" | " | 178 | Tropical mainland Africa and adjacent islands (B&F:78)  
" | " | 179 | Tropical Africa  
" | " | 180 | Madagascar & Mauritius, Réunion & Comores  
" | " | 181 | Southern Africa (south of the Tropic of Capricorn) (B&F:79)  
" | " | 182 | North America, north of Mexico (B&F:80)  
" | " | 183 | Neotropics and temperate Brazil (B&F:81)  
" | " | 184 | Mexico and Central America  
" | " | 185 | Carribean  
" | " | 186 | Tropical South America  
" | " | 187 | Southern Brazil  
" | " | 188 | Temperate South America including Argentina, Chile, Uruguay, and S. Paraguay (B&F:82)  
Form | Habit | 189 | Tree  
" | " | 190 | Shrub  
" | " | 191 | Vine / liana  
Commerce | Wood of commercial importance | 192 | Wood of commercial importance  
Specific Gravity | Specific Gravity | 193 | Basic specific gravity low, <= 0.40  
" | " | 194 | Basic specific gravity medium, 0.40-0.75  
" | " | 195 | Basic specific gravity high, >= 0.75  
Color | Heartwood color | 196 | Heartwood color darker than sapwood color  
" | " | 197 | Heartwood basically brown or shades of brown  
" | " | 198 | Heartwood basically red or shades of red  
" | " | 199 | Heartwood basically yellow or shades of yellow  
" | " | 200 | Heartwood basically white to grey  
" | " | 201 | Heartwood with streaks  
" | " | 202 | Heartwood not as above  
Odor | Odor | 203 | Distinct odor  
Fluorescence | Heartwood fluorescent | 204 | Heartwood flourescent  
" | Water & ethanol extracts: fluorescence & color | 205 | Water extract fluorescent  
" | " | 206 | Water extract basically colorless to brown or shades of brown  
" | " | 207 | Water extract basically red or shades of red  
" | " | 208 | Water extract basically yellow or shades of yellow  
" | " | 209 | Water extract not as above  
" | " | 210 | Ethanol extract fluorescent  
" | " | 211 | Ethanol extract basically colorless to brown or shades of brown  
" | " | 212 | Ethanol extract basically red or shades of red  
" | " | 213 | Ethanol extract basically yellow or shades of yellow  
" | " | 214 | Ethanol extract not as above  
Tests | Froth test | 215 | Froth test positive  
" | Chrome Azurol-S test | 216 | Chrome Azurol-S test positive  
" | Burning splinter test | 217 | Splinter burns to charcoal  
" | " | 218 | Splinter burns to a full ash: Color of ash bright white  
" | " | 219 | Splinter burns to a full ash: Color of ash yellow-brown  
" | " | 220 | Splinter burns to a full ash: Color of ash other than above  
" | " | 221 | Splinter burns to a partial ash

## Softwood
source: [InsideWood Modern Softwood Menu](https://insidewood.lib.ncsu.edu/menu/type/MS)

| Category Group | Feature Category | IAWA Feature# | Feature Description |
| --- | --- | --- | --- |
Heartwood | Heartwood color | 26 | Brown or shades of brown  
" | " | 27 | Red or shades of red  
" | " | 28 | Yellow or shades of yellow  
" | " | 29 | Light colored (whitish, creamy, gray)  
" | " | 30 | Purple or shades of purple  
" | " | 31 | Other than above  
" | " | 32 | Heartwood color similar to sapwood color  
" | " | 33 | Heartwood color distinct from sapwood color  
" | " | 34 | Heartwood with streaks  
Odor | Odor | 35 | Odor distinct  
Specific Gravity | Specific Gravity | 37 | Less than 0.48 g/cm3  
" | " | 38 | 0.48–0.60 g/cm3  
" | " | 39 | Above 0.60 g/cm3   
Growth Rings | Boundaries | 40 | Growth ring boundaries distinct
" | " | 41 | Growth ring boundaries indistinct or absent  
" | Transitions | 42 | Abrupt transition from earlywood to latewood  
" | " | 43 | Gradual transition from earlywood to latewood  
Longitudinal Tracheids | Intertracheary (IT) pitting in radial walls (in earlywood only) | 44 | IT pitting (predominantly) uniseriate  
" | " | 45 | IT pitting (predominantly) two or more seriate  
" | Arrangement of (two or more seriate) tracheid pitting in radial walls (earlywood only) | 46 | IT pitting opposite  
" | " | 47 | IT pitting alternate  
" | Organic deposits in heartwood tracheids | 48 | Organic deposits in heartwood tracheids  
" | Average longitudinal tracheid length (LT length) | 50 | LT length short (less than 3000 μm)  
" | " | 51 | LT length medium (3000 to 5000 μm)  
" | " | 52 | LT length long (over 5000 μm)  
" | Intercellular spaces throughout the wood (transverse section) | 53 | Intercellular spaces throughout the wood  
" | Latewood (LW) tracheid wall thickness (transverse section) | 54 | LW LTs thin-walled (double wall thickness < radial lumen diameter)  
" | " | 55 | LW LTs thick-walled (double wall thickness > radial lumen diameter)  
" | Torus (pits in earlywood tracheids only) | 56 | Torus present  
" | " | 57 | Scalloped torus (Absence not diagnostic)  
" | " | 58 | Torus extensions  
" | Pits with notched borders | 59 | Pits with notched borders  
" | Warty layer visible with light microscope | 60 | Warty layer visible with light microscope  
Helical and Other Thickenings | Helical thickenings (HTs) in longitudinal tracheids | 61 | Helical thickenings present  
" | " | 62 | HTs present throughout the growth increment  
" | " | 63 | HTs well developed only in earlywood  
" | " | 64 | HTs well developed only in latewood  
" | HTs single or grouped in longitudinal tracheids | 65 | HTs single  
" | " | 66 | HTs grouped (double or triple)  
" | Spacing of HTs in earlywood longitudinal tracheids | 67 | HTs narrowly spaced (number of coils > 120 per mm)  
" | " | 68 | HTs widely spaced (number of coils < 120 per mm)  
" | Helical thickenings in ray tracheids | 69 | HTs in ray tracheids commonly present  
" | " | 70 | HTs in ray tracheids (present but) rare  
" | Callitroid thickenings | 71 | Callitroid thickenings  
Axial Parenchyma | Axial Parenchyma | 72 | Axial parenchyma (AP) present  
" | Arrangement of axial parenchyma | 73 | Diffuse axial parenchyma  
" | " | 74 | Tangentially zonate axial parenchyma  
" | " | 75 | Marginal axial parenchyma  
" | Transverse end walls of axial parenchyma | 76 | Smooth AP transverse end walls  
" | " | 77 | Irregularly thickened AP transverse end walls  
" | " | 78 | Beaded or nodular AP transverse end walls  
Rays | Ray tracheids | 79 | Ray tracheids commonly present  
" | " | 80 | Ray tracheids absent or very rare  
" | Cell walls of ray tracheids | 81 | Smooth ray tracheid cell walls  
" | " | 82 | Dentate ray tracheid cell walls  
" | " | 83 | Reticulate ray tracheid cell walls  
" | " | 84 | Ray tracheid pit borders angular or with dentate thickenings  
" | End walls of ray parenchyma cells | 85 | Smooth (unpitted) end walls of ray parenchyma cells  
" | " | 86 | Distinctly pitted end walls of ray parenchyma cells  
" | Horizontal walls of ray parenchyma cells | 87 | Smooth (unpitted) horizontal walls of ray parenchyma cells  
" | " | 88 | Distinctly pitted horizontal walls of ray parenchyma cells  
" | " | 89 | Indentures  
Cross-field Pitting | Cross-field Pitting | 90 | Window-like (fenestriform)  
" | " | 91 | Pinoid  
" | " | 92 | Piceoid  
" | " | 93 | Cupressoid  
" | " | 94 | Taxodioid  
" | " | 95 | Araucarioid  
" | Number of pits per cross-field (earlywood only) | 97 | (large window-like) 1-2 pits per cross-field  
" | " | 98 | 1-3 pits per cross-field  
" | " | 99 | 3-5 pits per cross-field  
" | " | 100 | 6 or more pits per cross-field  
Ray Size | Ray height (number of cells) | 102 | Average ray height very low (up to 4 cells)  
" | " | 103 | Average ray height medium (5 to 15 cells)  
" | " | 104 | Average ray height high (from 16 to 30 cells)  
" | " | 105 | Rays very high (more 30 cells) common  
" | Ray width (applies to rays without canals) | 107 | Rays exclusively uniseriate  
" | " | 108 | Rays 2-3 -seriate in part  
Intercellular Canals | Intercellular Canals | 109 | Axial canals  
" | " | 110 | Radial canals  
" | " | 111 | Traumatic canals (axial or radial)  
" | " | 116 | Thick-walled epithelial cells  
" | " | 117 | Thin-walled epithelial cells  
Mineral Inclusions | Mineral Inclusions | 118 | Crystals present (Only search for presence)  
" | Type of crystal | 119 | Prismatic  
" | " | 120 | Druses  
" | " | 121 | Other forms of crystals  
" | Crystal Location | 122 | Crystals in rays  
" | " | 123 | Crystals in axial parenchyma  
" | " | 124 | Crystals in cells associated with intercellular canals  
Geo Distribuion | Geo Distribution | 1 | Europe and temperate Asia  
" | " | 2 | Europe, excluding Mediterranean  
" | " | 3 | Mediterranean including Northern Africa and Middle East  
" | " | 4 | Temperate Asia (China, Japan, Russia)  
" | " | 5 | Central South Asia  
" | " | 6 | India, Pakistan, Sri Lanka  
" | " | 7 | Myanmar  
" | " | 8 | Southeast Asia and Pacific  
" | " | 9 | Thailand, Laos, Vietnam, Cambodia (Indochina)  
" | " | 10 | Indomalesia  
" | " | 11 | Pacific Islands  
" | " | 12 | Australia and New Zealand  
" | " | 13 | Australia  
" | " | 14 | New Zealand  
" | " | 15 | Tropical mainland Africa and adjacent islands  
" | " | 16 | Tropical Africa  
" | " | 17 | Madagascar & Mauritius, Réunion & Comores  
" | " | 18 | Southern Africa (south of the Tropic of Capricorn)  
" | " | 19 | North America, north of Mexico  
" | " | 20 | Neotropics and temperate Brazil  
" | " | 21 | Mexico and Central America  
" | " | 22 | Caribbean  
" | " | 23 | Tropical South America  
" | " | 24 | Southern Brazil  
" | " | 25 | Temperate South America  

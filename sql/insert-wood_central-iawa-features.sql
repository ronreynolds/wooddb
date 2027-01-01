use wood_central;
set default_storage_engine = InnoDB;

-- so we can group categories by category-group (vessels, growth-rings, etc)
create table if not exists iawa_feature_category_group (
    group_id    int not null auto_increment primary key,
    group_name  varchar(200) not null unique
);

-- so we can group features by category (endgrain-vessel-distribution, endgrain-vessel-size, growth-ring-visiblity, etc. - enum?)
create table if not exists iawa_feature_category (
    category_id     int not null auto_increment primary key,
    group_id        int not null references iawa_feature_category_group(group_id),
    category_name   varchar(200) not null unique,
    index idx_group_id (group_id) -- Fast lookups: "what categories are in group X?"
);

create table if not exists iawa_feature (
    feature_id          int not null auto_increment primary key,
    feature_wood_type   enum('hardwood', 'softwood') not null,  -- no fossil features are imported so no need to track that
    feature_number      int not null comment 'IAWA feature number (not PK because of wood_type)',
    feature_description text not null,
    feature_category_id int not null references iawa_feature_category(category_id),
    unique key compound_key (feature_number, feature_wood_type),
    index idx_category_id (feature_category_id) -- Fast lookups: "what features are in category X?"
);

-- create the feature category-groups, forcing the IDs so we don't have to select them back
insert into iawa_feature_category_group (group_id, group_name) values
    (1,  'Growth rings'),
    (2,  'Vessels'),
    (3,  'Tracheids and fibers'),
    (4,  'Axial parenchyma'),
    (5,  'Rays'),
    (6,  'Secretory elements'),
    (7,  'Mineral inclusions'),
    (8,  'Geo distribution'),
    (9,  'Form'),
    (10, 'Commerce'),
    (11, 'Specific gravity'),
    (12, 'Color'),
    (13, 'Odor'),
    (14, 'Fluorescence'),
    (15, 'Tests'),
    (16, 'Heartwood'),
    (17, 'Longitudinal tracheids'),
    (18, 'Helical/other thickenings'),
    (19, 'Cross-field pitting'),
    (20, 'Intercellular canals');

-- feature categories mapped to feature-groups by name
insert into iawa_feature_category (group_id, category_name)
select g.group_id, fc.name
from (
    -- softwood categories
    select 'Heartwood' AS grp,          'Heartwood color' as name                           union all
    select 'Odor',                      'Odor'                                              union all
    select 'Specific gravity',          'Specific gravity'                                  union all
    select 'Color',                     'Color'                                             union all
    select 'Growth rings',              'Boundaries'                                        union all
    select 'Growth rings',              'Transitions'                                       union all
    select 'Longitudinal tracheids',    'Intertracheary pitting'                            union all
    select 'Longitudinal tracheids',    'Pitting arrangement'                               union all
    select 'Longitudinal tracheids',    'Organic deposits'                                  union all
    select 'Longitudinal tracheids',    'Average longitudinal tracheid length'              union all
    select 'Longitudinal tracheids',    'Intercellular spaces'                              union all
    select 'Longitudinal tracheids',    'Latewood tracheid wall thickness'                  union all
    select 'Longitudinal tracheids',    'Torus'                                             union all
    select 'Longitudinal tracheids',    'Pits with notched borders'                         union all
    select 'Longitudinal tracheids',    'Warty layer'                                       union all
    select 'Longitudinal tracheids',    'Longitudinal tracheid length'                      union all
    select 'Helical/other thickenings', 'Helical thickenings in longitudinal tracheids'     union all
    select 'Helical/other thickenings', 'Helical thickenings single/grouped'                union all
    select 'Helical/other thickenings', 'Helical thickenings spacing'                       union all
    select 'Helical/other thickenings', 'Helical thickenings in ray tracheids'              union all
    select 'Helical/other thickenings', 'Callitroid thickenings'                            union all
    select 'Axial parenchyma',          'Axial parenchyma'                                  union all
    select 'Axial parenchyma',          'Axial parenchyma arrangement'                      union all
    select 'Axial parenchyma',          'Axial parenchyma transverse end walls'             union all
    select 'Rays',                      'Ray tracheids'                                     union all
    select 'Rays',                      'Ray tracheid cell walls'                           union all
    select 'Rays',                      'Ray parenchyma end walls'                          union all
    select 'Rays',                      'Ray parenchyma horizontal walls'                   union all
    select 'Rays',                      'Ray height'                                        union all
    select 'Rays',                      'Ray width'                                         union all
    select 'Cross-field pitting',       'Cross-field pitting'                               union all
    select 'Cross-field pitting',       'Cross-field pit count'                             union all
    select 'Intercellular canals',      'Intercellular canals'                              union all
    select 'Mineral inclusions',        'Mineral inclusions'                                union all
    select 'Mineral inclusions',        'Crystal type'                                      union all
    select 'Mineral inclusions',        'Crystal location'                                  union all
    select 'Geo distribution',          'Geo distribution'                                  union all

    -- hardwood categories
    select 'Growth rings',              'Growth rings'                                      union all
    select 'Vessels',                   'Porosity'                                          union all
    select 'Vessels',                   'Vessel arrangement'                                union all
    select 'Vessels',                   'Vessel groupings'                                  union all
    select 'Vessels',                   'Solitary vessel outline'                           union all
    select 'Vessels',                   'Perforation plates'                                union all
    select 'Vessels',                   'Intervessel pits: arrangement and size'            union all
    select 'Vessels',                   'Vestured pits'                                     union all
    select 'Vessels',                   'Vessel-ray pitting'                                union all
    select 'Vessels',                   'Helical thickenings'                               union all
    select 'Vessels',                   'Vessel lumina mean tangential diameter'            union all
    select 'Vessels',                   'Vessel lumina tangential diameter'                 union all
    select 'Vessels',                   'Vessels per square millimetre'                     union all
    select 'Vessels',                   'Mean vessel element length'                        union all
    select 'Vessels',                   'Tyloses and deposits in vessels'                   union all
    select 'Vessels',                   'Wood vesselless'                                   union all
    select 'Tracheids and fibers',      'Tracheids and fibers'                              union all
    select 'Tracheids and fibers',      'Ground tissue fibers'                              union all
    select 'Tracheids and fibers',      'Septate fibers and parenchyma-like fiber bands'    union all
    select 'Tracheids and fibers',      'Fiber wall thickness'                              union all
    select 'Tracheids and fibers',      'Mean fiber lengths'                                union all
--  select 'Axial parenchyma',          'Axial parenchyma'                                  union all - in softwood categories
    select 'Axial parenchyma',          'Apotracheal axial parenchyma'                      union all
    select 'Axial parenchyma',          'Paratracheal axial parenchyma'                     union all
    select 'Axial parenchyma',          'Banded parenchyma'                                 union all
    select 'Axial parenchyma',          'Axial parenchyma cell type and strand length'      union all
--  select 'Rays',                      'Ray width'                                         union all - in softwood categories
    select 'Rays',                      'Aggregate rays'                                    union all
--  select 'Rays',                      'Ray height'                                        union all - in softwood categories
    select 'Rays',                      'Rays of two distinct sizes'                        union all
    select 'Rays',                      'Ray cellular composition'                          union all
    select 'Rays',                      'Sheath cells'                                      union all
    select 'Rays',                      'Tile cells'                                        union all
    select 'Rays',                      'Perforated ray cells'                              union all
    select 'Rays',                      'Disjunctive ray parenchyma cell walls'             union all
    select 'Rays',                      'Rays per millimetre'                               union all
    select 'Rays',                      'Wood rayless'                                      union all
    select 'Rays',                      'Storied structure'                                 union all
    select 'Secretory elements',        'Oil and mucilage cells'                            union all
--  select 'Secretory elements',        'Intercellular canals'                              union all - in softwood
    select 'Secretory elements',        'Tubes/tubules'                                     union all
    select 'Secretory elements',        'Cambial variants'                                  union all
    select 'Mineral inclusions',        'Prismatic crystals'                                union all
    select 'Mineral inclusions',        'Druses'                                            union all
    select 'Mineral inclusions',        'Other crystal types'                               union all
    select 'Mineral inclusions',        'Other diagnostic crystal features'                 union all
    select 'Mineral inclusions',        'Silica'                                            union all
--  select 'Geo distribution',          'Geo distribution'                                  union all - in softwood
    select 'Form',                      'Habit'                                             union all
    select 'Commerce',                  'Commercial importance'                             union all
--  select 'Specific gravity',          'Specific gravity'                                  union all - in softwood
--  select 'Heartwood',                 'Heartwood color'                                   union all - in softwood
--  select 'Odor',                      'Odor'                                              union all - in softwood
    select 'Fluorescence',              'Heartwood fluorescent'                             union all
    select 'Fluorescence',              'Water & ethanol extracts: fluorescence & color'    union all
    select 'Tests',                     'Froth test'                                        union all
    select 'Tests',                     'Chrome Azurol-S test'                              union all
    select 'Tests',                     'Burning splinter test'
) fc
JOIN iawa_feature_category_group g ON g.group_name = fc.grp;

insert into iawa_feature (feature_wood_type, feature_category_id, feature_number, feature_description)
select f.type, fc.category_id, f.num, f.des
from (
    select 'softwood' as type,  'Geo distribution' as cat,       1 as num,   'Europe and temperate Asia' as des      union all
    select 'softwood', 'Geo distribution',                       2,  'Europe, excluding Mediterranean'               union all
    select 'softwood', 'Geo distribution',                       3,  'Mediterranean including Northern Africa and Middle East' union all
    select 'softwood', 'Geo distribution',                       4,  'Temperate Asia (China, Japan, Russia)'         union all
    select 'softwood', 'Geo distribution',                       5,  'Central South Asia'                            union all
    select 'softwood', 'Geo distribution',                       6,  'India, Pakistan, Sri Lanka'                    union all
    select 'softwood', 'Geo distribution',                       7,  'Myanmar'                                       union all
    select 'softwood', 'Geo distribution',                       8,  'Southeast Asia and Pacific'                    union all
    select 'softwood', 'Geo distribution',                       9,  'Thailand, Laos, Vietnam, Cambodia (Indochina)' union all
    select 'softwood', 'Geo distribution',                      10, 'Indomalesia'                                   union all
    select 'softwood', 'Geo distribution',                      11, 'Pacific Islands'                               union all
    select 'softwood', 'Geo distribution',                      12, 'Australia and New Zealand'                     union all
    select 'softwood', 'Geo distribution',                      13, 'Australia'                                     union all
    select 'softwood', 'Geo distribution',                      14, 'New Zealand'                                   union all
    select 'softwood', 'Geo distribution',                      15, 'Tropical mainland Africa and adjacent islands' union all
    select 'softwood', 'Geo distribution',                      16, 'Tropical Africa'                               union all
    select 'softwood', 'Geo distribution',                      17, 'Madagascar & Mauritius, Réunion & Comores'     union all
    select 'softwood', 'Geo distribution',                      18, 'Southern Africa (south of the Tropic of Capricorn)' union all
    select 'softwood', 'Geo distribution',                      19, 'North America, north of Mexico'                union all
    select 'softwood', 'Geo distribution',                      20, 'Neotropics and temperate Brazil'               union all
    select 'softwood', 'Geo distribution',                      21, 'Mexico and Central America'                    union all
    select 'softwood', 'Geo distribution',                      22, 'Caribbean'                                     union all
    select 'softwood', 'Geo distribution',                      23, 'Tropical South America'                        union all
    select 'softwood', 'Geo distribution',                      24, 'Southern Brazil'                               union all
    select 'softwood', 'Geo distribution',                      25, 'Temperate South America'                       union all
    select 'softwood', 'Heartwood color',                       26, 'Brown or shades of brown'                      union all
    select 'softwood', 'Heartwood color',                       27, 'Red or shades of red'                          union all
    select 'softwood', 'Heartwood color',                       28, 'Yellow or shades of yellow'                    union all
    select 'softwood', 'Heartwood color',                       29, 'Light colored (whitish, creamy, gray)'         union all
    select 'softwood', 'Heartwood color',                       30, 'Purple or shades of purple'                    union all
    select 'softwood', 'Heartwood color',                       31, 'Other than above'                              union all
    select 'softwood', 'Heartwood color',                       32, 'Heartwood color similar to sapwood color'      union all
    select 'softwood', 'Heartwood color',                       33, 'Heartwood color distinct from sapwood color'   union all
    select 'softwood', 'Heartwood color',                       34, 'Heartwood with streaks'                        union all
    select 'softwood', 'Odor',                                  35, 'Odor distinct'                                 union all
    select 'softwood', 'Specific gravity',                      37, 'Less than 0.48 g/cm³'                          union all
    select 'softwood', 'Specific gravity',                      38, '0.48–0.60 g/cm³'                               union all
    select 'softwood', 'Specific gravity',                      39, 'Above 0.60 g/cm³'                              union all
    select 'softwood', 'Boundaries',                            40, 'Growth ring boundaries distinct'               union all
    select 'softwood', 'Boundaries',                            41, 'Growth ring boundaries indistinct or absent'   union all
    select 'softwood', 'Transitions',                           42, 'Abrupt transition from earlywood to latewood'  union all
    select 'softwood', 'Transitions',                           43, 'Gradual transition from earlywood to latewood' union all
    select 'softwood', 'Intertracheary pitting',                44, 'IT pitting (predominantly) uniseriate'         union all
    select 'softwood', 'Intertracheary pitting',                45, 'IT pitting (predominantly) two or more seriate' union all
    select 'softwood', 'Pitting arrangement',                   46, 'IT pitting opposite'                           union all
    select 'softwood', 'Pitting arrangement',                   47, 'IT pitting alternate'                          union all
    select 'softwood', 'Organic deposits',                      48, 'Organic deposits in heartwood tracheids'       union all
    select 'softwood', 'Longitudinal tracheid length',          50, 'LT length short (less than 3000 μm)'           union all
    select 'softwood', 'Longitudinal tracheid length',          51, 'LT length medium (3000 to 5000 μm)'            union all
    select 'softwood', 'Longitudinal tracheid length',          52, 'LT length long (over 5000 μm)'                 union all
    select 'softwood', 'Intercellular spaces',                  53, 'Intercellular spaces throughout the wood'      union all
    select 'softwood', 'Latewood tracheid wall thickness',      54, 'LW LTs thin-walled (double wall thickness < radial lumen diameter)' union all
    select 'softwood', 'Latewood tracheid wall thickness',      55, 'LW LTs thick-walled (double wall thickness > radial lumen diameter)' union all
    select 'softwood', 'Torus',                                 56, 'Torus present'                                         union all
    select 'softwood', 'Torus',                                 57, 'Scalloped torus'                                       union all
    select 'softwood', 'Torus',                                 58, 'Torus extensions'                                      union all
    select 'softwood', 'Pits with notched borders',             59, 'Pits with notched borders' union all
    select 'softwood', 'Warty layer',                           60, 'Warty layer visible with light microscope'   union all
    select 'softwood', 'Helical thickenings',                   61, 'Helical thickenings present' union all
    select 'softwood', 'Helical thickenings',                   62, 'HTs present throughout the growth increment' union all
    select 'softwood', 'Helical thickenings',                   63, 'HTs well developed only in earlywood'    union all
    select 'softwood', 'Helical thickenings',                   64, 'HTs well developed only in latewood' union all
    select 'softwood', 'Helical thickenings single/grouped',    65, 'HTs single'    union all
    select 'softwood', 'Helical thickenings single/grouped',    66, 'HTs grouped (double or triple)'    union all
    select 'softwood', 'Helical thickenings spacing',           67, 'HTs narrowly spaced (number of coils > 120 per mm)'   union all
    select 'softwood', 'Helical thickenings spacing',           68, 'HTs widely spaced (number of coils < 120 per mm)' union all
    select 'softwood', 'Helical thickenings in ray tracheids',  69, 'HTs in ray tracheids commonly present'  union all
    select 'softwood', 'Helical thickenings in ray tracheids',  70, 'HTs in ray tracheids (present but) rare'    union all
    select 'softwood', 'Callitroid thickenings',                71, 'Callitroid thickenings'   union all
    select 'softwood', 'Axial parenchyma',                      72, 'Axial parenchyma (AP) present'  union all
    select 'softwood', 'Axial parenchyma arrangement',          73, 'Diffuse axial parenchyma'  union all
    select 'softwood', 'Axial parenchyma arrangement',          74, 'Tangentially zonate axial parenchyma'  union all
    select 'softwood', 'Axial parenchyma arrangement',          75, 'Marginal axial parenchyma' union all
    select 'softwood', 'Axial parenchyma transverse end walls', 76, 'Smooth AP transverse end walls' union all
    select 'softwood', 'Axial parenchyma transverse end walls', 77, 'Irregularly thickened AP transverse end walls'  union all
    select 'softwood', 'Axial parenchyma transverse end walls', 78, 'Beaded or nodular AP transverse end walls'  union all
    select 'softwood', 'Ray tracheids',                         79, 'Ray tracheids commonly present'    union all
    select 'softwood', 'Ray tracheids',                         80, 'Ray tracheids absent or very rare' union all
    select 'softwood', 'Ray tracheid cell walls',               81, 'Smooth ray tracheid cell walls'  union all
    select 'softwood', 'Ray tracheid cell walls',               82, 'Dentate ray tracheid cell walls' union all
    select 'softwood', 'Ray tracheid cell walls',               83, 'Reticulate ray tracheid cell walls'  union all
    select 'softwood', 'Ray tracheid cell walls',               84, 'Ray tracheid pit borders angular or with dentate thickenings'    union all
    select 'softwood', 'Ray parenchyma end walls',              85, 'Smooth (unpitted) end walls of ray parenchyma cells' union all
    select 'softwood', 'Ray parenchyma end walls',              86, 'Distinctly pitted end walls of ray parenchyma cells' union all
    select 'softwood', 'Ray parenchyma horizontal walls',       87, 'Smooth (unpitted) horizontal walls of ray parenchyma cells'   union all
    select 'softwood', 'Ray parenchyma horizontal walls',       88, 'Distinctly pitted horizontal walls of ray parenchyma cells'   union all
    select 'softwood', 'Ray parenchyma horizontal walls',       89, 'Indentures'   union all
    select 'softwood', 'Cross-field pitting',                   90, 'Window-like (fenestriform)' union all
    select 'softwood', 'Cross-field pitting',                   91, 'Pinoid' union all
    select 'softwood', 'Cross-field pitting',                   92, 'Piceoid'    union all
    select 'softwood', 'Cross-field pitting',                   93, 'Cupressoid' union all
    select 'softwood', 'Cross-field pitting',                   94, 'Taxodioid'  union all
    select 'softwood', 'Cross-field pitting',                   95, 'Araucarioid'    union all
    select 'softwood', 'Cross-field pit count',                 97, '(large window-like) 1-2 pits per cross-field' union all
    select 'softwood', 'Cross-field pit count',                 98, '1-3 pits per cross-field' union all
    select 'softwood', 'Cross-field pit count',                 99, '3-5 pits per cross-field' union all
    select 'softwood', 'Cross-field pit count',                100, '6 or more pits per cross-field'  union all
    select 'softwood', 'Ray height',                           102, 'Average ray height very low (up to 4 cells)' union all
    select 'softwood', 'Ray height',                           103, 'Average ray height medium (5 to 15 cells)'   union all
    select 'softwood', 'Ray height',                           104, 'Average ray height high (from 16 to 30 cells)'   union all
    select 'softwood', 'Ray height',                           105, 'Rays very high (more 30 cells) common'   union all
    select 'softwood', 'Ray width',                            107, 'Rays exclusively uniseriate'  union all
    select 'softwood', 'Ray width',                            108, 'Rays 2-3 -seriate in part'    union all
    select 'softwood', 'Intercellular canals',                 109, 'Axial canals'  union all
    select 'softwood', 'Intercellular canals',                 110, 'Radial canals' union all
    select 'softwood', 'Intercellular canals',                 111, 'Traumatic canals (axial or radial)'    union all
    select 'softwood', 'Intercellular canals',                 116, 'Thick-walled epithelial cells' union all
    select 'softwood', 'Intercellular canals',                 117, 'Thin-walled epithelial cells'  union all
    select 'softwood', 'Mineral inclusions',                   118, 'Crystals present (Only search for presence)' union all
    select 'softwood', 'Crystal type',                         119, 'Prismatic'  union all
    select 'softwood', 'Crystal type',                         120, 'Druses' union all
    select 'softwood', 'Crystal type',                         121, 'Other forms of crystals'    union all
    select 'softwood', 'Crystal location',                     122, 'Crystals in rays'  union all
    select 'softwood', 'Crystal location',                     123, 'Crystals in axial parenchyma'  union all
    select 'softwood', 'Crystal location',                     124, 'Crystals in cells associated with intercellular canals'
) f
JOIN iawa_feature_category fc ON fc.category_name = f.cat;
-- should show 115 rows created

-- hardwood features
insert into iawa_feature (feature_wood_type, feature_category_id, feature_number, feature_description)
select f.type, fc.category_id, f.num, f.des
from (
    select 'hardwood' as type, 'Growth rings' as cat,             1 as num,  'Growth ring boundaries distinct' as des union all
    select 'hardwood', 'Growth rings',                            2, 'Growth ring boundaries indistinct or absent' union all
    select 'hardwood', 'Porosity',                                3, 'Wood ring-porous' union all
    select 'hardwood', 'Porosity',                                4, 'Wood semi-ring-porous' union all
    select 'hardwood', 'Porosity',                                5, 'Wood diffuse-porous' union all
    select 'hardwood', 'Vessel arrangement',                      6, 'Vessels in tangential bands' union all
    select 'hardwood', 'Vessel arrangement',                      7, 'Vessels in diagonal and/or radial pattern' union all
    select 'hardwood', 'Vessel arrangement',                      8, 'Vessels in dendritic pattern' union all
    select 'hardwood', 'Vessel groupings',                        9, 'Vessels exclusively solitary (90% or more)' union all
    select 'hardwood', 'Vessel groupings',                       10, 'Vessels in radial multiples of 4 or more common' union all
    select 'hardwood', 'Vessel groupings',                       11, 'Vessel clusters common' union all
    select 'hardwood', 'Solitary vessel outline',                12, 'Solitary vessel outline angular' union all
    select 'hardwood', 'Perforation plates',                     13, 'Simple perforation plates' union all
    select 'hardwood', 'Perforation plates',                     14, 'Scalariform perforation plates' union all
    select 'hardwood', 'Perforation plates',                     15, 'Scalariform perforation plates with <= 10 bars' union all
    select 'hardwood', 'Perforation plates',                     16, 'Scalariform perforation plates with 10 - 20 bars' union all
    select 'hardwood', 'Perforation plates',                     17, 'Scalariform perforation plates with 20 - 40 bars' union all
    select 'hardwood', 'Perforation plates',                     18, 'Scalariform perforation plates with >= 40 bars' union all
    select 'hardwood', 'Perforation plates',                     19, 'Reticulate, foraminate, and / or other types of multiple perforation plates' union all
    select 'hardwood', 'Intervessel pits: arrangement and size', 20, 'Intervessel pits scalariform' union all
    select 'hardwood', 'Intervessel pits: arrangement and size', 21, 'Intervessel pits opposite' union all
    select 'hardwood', 'Intervessel pits: arrangement and size', 22, 'Intervessel pits alternate' union all
    select 'hardwood', 'Intervessel pits: arrangement and size', 23, 'Shape of alternate pits polygonal' union all
    select 'hardwood', 'Intervessel pits: arrangement and size', 24, 'Minute - <= 4 µm' union all
    select 'hardwood', 'Intervessel pits: arrangement and size', 25, 'Small - 4 - 7 µm' union all
    select 'hardwood', 'Intervessel pits: arrangement and size', 26, 'Medium - 7 - 10 µm' union all
    select 'hardwood', 'Intervessel pits: arrangement and size', 27, 'Large - >= 10 µm' union all
    select 'hardwood', 'Vestured pits',                          29, 'Vestured pits' union all
    select 'hardwood', 'Vessel-ray pitting',                     30, 'Vessel-ray pits with distinct borders; similar to intervessel pits in size and shape throughout the ray cell' union all
    select 'hardwood', 'Vessel-ray pitting',                     31, 'Vessel-ray pits with much reduced borders to apparently simple: pits rounded or angular' union all
    select 'hardwood', 'Vessel-ray pitting',                     32, 'Vessel-ray pits with much reduced borders to apparently simple: pits horizontal (scalariform, gash-like) to vertical (palisade)' union all
    select 'hardwood', 'Vessel-ray pitting',                     33, 'Vessel-ray pits of two distinct sizes or types in the same ray cell' union all
    select 'hardwood', 'Vessel-ray pitting',                     34, 'Vessel-ray pits unilaterally compound and coarse (over 10 µm)' union all
    select 'hardwood', 'Vessel-ray pitting',                     35, 'Vessel-ray pits restricted to marginal rows' union all
    select 'hardwood', 'Helical thickenings',                    36, 'Helical thickenings in vessel elements present' union all
    select 'hardwood', 'Helical thickenings',                    37, 'Helical thickenings throughout body of vessel element' union all
    select 'hardwood', 'Helical thickenings',                    38, 'Helical thickenings only in vessel element tails' union all
    select 'hardwood', 'Helical thickenings',                    39, 'Helical thickenings only in narrower vessel elements' union all
    select 'hardwood', 'Vessel lumina mean tangential diameter', 40, '<= 50 µm' union all
    select 'hardwood', 'Vessel lumina mean tangential diameter', 41, '50 - 100 µm' union all
    select 'hardwood', 'Vessel lumina mean tangential diameter', 42, '100 - 200 µm' union all
    select 'hardwood', 'Vessel lumina mean tangential diameter', 43, '>= 200 µm' union all
    select 'hardwood', 'Vessel lumina tangential diameter',      45, 'Vessels of two distinct diameter classes, wood not ring-porous' union all
    select 'hardwood', 'Vessels per square millimetre',          46, '<= 5 vessels per square millimetre' union all
    select 'hardwood', 'Vessels per square millimetre',          47, '5 - 20 vessels per square millimetre' union all
    select 'hardwood', 'Vessels per square millimetre',          48, '20 - 40 vessels per square millimetre' union all
    select 'hardwood', 'Vessels per square millimetre',          49, '40 - 100 vessels per square millimetre' union all
    select 'hardwood', 'Vessels per square millimetre',          50, '>= 100 vessels per square millimetre' union all
    select 'hardwood', 'Mean vessel element length',             52, '<= 350 µm' union all
    select 'hardwood', 'Mean vessel element length',             53, '350 - 800 µm' union all
    select 'hardwood', 'Mean vessel element length',             54, '>= 800 µm' union all
    select 'hardwood', 'Tyloses and deposits in vessels',        56, 'Tyloses common' union all
    select 'hardwood', 'Tyloses and deposits in vessels',        57, 'Tyloses sclerotic' union all
    select 'hardwood', 'Tyloses and deposits in vessels',        58, 'Gums and other deposits in heartwood vessels' union all
    select 'hardwood', 'Wood vesselless',                        59, 'Wood vesselless' union all
    select 'hardwood', 'Tracheids and fibers',                   60, 'Vascular / vasicentric tracheids present' union all
    select 'hardwood', 'Ground tissue fibers',                   61, 'Fibres with simple to minutely bordered pits' union all
    select 'hardwood', 'Ground tissue fibers',                   62, 'Fibres with distinctly bordered pits' union all
    select 'hardwood', 'Ground tissue fibers',                   63, 'Fibre pits common in both radial and tangential walls' union all
    select 'hardwood', 'Ground tissue fibers',                   64, 'Helical thickenings in ground tissue fibres' union all
    select 'hardwood', 'Septate fibers and parenchyma-like fiber bands',  65, 'Septate fibres present' union all
    select 'hardwood', 'Septate fibers and parenchyma-like fiber bands',  66, 'Non-septate fibres present' union all
    select 'hardwood', 'Septate fibers and parenchyma-like fiber bands',  67, 'Parenchyma-like fibre bands alternating with ordinary fibres' union all
    select 'hardwood', 'Fiber wall thickness',                   68, 'Fibres very thin-walled' union all
    select 'hardwood', 'Fiber wall thickness',                   69, 'Fibres thin- to thick-walled' union all
    select 'hardwood', 'Fiber wall thickness',                   70, 'Fibres very thick-walled' union all
    select 'hardwood', 'Mean fiber lengths',                     71, '<= 900 µm' union all
    select 'hardwood', 'Mean fiber lengths',                     72, '900-1600 µm' union all
    select 'hardwood', 'Mean fiber lengths',                     73, '>= 1600 µm' union all
    select 'hardwood', 'Axial parenchyma',                       75, 'Axial parenchyma absent or extremely rare' union all
    select 'hardwood', 'Apotracheal axial parenchyma',           76, 'Axial parenchyma diffuse' union all
    select 'hardwood', 'Apotracheal axial parenchyma',           77, 'Axial parenchyma diffuse-in-aggregates' union all
    select 'hardwood', 'Paratracheal axial parenchyma',          78, 'Axial parenchyma scanty paratracheal' union all
    select 'hardwood', 'Paratracheal axial parenchyma',          79, 'Axial parenchyma vasicentric' union all
    select 'hardwood', 'Paratracheal axial parenchyma',          80, 'Axial parenchyma aliform' union all
    select 'hardwood', 'Paratracheal axial parenchyma',          81, 'Axial parenchyma lozenge-aliform' union all
    select 'hardwood', 'Paratracheal axial parenchyma',          82, 'Axial parenchyma winged-aliform' union all
    select 'hardwood', 'Paratracheal axial parenchyma',          83, 'Axial parenchyma confluent' union all
    select 'hardwood', 'Paratracheal axial parenchyma',          84, 'Axial parenchyma unilateral paratracheal' union all
    select 'hardwood', 'Banded parenchyma',                      85, 'Axial parenchyma bands more than three cells wide' union all
    select 'hardwood', 'Banded parenchyma',                      86, 'Axial parenchyma in narrow bands or lines up to three cells wide' union all
    select 'hardwood', 'Banded parenchyma',                      87, 'Axial parenchyma reticulate' union all
    select 'hardwood', 'Banded parenchyma',                      88, 'Axial parenchyma scalariform' union all
    select 'hardwood', 'Banded parenchyma',                      89, 'Axial parenchyma in marginal or in seemingly marginal bands' union all
    select 'hardwood', 'Axial parenchyma cell type and strand length',  90, 'Fusiform parenchyma cells' union all
    select 'hardwood', 'Axial parenchyma cell type and strand length',  91, 'Two cells per parenchyma strand' union all
    select 'hardwood', 'Axial parenchyma cell type and strand length',  92, 'Four (3-4) cells per parenchyma strand' union all
    select 'hardwood', 'Axial parenchyma cell type and strand length',  93, 'Eight (5-8) cells per parenchyma strand' union all
    select 'hardwood', 'Axial parenchyma cell type and strand length',  94, 'Over eight cells per parenchyma strand' union all
    select 'hardwood', 'Axial parenchyma cell type and strand length',  95, 'Unlignified parenchyma' union all
    select 'hardwood', 'Ray width',                              96, 'Rays exclusively uniseriate' union all
    select 'hardwood', 'Ray width',                              97, 'Ray width 1 to 3 cells' union all
    select 'hardwood', 'Ray width',                              98, 'Larger rays commonly 4 - to 10 seriate' union all
    select 'hardwood', 'Ray width',                              99, 'Larger rays commonly > 10-seriate' union all
    select 'hardwood', 'Ray width',                             100, 'Rays with multiseriate portion(s) as wide as uniseriate portions' union all
    select 'hardwood', 'Aggregate rays',                        101, 'Aggregate rays' union all
    select 'hardwood', 'Ray height',                            102, 'Ray height > 1 mm' union all
    select 'hardwood', 'Rays of two distinct sizes',            103, 'Rays of two distinct sizes' union all
    select 'hardwood', 'Ray cellular composition',              104, 'All ray cells procumbent' union all
    select 'hardwood', 'Ray cellular composition',              105, 'All ray cells upright and / or square' union all
    select 'hardwood', 'Ray cellular composition',              106, 'Body ray cells procumbent with one row of upright and / or square marginal cells' union all
    select 'hardwood', 'Ray cellular composition',              107, 'Body ray cells procumbent with mostly 2-4 rows of upright and / or square marginal cells' union all
    select 'hardwood', 'Ray cellular composition',              108, 'Body ray cells procumbent with over 4 rows of upright and / or square marginal cells' union all
    select 'hardwood', 'Ray cellular composition',              109, 'Rays with procumbent, square and upright cells mixed throughout the ray' union all
    select 'hardwood', 'Sheath cells',                          110, 'Sheath cells' union all
    select 'hardwood', 'Tile cells',                            111, 'Tile cells' union all
    select 'hardwood', 'Perforated ray cells',                  112, 'Perforated ray cells' union all
    select 'hardwood', 'Disjunctive ray parenchyma cell walls', 113, 'Disjunctive ray parenchyma cell walls' union all
    select 'hardwood', 'Rays per millimetre',                   114, '<= 4 / mm' union all
    select 'hardwood', 'Rays per millimetre',                   115, '4-12 / mm' union all
    select 'hardwood', 'Rays per millimetre',                   116, '>= 12 /mm' union all
    select 'hardwood', 'Wood rayless',                          117, 'Wood rayless' union all
    select 'hardwood', 'Storied structure',                     118, 'All rays storied' union all
    select 'hardwood', 'Storied structure',                     119, 'Low rays storied, high rays non-storied.' union all
    select 'hardwood', 'Storied structure',                     120, 'Axial parenchyma and / or vessel elements storied' union all
    select 'hardwood', 'Storied structure',                     121, 'Fibres storied' union all
    select 'hardwood', 'Storied structure',                     122, 'Rays and / or axial elements irregularly storied' union all
    select 'hardwood', 'Oil and mucilage cells',                124, 'Oil and / or mucilage cells associated with ray parenchyma' union all
    select 'hardwood', 'Oil and mucilage cells',                125, 'Oil and / or mucilage cells associated with axial parenchyma' union all
    select 'hardwood', 'Oil and mucilage cells',                126, 'Oil and / or mucilage cells present among fibres' union all
    select 'hardwood', 'Intercellular canals',                  127, 'Axial canals in long tangential lines' union all
    select 'hardwood', 'Intercellular canals',                  128, 'Axial canals in short tangential lines' union all
    select 'hardwood', 'Intercellular canals',                  129, 'Axial canals diffuse' union all
    select 'hardwood', 'Intercellular canals',                  130, 'Radial canals' union all
    select 'hardwood', 'Intercellular canals',                  131, 'Intercellular canals of traumatic origin' union all
    select 'hardwood', 'Tubes/tubules',                         132, 'Laticifers or tanniniferous tubes' union all
    select 'hardwood', 'Cambial variants',                      133, 'Included phloem, concentric' union all
    select 'hardwood', 'Cambial variants',                      134, 'Included phloem, diffuse' union all
    select 'hardwood', 'Cambial variants',                      135, 'Other cambial variants' union all
    select 'hardwood', 'Prismatic crystals',                    136, 'Prismatic crystals present' union all
    select 'hardwood', 'Prismatic crystals',                    137, 'Prismatic crystals in upright and / or square ray cells' union all
    select 'hardwood', 'Prismatic crystals',                    138, 'Prismatic crystals in procumbent ray cells' union all
    select 'hardwood', 'Prismatic crystals',                    139, 'Prismatic crystals in radial alignment in procumbent ray cells' union all
    select 'hardwood', 'Prismatic crystals',                    140, 'Prismatic crystals in chambered upright and / or square ray cells' union all
    select 'hardwood', 'Prismatic crystals',                    141, 'Prismatic crystals in non-chambered axial parenchyma cells' union all
    select 'hardwood', 'Prismatic crystals',                    142, 'Prismatic crystals in chambered axial parenchyma cells' union all
    select 'hardwood', 'Prismatic crystals',                    143, 'Prismatic crystals in fibres' union all
    select 'hardwood', 'Druses',                                144, 'Druses present' union all
    select 'hardwood', 'Druses',                                145, 'Druses in ray parenchyma cells' union all
    select 'hardwood', 'Druses',                                146, 'Druses in axial parenchyma cells' union all
    select 'hardwood', 'Druses',                                147, 'Druses in fibres' union all
    select 'hardwood', 'Druses',                                148, 'Druses in chambered cells' union all
    select 'hardwood', 'Other crystal types',                   149, 'Raphides' union all
    select 'hardwood', 'Other crystal types',                   150, 'Acicular crystals' union all
    select 'hardwood', 'Other crystal types',                   151, 'Styloids and / or elongate crystals' union all
    select 'hardwood', 'Other crystal types',                   152, 'Crystals of other shapes (mostly small)' union all
    select 'hardwood', 'Other crystal types',                   153, 'Crystal sand' union all
    select 'hardwood', 'Other diagnostic crystal features',     154, 'More than one crystal of about the same size per cell or chamber' union all
    select 'hardwood', 'Other diagnostic crystal features',     155, 'Two distinct sizes of crystals per cell or chamber' union all
    select 'hardwood', 'Other diagnostic crystal features',     156, 'Crystals in enlarged cells' union all
    select 'hardwood', 'Other diagnostic crystal features',     157, 'Crystals in tyloses' union all
    select 'hardwood', 'Other diagnostic crystal features',     158, 'Cystoliths' union all
    select 'hardwood', 'Silica',                                159, 'Silica bodies present' union all
    select 'hardwood', 'Silica',                                160, 'Silica bodies in ray cells' union all
    select 'hardwood', 'Silica',                                161, 'Silica bodies in axial parenchyma cells' union all
    select 'hardwood', 'Silica',                                162, 'Silica bodies in fibres' union all
    select 'hardwood', 'Silica',                                163, 'Vitreous silica' union all
    select 'hardwood', 'Geo distribution',                      164, 'Europe and temperate Asia (B&F:75)' union all
    select 'hardwood', 'Geo distribution',                      165, 'Europe, excluding Mediterranean' union all
    select 'hardwood', 'Geo distribution',                      166, 'Mediterranean including Northern Africa and Middle East' union all
    select 'hardwood', 'Geo distribution',                      167, 'Temperate Asia (China), Japan, Russia' union all
    select 'hardwood', 'Geo distribution',                      168, 'Central South Asia (B&F:75)' union all
    select 'hardwood', 'Geo distribution',                      169, 'India, Pakistan, Sri Lanka' union all
    select 'hardwood', 'Geo distribution',                      170, 'Burma' union all
    select 'hardwood', 'Geo distribution',                      171, 'Southeast Asia and Pacific (B&F:76)' union all
    select 'hardwood', 'Geo distribution',                      172, 'Thailand, Laos, Vietnam, Cambodia (Indochina)' union all
    select 'hardwood', 'Geo distribution',                      173, 'Indomalesia: Indonesia, Philippines, Malaysia, Brunei, Papua, New Guinea, and Solomon Islands' union all
    select 'hardwood', 'Geo distribution',                      174, 'Pacific Islands (including New Caledonia, Samoa, Hawaii, and Fiji)' union all
    select 'hardwood', 'Geo distribution',                      175, 'Australia and New Zealand (B&F:77)' union all
    select 'hardwood', 'Geo distribution',                      176, 'Australia' union all
    select 'hardwood', 'Geo distribution',                      177, 'New Zealand' union all
    select 'hardwood', 'Geo distribution',                      178, 'Tropical mainland Africa and adjacent islands (B&F:78)' union all
    select 'hardwood', 'Geo distribution',                      179, 'Tropical Africa' union all
    select 'hardwood', 'Geo distribution',                      180, 'Madagascar & Mauritius, Réunion & Comores' union all
    select 'hardwood', 'Geo distribution',                      181, 'Southern Africa (south of the Tropic of Capricorn) (B&F:79)' union all
    select 'hardwood', 'Geo distribution',                      182, 'North America, north of Mexico (B&F:80)' union all
    select 'hardwood', 'Geo distribution',                      183, 'Neotropics and temperate Brazil (B&F:81)' union all
    select 'hardwood', 'Geo distribution',                      184, 'Mexico and Central America' union all
    select 'hardwood', 'Geo distribution',                      185, 'Carribean' union all
    select 'hardwood', 'Geo distribution',                      186, 'Tropical South America' union all
    select 'hardwood', 'Geo distribution',                      187, 'Southern Brazil' union all
    select 'hardwood', 'Geo distribution',                      188, 'Temperate South America including Argentina, Chile, Uruguay, and S. Paraguay (B&F:82)' union all
    select 'hardwood', 'Habit',                                 189, 'Tree' union all
    select 'hardwood', 'Habit',                                 190, 'Shrub' union all
    select 'hardwood', 'Habit',                                 191, 'Vine / liana' union all
    select 'hardwood', 'Commercial importance',                 192, 'Wood of commercial importance' union all
    select 'hardwood', 'Specific gravity',                      193, 'Basic specific gravity low, <= 0.40' union all
    select 'hardwood', 'Specific gravity',                      194, 'Basic specific gravity medium, 0.40-0.75' union all
    select 'hardwood', 'Specific gravity',                      195, 'Basic specific gravity high, >= 0.75' union all
    select 'hardwood', 'Heartwood color',                       196, 'Heartwood color darker than sapwood color' union all
    select 'hardwood', 'Heartwood color',                       197, 'Heartwood basically brown or shades of brown' union all
    select 'hardwood', 'Heartwood color',                       198, 'Heartwood basically red or shades of red' union all
    select 'hardwood', 'Heartwood color',                       199, 'Heartwood basically yellow or shades of yellow' union all
    select 'hardwood', 'Heartwood color',                       200, 'Heartwood basically white to grey' union all
    select 'hardwood', 'Heartwood color',                       201, 'Heartwood with streaks' union all
    select 'hardwood', 'Heartwood color',                       202, 'Heartwood not as above' union all
    select 'hardwood', 'Odor',                                  203, 'Distinct odour' union all
    select 'hardwood', 'Heartwood fluorescent',                 204, 'Heartwood flourescent' union all
    select 'hardwood', 'Water & ethanol extracts: fluorescence & color', 205, 'Water extract fluorescent' union all
    select 'hardwood', 'Water & ethanol extracts: fluorescence & color', 206, 'Water extract basically colorless to brown or shades of brown' union all
    select 'hardwood', 'Water & ethanol extracts: fluorescence & color', 207, 'Water extract basically red or shades of red' union all
    select 'hardwood', 'Water & ethanol extracts: fluorescence & color', 208, 'Water extract basically yellow or shades of yellow' union all
    select 'hardwood', 'Water & ethanol extracts: fluorescence & color', 209, 'Water extract not as above' union all
    select 'hardwood', 'Water & ethanol extracts: fluorescence & color', 210, 'Ethanol extract fluorescent' union all
    select 'hardwood', 'Water & ethanol extracts: fluorescence & color', 211, 'Ethanol extract basically colorless to brown or shades of brown' union all
    select 'hardwood', 'Water & ethanol extracts: fluorescence & color', 212, 'Ethanol extract basically red or shades of red' union all
    select 'hardwood', 'Water & ethanol extracts: fluorescence & color', 213, 'Ethanol extract basically yellow or shades of yellow' union all
    select 'hardwood', 'Water & ethanol extracts: fluorescence & color', 214, 'Ethanol extract not as above' union all
    select 'hardwood', 'Froth test',                            215, 'Froth test positive' union all
    select 'hardwood', 'Chrome Azurol-S test',                  216, 'Chrome Azurol-S test positive' union all
    select 'hardwood', 'Burning splinter test',                 217, 'Splinter burns to charcoal' union all
    select 'hardwood', 'Burning splinter test',                 218, 'Splinter burns to a full ash: Color of ash bright white' union all
    select 'hardwood', 'Burning splinter test',                 219, 'Splinter burns to a full ash: Color of ash yellow-brown' union all
    select 'hardwood', 'Burning splinter test',                 220, 'Splinter burns to a full ash: Color of ash other than above' union all
    select 'hardwood', 'Burning splinter test',                 221, 'Splinter burns to a partial ash'
) f
JOIN iawa_feature_category fc ON fc.category_name = f.cat;
-- should show 215 rows created
-- NOTE: must be run as mariadb-admin user

-- the cooked and normalized data for searching and viewing; it is updated by ETL processes that pull from source-specific import_ databases
create database if not exists wood_central default charset=utf8mb3 collate=utf8mb3_general_ci;
-- contains the import tables used for processing data from InsideWood.lib.ncsu.edu
create database if not exists import_insidewood default charset=utf8mb3 collate=utf8mb3_general_ci;
-- contains the import tables used for processing data from Wood-Database.com
create database if not exists import_wooddatabase default charset=utf8mb3 collate=utf8mb3_general_ci;
-- contains the import tables used for processing data from HobbitHouseInc.com
create database if not exists import_hobbithouse default charset=utf8mb3 collate=utf8mb3_general_ci;
-- contains all state-tracking data for the ETL processes (regardless of source DB)
create database if not exists etl_state default charset=utf8mb3 collate=utf8mb3_general_ci;

-- grant permissions to the wood_db user (for now 1 user for all 4 rather than separate users for each DB)
grant all privileges on wood_central.*          to 'wood_db_user'@'localhost';
grant all privileges on import_insidewood.*     to 'wood_db_user'@'localhost';
grant all privileges on import_wooddatabase.*   to 'wood_db_user'@'localhost';
grant all privileges on import_hobbithouse.*    to 'wood_db_user'@'localhost';
grant all privileges on etl_state.*             to 'wood_db_user'@'localhost';

-- NOTE: must be run as mariadb-admin user

-- wood_db is the cooked and normalized data for searching and viewing; it is updated by ETL processes that pull from their own databases
create database if not exists wood_db default charset=utf8mb3 collate=utf8mb3_general_ci;
-- insidewood_import_db contains the import tables used for processing data from InsideWood.lib.ncsu.edu
create database if not exists insidewood_import_db default charset=utf8mb3 collate=utf8mb3_general_ci;
-- wooddatabase_import_db contains the import tables used for processing data from Wood-Database.com
create database if not exists wooddatabase_import_db default charset=utf8mb3 collate=utf8mb3_general_ci;
-- hobbithouse_import_db contains the import tables used for processing data from HobbitHouseInc.com
create database if not exists hobbithouse_import_db default charset=utf8mb3 collate=utf8mb3_general_ci;

-- grant permissions to the wood_db user (for now 1 user for all 4 rather than separate users for each DB)
grant all privileges on wood_db.*                   to 'wood_db_user'@'localhost';
grant all privileges on insidewood_import_db.*      to 'wood_db_user'@'localhost';
grant all privileges on wooddatabase_import_db.*    to 'wood_db_user'@'localhost';
grant all privileges on hobbithouse_import_db.*     to 'wood_db_user'@'localhost';
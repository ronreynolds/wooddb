package com.ronreynolds.util.jdbi;

import com.ronreynolds.util.exceptions.Exceptions;
import com.ronreynolds.util.logging.LogLevel;
import com.ronreynolds.util.logging.PrintWriterLoggerAdapter;
import lombok.CustomLog;
import org.apache.commons.dbcp2.BasicDataSource;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.mysql.MysqlPlugin;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;

@CustomLog
public enum DB {
    import_insidewood("jdbc:mariadb://localhost/import_insidewood"),
    import_hobbithouse("jdbc:mariadb://localhost/import_hobbithouse"),
    import_wooddatabase("jdbc:mariadb://localhost/import_wooddatabase"),
    etl_state("jdbc:mariadb://localhost/etl_state"),
    wood_central("jdbc:mariadb://localhost/wood_central");

    private static final SqlObjectPlugin SQL_PLUGIN   = new SqlObjectPlugin();
    private static final MysqlPlugin     MYSQL_PLUGIN = new MysqlPlugin();
    private final        BasicDataSource dataSource;

    DB(String dbUrl) {
        this.dataSource = createDataSource(dbUrl);
    }

    public Jdbi getJdbi() {
        Jdbi jdbi = Jdbi.create(this.dataSource);
        jdbi.installPlugin(SQL_PLUGIN);
        jdbi.installPlugin(MYSQL_PLUGIN);
        return jdbi;
    }

    /**
     * short-hand for getting an on-demand extension (typically a DAO) from the DB's jdbi wrapper
     * @param type the type of the bean to return
     * @return an instance of the specified bean via <code>JDBI.onDemand(type)</code>
     * @param <T> the type of the bean/extension
     */
    public <T> T get(Class<T> type) {
        return getJdbi().onDemand(type);
    }

    private static BasicDataSource createDataSource(String url) {
        BasicDataSource ds = new BasicDataSource();
        ds.setDriverClassName("org.mariadb.jdbc.Driver");
        ds.setUrl(url);
        ds.setUsername(System.getenv("WOOD_DB_USER"));
        ds.setPassword(System.getenv("WOOD_DB_PASSWORD"));
        ds.setInitialSize(1);
        ds.setTestOnBorrow(true);
        ds.setValidationQuery("SELECT 1");
        ds.setAbandonedLogWriter(PrintWriterLoggerAdapter.of(log, LogLevel.WARN));
        Exceptions.remapToRuntime(() -> ds.setLogWriter(PrintWriterLoggerAdapter.of(log, LogLevel.INFO)));
        return ds;
    }
}

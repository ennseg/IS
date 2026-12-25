package ru.itmo.is.lab1.orm;

import org.apache.commons.dbcp2.BasicDataSource;
import java.time.Duration;

public class ConnectionPool {
    public static void configure(BasicDataSource basicDataSource) {
        basicDataSource.setDriverClassName("org.postgresql.Driver");
        basicDataSource.addConnectionProperty("ApplicationName","LR3-DBCP2-s467530");

        basicDataSource.setUrl(System.getenv("DB_URL"));
        basicDataSource.setUsername(System.getenv("DB_USER"));
        basicDataSource.setPassword(System.getenv("DB_PASSWORD"));

        basicDataSource.setInitialSize(2);
        basicDataSource.setMinIdle(2);
        basicDataSource.setMaxIdle(10);
        basicDataSource.setMaxTotal(10);

        basicDataSource.setMaxWait(Duration.ofSeconds(5));
        basicDataSource.setDurationBetweenEvictionRuns(Duration.ofSeconds(30));
        basicDataSource.setSoftMinEvictableIdle(Duration.ofMinutes(2));

        basicDataSource.setTestOnBorrow(true);
        basicDataSource.setValidationQuery("SELECT 1");
    }
}

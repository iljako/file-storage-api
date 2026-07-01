package com.ilja.filestorage.util;

import org.flywaydb.core.Flyway;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class FlywayInitializer implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        Flyway flyway = Flyway.configure()
                .dataSource(
                        DatabaseConfig.getProperty("db.url"),
                        DatabaseConfig.getProperty("db.user"),
                        DatabaseConfig.getProperty("db.password")
                )
                .locations("classpath:db/migration")
                .load();
        flyway.migrate();
    }
}
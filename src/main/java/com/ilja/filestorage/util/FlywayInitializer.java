package com.ilja.filestorage.util;

import org.flywaydb.core.Flyway;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class FlywayInitializer implements ServletContextListener {
    public final String DB_URL = "jdbc:postgresql://localhost:5432/file_storage";
    public final String DB_USER = "postgres";
    public final String DB_PWD = "postgres";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        Flyway flyway = Flyway.configure()
                .dataSource(DB_URL, DB_USER, DB_PWD)
                .load();
        flyway.migrate();
    }
}

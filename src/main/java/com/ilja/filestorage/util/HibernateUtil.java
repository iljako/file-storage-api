package com.ilja.filestorage.util;

import com.ilja.filestorage.model.Event;
import com.ilja.filestorage.model.File;
import com.ilja.filestorage.model.User;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

import java.util.HashMap;
import java.util.Map;

public class HibernateUtil {
    private static SessionFactory sessionFactory;

    static {
        try {
            Map<String, Object> settings = new HashMap<>();
            settings.put("hibernate.connection.driver_class", DatabaseConfig.getProperty("db.driver"));
            settings.put("hibernate.connection.url", DatabaseConfig.getProperty("db.url"));
            settings.put("hibernate.connection.username", DatabaseConfig.getProperty("db.user"));
            settings.put("hibernate.connection.password", DatabaseConfig.getProperty("db.password"));
            settings.put("hibernate.dialect", DatabaseConfig.getProperty("hibernate.dialect"));
            settings.put("hibernate.show_sql", DatabaseConfig.getProperty("hibernate.show_sql"));
            settings.put("hibernate.format_sql", DatabaseConfig.getProperty("hibernate.format_sql"));
            settings.put("hibernate.hbm2ddl.auto", DatabaseConfig.getProperty("hibernate.hbm2ddl.auto"));

            StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                    .applySettings(settings)
                    .build();

            sessionFactory = new MetadataSources(registry)
                    .addAnnotatedClass(User.class)
                    .addAnnotatedClass(File.class)
                    .addAnnotatedClass(Event.class)
                    .buildMetadata()
                    .buildSessionFactory();

        } catch (Throwable ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        getSessionFactory().close();
    }
}
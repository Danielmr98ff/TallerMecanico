package com.cesur.taller.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public class HibernateUtil {

    private static final EntityManagerFactory EMF = buildEntityManagerFactory();

    private static EntityManagerFactory buildEntityManagerFactory() {
        Map<String, String> overrides = new HashMap<>();
        if (System.getenv("DB_URL") != null) {
            overrides.put("jakarta.persistence.jdbc.url", System.getenv("DB_URL"));
        }
        if (System.getenv("DB_USER") != null) {
            overrides.put("jakarta.persistence.jdbc.user", System.getenv("DB_USER"));
        }
        if (System.getenv("DB_PASSWORD") != null) {
            overrides.put("jakarta.persistence.jdbc.password", System.getenv("DB_PASSWORD"));
        }
        return Persistence.createEntityManagerFactory("tallerPU", overrides);
    }

    public static EntityManager getEntityManager() {
        return EMF.createEntityManager();
    }

    public static void close() {
        if (EMF.isOpen()) {
            EMF.close();
        }
    }
}
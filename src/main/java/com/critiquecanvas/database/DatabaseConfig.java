package com.critiquecanvas.database;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {
    private static DatabaseConfig instance;
    private Properties properties;

    private DatabaseConfig() {
        properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (properties.getProperty("supabase.url") == null || properties.getProperty("supabase.url").startsWith("$")) {
            properties.setProperty("supabase.url", System.getenv("VITE_SUPABASE_URL"));
        }
        if (properties.getProperty("supabase.anon.key") == null || properties.getProperty("supabase.anon.key").startsWith("$")) {
            properties.setProperty("supabase.anon.key", System.getenv("VITE_SUPABASE_ANON_KEY"));
        }
        if (properties.getProperty("supabase.db.url") == null || properties.getProperty("supabase.db.url").startsWith("$")) {
            properties.setProperty("supabase.db.url", System.getenv("SUPABASE_DB_URL"));
        }
    }

    public static DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    public String getSupabaseUrl() {
        return properties.getProperty("supabase.url");
    }

    public String getSupabaseAnonKey() {
        return properties.getProperty("supabase.anon.key");
    }

    public String getSupabaseDbUrl() {
        return properties.getProperty("supabase.db.url");
    }
}

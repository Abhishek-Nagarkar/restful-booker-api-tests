package com.apitesting.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads settings from config.properties on the classpath.
 * Any key can be overridden with a JVM system property, e.g.
 *   mvn test -DbaseUrl=http://localhost:3001
 * System property > environment variable > properties file.
 */
public final class Config {

    private static final Properties PROPS = load();

    private Config() { }

    private static Properties load() {
        Properties p = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties not found on classpath");
            }
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config.properties", e);
        }
        return p;
    }

    public static String get(String key) {
        String sys = System.getProperty(key);
        if (sys != null && !sys.isBlank()) return sys;

        String env = System.getenv(key.toUpperCase().replace('.', '_'));
        if (env != null && !env.isBlank()) return env;

        String value = PROPS.getProperty(key);
        if (value == null) throw new IllegalStateException("Missing config key: " + key);
        return value;
    }

    public static String baseUrl()  { return get("baseUrl"); }
    public static String username() { return get("auth.username"); }
    public static String password() { return get("auth.password"); }
}

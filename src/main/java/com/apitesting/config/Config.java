package com.apitesting.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Layered configuration, highest priority first:
 *   1. JVM system property     mvn test -DbaseUrl=http://localhost:3001
 *   2. Environment variable    BASEURL=..., AUTH_USERNAME=...
 *   3. env/{env}.properties    chosen with -Denv=local (default: public)
 *   4. config.properties       shared defaults
 */
public final class Config {

    private static final String ENV = System.getProperty("env", "public");
    private static final Properties PROPS = load();

    private Config() { }

    private static Properties load() {
        Properties p = new Properties();
        loadInto(p, "config.properties", true);
        loadInto(p, "env/" + ENV + ".properties", true);
        return p;
    }

    private static void loadInto(Properties p, String resource, boolean required) {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                if (required) throw new IllegalStateException(resource + " not found on classpath");
                return;
            }
            p.load(in);   // later files overwrite earlier keys
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + resource, e);
        }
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

    public static int getInt(String key) { return Integer.parseInt(get(key)); }

    public static String env()       { return ENV; }
    public static String baseUrl()   { return get("baseUrl"); }
    public static String username()  { return get("auth.username"); }
    public static String password()  { return get("auth.password"); }
    public static int maxRetries()   { return getInt("retry.max"); }
}

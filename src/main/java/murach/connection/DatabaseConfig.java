package murach.connection;

public final class DatabaseConfig {
    private static final String DB_URL = "jdbc:postgresql://ep-weathered-night-aw23q3il-pooler.c-12.us-east-1.aws.neon.tech:5432/neondb?sslmode=require";
    private static final String DB_USER = "neondb_owner";
    private static final String DB_PASSWORD = "npg_uyFglJ1IZ5TK";

    private DatabaseConfig() {
    }

    public static String getDbUrl() {
        return DB_URL;
    }

    public static String getDbUser() {
        return DB_USER;
    }

    public static String getDbPassword() {
        return DB_PASSWORD;
    }
}

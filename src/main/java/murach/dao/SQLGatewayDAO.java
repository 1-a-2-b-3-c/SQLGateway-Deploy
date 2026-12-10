package murach.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.regex.Pattern;
import java.sql.Statement;

import murach.util.SQLUtil;

public final class SQLGatewayDAO {
    private static final Pattern USER_TABLE_SELECT = Pattern.compile(
            "^\\s*(SELECT\\s+\\*\\s+FROM\\s+)user(?=\\s|;|$)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern USER_TABLE_INSERT = Pattern.compile(
            "^\\s*(INSERT\\s+INTO\\s+)user(?=\\s|\\(|;|$)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern USER_TABLE_UPDATE = Pattern.compile(
            "^\\s*(UPDATE\\s+)user(?=\\s|;|$)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern USER_TABLE_DELETE = Pattern.compile(
            "^\\s*(DELETE\\s+FROM\\s+)user(?=\\s|;|$)",
            Pattern.CASE_INSENSITIVE);

    private static final String DB_URL = "jdbc:postgresql://ep-weathered-night-aw23q3il-pooler.c-12.us-east-1.aws.neon.tech:5432/neondb?sslmode=require";
    private static final String DB_USER = "neondb_owner";
    private static final String DB_PASSWORD = "npg_uyFglJ1IZ5TK";

    private SQLGatewayDAO() {
    }

    public static String rewriteUserTable(String sqlStatement) {
        String rewritten = USER_TABLE_SELECT.matcher(sqlStatement)
                .replaceFirst("$1public.\"user\"");
        rewritten = USER_TABLE_INSERT.matcher(rewritten)
                .replaceFirst("$1public.\"user\"");
        rewritten = USER_TABLE_UPDATE.matcher(rewritten)
                .replaceFirst("$1public.\"user\"");
        return USER_TABLE_DELETE.matcher(rewritten)
                .replaceFirst("$1public.\"user\"");
    }

    public static String executeSQL(String sqlStatement) {
        String sqlResult = "";
        try {
            Class.forName("org.postgresql.Driver");

            String dbURL = DB_URL;
            String username = DB_USER;
            String password = DB_PASSWORD;

            try (Connection connection = DriverManager.getConnection(dbURL, username, password);
                    Statement statement = connection.createStatement()) {
                sqlStatement = sqlStatement == null ? "" : sqlStatement.trim();
                String executableStatement = SQLGatewayDAO.rewriteUserTable(sqlStatement);

                if (executableStatement.length() >= 6) {
                    String sqlType = executableStatement.substring(0, 6);

                    if (sqlType.equalsIgnoreCase("select")) {
                        try (ResultSet resultSet = statement.executeQuery(executableStatement)) {
                            sqlResult = SQLUtil.getHtmlTable(resultSet);
                        }
                    } else {
                        int affectedRows = statement.executeUpdate(executableStatement);
                        if (affectedRows == 0) {
                            sqlResult = "<p>The statement executed successfully.</p>";
                        } else {
                            sqlResult = "<p>The statement executed successfully.<br>"
                                    + affectedRows + " row(s) affected.</p>";
                        }
                    }
                }
            }
        } catch (ClassNotFoundException e) {
            sqlResult = "<p>Error loading the database driver: <br>"
                    + e.getMessage() + "</p>";
        } catch (IllegalStateException e) {
            sqlResult = "<p>Database configuration error: <br>"
                    + e.getMessage() + "</p>";
        } catch (SQLException e) {
            sqlResult = "<p>Error executing the SQL statement: <br>"
                    + e.getMessage() + "</p>";
        }

        return sqlResult;
    }
}

package murach.sql;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.regex.Pattern;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import murach.connection.DatabaseConfig;
import murach.util.SQLUtil;

@WebServlet("/execute")
public class SqlGatewayServlet extends HttpServlet {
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

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String sqlStatement = request.getParameter("sqlStatement");
        String sqlResult = "";

        try {
            Class.forName("org.postgresql.Driver");

            String dbURL = DatabaseConfig.getDbUrl();
            String username = DatabaseConfig.getDbUser();
            String password = DatabaseConfig.getDbPassword();

            try (Connection connection = DriverManager.getConnection(dbURL, username, password);
                    Statement statement = connection.createStatement()) {
                sqlStatement = sqlStatement == null ? "" : sqlStatement.trim();
                String executableStatement = rewriteUserTable(sqlStatement);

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

        HttpSession session = request.getSession();
        session.setAttribute("sqlResult", sqlResult);
        session.setAttribute("sqlStatement", sqlStatement);

        String url = "/index.jsp";
        getServletContext().getRequestDispatcher(url).forward(request, response);
    }

    private static String rewriteUserTable(String sqlStatement) {
        String rewritten = USER_TABLE_SELECT.matcher(sqlStatement)
                .replaceFirst("$1public.\"user\"");
        rewritten = USER_TABLE_INSERT.matcher(rewritten)
                .replaceFirst("$1public.\"user\"");
        rewritten = USER_TABLE_UPDATE.matcher(rewritten)
                .replaceFirst("$1public.\"user\"");
        return USER_TABLE_DELETE.matcher(rewritten)
                .replaceFirst("$1public.\"user\"");
    }
}
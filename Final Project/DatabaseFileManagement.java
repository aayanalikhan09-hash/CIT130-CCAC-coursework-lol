import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseFileManagement {
    private static final String DB_URL = "jdbc:sqlite:file_organizer.db";

    public static List<Object[]> getAllRecords() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String querySQL = "SELECT id, object_type, hierarchy, name, path, file_type, file_data FROM project_objects";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(querySQL)) {

            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("object_type"),
                    rs.getInt("hierarchy"),
                    rs.getString("name"),
                    rs.getString("path"),
                    rs.getString("file_type"),
                    rs.getString("file_data")
                });
            }
        }
        return rows;
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver JAR not found on classpath.", e);
        }
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS project_objects (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                object_type TEXT NOT NULL,
                hierarchy INTEGER,
                name TEXT,
                path TEXT,
                file_type TEXT,
                file_data TEXT
            );
            """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
        } catch (SQLException e) {
            System.out.println("Database init error: " + e.getMessage());
        }
    }

    public static void clearTable(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM project_objects");
        }
    }

    public static void insertRecord(
            Connection conn,
            String objectType,
            int hierarchy,
            String name,
            String path,
            String fileType,
            String fileData) throws SQLException {

        String insertSQL = """
            INSERT INTO project_objects (object_type, hierarchy, name, path, file_type, file_data)
            VALUES (?, ?, ?, ?, ?, ?);
            """;

        try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
            pstmt.setString(1, objectType);
            pstmt.setInt(2, hierarchy);
            pstmt.setString(3, name);
            pstmt.setString(4, path);
            pstmt.setString(5, fileType);
            pstmt.setString(6, fileData);
            pstmt.executeUpdate();
        }
    }
}
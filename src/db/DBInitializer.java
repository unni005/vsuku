package db;
import java.sql.Connection;
import java.sql.Statement;

public class DBInitializer {
    public static void initialize() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Menu table
            String menuTable = """
                CREATE TABLE IF NOT EXISTS menu (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT,
                    price REAL
                );
            """;

            // Bills table
            String billsTable = """
                CREATE TABLE IF NOT EXISTS bills (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    total REAL,
                    date TEXT
                );
            """;

            // Users table
            String usersTable = """
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE,
                    password TEXT
                );
            """;

            stmt.execute(menuTable);
            stmt.execute(billsTable);
            stmt.execute(usersTable);

            // Insert a default user (if not exists)
            String defaultUser = """
                INSERT OR IGNORE INTO users (username, password)
                VALUES ('admin', 'admin123');
            """;

            stmt.execute(defaultUser);

            System.out.println("✅ Database initialized successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

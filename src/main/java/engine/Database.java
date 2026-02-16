package engine;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private final Connection connection;

    public Database(String file) throws Exception {
        connection = DriverManager.getConnection("jdbc:sqlite:" + file);
        initialize();
    }

    private void initialize() throws SQLException {
        String sql =
            "CREATE TABLE IF NOT EXISTS steps (" +
            "workflow_id TEXT NOT NULL, " +
            "step_key TEXT NOT NULL, " +
            "status TEXT NOT NULL, " +
            "output TEXT, " +
            "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP, " +
            "PRIMARY KEY (workflow_id, step_key)" +
            ");";

        connection.createStatement().execute(sql);
    }

    public synchronized Connection getConnection() {
        return connection;
    }
}

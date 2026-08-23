package ru.toxic_dev.network.common.sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static ru.toxic_dev.FrsMain.LOGGER;
import static ru.toxic_dev.FrsMain.DATABASE_CONNECTION_CONFIG;

public class SQLConnection {
    private static Connection connection;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            String url = DATABASE_CONNECTION_CONFIG.url;
            String user = DATABASE_CONNECTION_CONFIG.user;
            String password = DATABASE_CONNECTION_CONFIG.password;

            connection = DriverManager.getConnection(url, user, password);
            LOGGER.info("Connected to the SQL database!");
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                LOGGER.info("SQL database connection clossed.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

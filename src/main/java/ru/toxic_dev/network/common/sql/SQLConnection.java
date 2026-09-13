package ru.toxic_dev.network.common.sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static ru.toxic_dev.FrsMain.LOGGER;
import static ru.toxic_dev.FrsMain.DATABASE_CONNECTION_CONFIG;

public class SQLConnection {
    private static final ThreadLocal<Connection> threadLocalConnection = new ThreadLocal<>();

    public static Connection getConnection() throws SQLException {
        Connection connection = threadLocalConnection.get();
        if (connection == null || connection.isClosed()) {
            String url = DATABASE_CONNECTION_CONFIG.url;
            String user = DATABASE_CONNECTION_CONFIG.user;
            String password = DATABASE_CONNECTION_CONFIG.password;

            connection = DriverManager.getConnection(url, user, password);
            threadLocalConnection.set(connection);
            LOGGER.info("Thread [{}] opened SQL connection", Thread.currentThread().getName());
        }
        return connection;
    }

    public static void closeConnection() {
        Connection connection = threadLocalConnection.get();
        if (connection != null) {
            try {
                connection.close();
                threadLocalConnection.remove();
                LOGGER.info("Thread [{}] closed SQL connection", Thread.currentThread().getName());
            } catch (SQLException e) {
                LOGGER.error("Thread [{}] failed to close SQL connection: {}", Thread.currentThread().getName(), e.getMessage());
                e.printStackTrace();
            }
        }
    }
}

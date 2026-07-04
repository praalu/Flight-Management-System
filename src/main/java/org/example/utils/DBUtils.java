package org.example.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBUtils {
    private static Connection connection = null;

    public static Connection getConnection() {
        if (connection != null)
            return connection;

        try {
            Properties props = new Properties();
            props.load(new FileInputStream("src/main/resources/db.properties"));

            String url = props.getProperty("jdbc.url");
            String user = props.getProperty("jdbc.user");
            String password = props.getProperty("jdbc.password");

            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Connected successfully to database!");
        } catch (IOException | SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }
}


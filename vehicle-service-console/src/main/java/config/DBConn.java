package config;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConn {

    private static final String URL =
        "jdbc:mysql://localhost:3306/vehicle_service_db";
    private static final String USER = "root";
    private static final String PASSWORD = "branch";

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            System.out.println("DB Connection Failed");
            return null;
        }
    }
}

package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    public static Connection getConnection() {
        String server = "localhost";
        String port = "1433";
        String dbName = "HOUSY";
        String user = "huong";
        String pass = "2511";

        String url = String.format(
                "jdbc:sqlserver://%s:%s;databaseName=%s;encrypt=true;trustServerCertificate=true;loginTimeout=30;",
                server, port, dbName
        );

        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");

            Connection con = DriverManager.getConnection(url, user, pass);

            if (con != null) {
                System.out.println("KẾT NỐI DATABASE THÀNH CÔNG!");
                return con;
            }
        } catch (ClassNotFoundException e) {
            System.err.println("LỖI: Không tìm thấy Driver JDBC!");
        } catch (SQLException e) {
            System.err.println("LỖI SQL: " + e.getMessage());
        }
        return null;
    }

    public static void main(String[] args) {
        getConnection();
    }
}
import java.sql.*;

public class DBConnection {
    public static Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/dietdb"; // replace with your DB name
        String username = "root";
        String password = "Sa@123";
        return DriverManager.getConnection(url, username, password);
    }
}

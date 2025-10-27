import java.sql.Connection;
import java.sql.DriverManager;

public class TestJDBC {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/railway_db";
        String user = "root";          // your MySQL username
        String password = "Alwar@123"; // your MySQL password

        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // load driver
            Connection con = DriverManager.getConnection(url, user, password);
            System.out.println("✅ Connection successful!");
            con.close();
        } catch (Exception e) {
            System.out.println("❌ Connection failed: " + e.getMessage());
        }
    }
}

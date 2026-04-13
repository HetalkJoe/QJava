简介
1. java程序访问数据库的标准接口
2. JDBC接口是java标准库自带（java.sql），JDBC接口通过JDBC驱动来访问关系数据库，JDBC驱动由厂商提供
3. 代码上，JDBC接口就是提供了一组接口，而JDBC驱动就是实现了这些接口的类
4. 一个MySQL的JDBC驱动就是一个由java编写的jar包

查询
JDBC连接&查询
1. Connectivity相当于一个JDBC连接，即Java程序与数据库的连接（通常是TCP连接）
2. 创建一个Connectivity需要URL，用户名，密码等信息。一个URL是由数据库厂商定义的，如MySql：
jdbc:mysql://localhost:3306/learnjdbc?useSSL=false&characterEncoding=utf8
// 假设数据库运行在本机localhost，端口使用标准的3306，数据库名称是learnjdbc
3. MySql代码示例
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class JdbcExample {
    public static void main(String[] args) {
        // Database URL, username, and password
        String url = "jdbc:mysql://localhost:3306/testdb"; // Replace 'testdb' with your database name
        String username = "root"; // Replace with your database username
        String password = "password"; // Replace with your database password

        // JDBC connection
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            // Create a statement
            Statement statement = connection.createStatement();

            // Execute a query
            String query = "SELECT * FROM users"; // Replace 'users' with your table name
            ResultSet resultSet = statement.executeQuery(query);

            // Process the result set
            while (resultSet.next()) {
                int id = resultSet.getInt("id"); // Replace 'id' with your column name
                String name = resultSet.getString("name"); // Replace 'name' with your column name
                System.out.println("ID: " + id + ", Name: " + name);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

SQL注入
使用Java对数据库进行操作时，必须使用PreparedStatement，严禁任何通过参数拼字符串的代码！
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class JdbcPreparedStatementExample {
    public static void main(String[] args) {
        // Database URL, username, and password
        String url = "jdbc:mysql://localhost:3306/testdb"; // Replace 'testdb' with your database name
        String username = "root"; // Replace with your database username
        String password = "password"; // Replace with your database password

        // JDBC connection
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            // SQL query with placeholders
            String query = "SELECT * FROM users WHERE id = ?"; // Replace 'users' with your table name

            // Use PreparedStatement to prevent SQL injection
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setInt(1, 1); // Set the value for the first placeholder (id = 1)

                // Execute the query
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    // Process the result set
                    while (resultSet.next()) {
                        int id = resultSet.getInt("id"); // Replace 'id' with your column name
                        String name = resultSet.getString("name"); // Replace 'name' with your column name
                        System.out.println("ID: " + id + ", Name: " + name);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

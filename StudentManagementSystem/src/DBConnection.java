import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection.java
 * ------------------------------------------------------------
 * A small helper class whose only job is to open a JDBC
 * Connection to the MySQL "student_management" database.
 *
 * IMPORTANT: Update the USER and PASSWORD constants below to
 * match your own MySQL installation before running the project.
 * ------------------------------------------------------------
 */
public class DBConnection {

    // ---------- Database configuration ----------
    // Change "3306" if your MySQL server runs on a different port.
    private static final String URL =
            "jdbc:mysql://localhost:3306/student_management?useSSL=false&serverTimezone=UTC";

    private static final String USER = "root";              // <-- change if needed
    private static final String PASSWORD = "Rimsha@123"; // <-- change to your MySQL password

    /**
     * Opens and returns a new JDBC Connection to the database.
     * A NEW connection is returned every time this method is called;
     * the caller is responsible for closing it (ideally using
     * try-with-resources, as done throughout StudentDAO).
     *
     * @return an open java.sql.Connection
     * @throws SQLException if the connection could not be created
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Load the MySQL JDBC driver class.
            // (Not strictly required with modern JDBC 4+ drivers, but
            // kept here because it is commonly taught/expected in a
            // BCA-level DBMS/JDBC course and makes driver-loading explicit.)
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. "
                    + "Make sure mysql-connector-j-x.x.x.jar is added to the project.", e);
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
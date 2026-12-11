import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * StudentDAO.java  (DAO = Data Access Object)
 * ------------------------------------------------------------
 * This class contains ALL the JDBC code for the project. Every
 * database operation (Create, Read, Update, Delete) needed by the
 * GUI goes through one of the public methods below.
 *
 * Keeping every SQL statement in one class (instead of mixing SQL
 * into the GUI code) is a basic but important OOP/DBMS design
 * practice: it separates "how we talk to the database" from
 * "how the screen looks and behaves".
 *
 * Every method uses:
 *   - PreparedStatement  (prevents SQL injection, handles data types safely)
 *   - try-with-resources (Connection / PreparedStatement / ResultSet
 *                          are closed automatically, even if an error occurs)
 *   - SQLException        (declared so the calling GUI code can catch it
 *                          and show a friendly message box)
 * ------------------------------------------------------------
 */
public class StudentDAO {

    /**
     * Inserts a new student record into the database.
     *
     * @param student the Student object to save (id is ignored/auto-generated)
     * @return true if exactly one row was inserted
     */
    public boolean addStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (student_id, name, email, phone, course, semester, gender, dob) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, student.getStudentId());
            stmt.setString(2, student.getName());
            stmt.setString(3, student.getEmail());
            stmt.setString(4, student.getPhone());
            stmt.setString(5, student.getCourse());
            stmt.setInt(6, student.getSemester());
            stmt.setString(7, student.getGender());
            stmt.setString(8, student.getDob());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * Retrieves every student record from the database, ordered by
     * the internal id (i.e. the order they were added in).
     *
     * @return a List of Student objects (empty list if the table has no rows)
     */
    public List<Student> getAllStudents() throws SQLException {
        List<Student> studentList = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                studentList.add(mapRowToStudent(rs));
            }
        }
        return studentList;
    }

    /**
     * Searches for a single student by their exact Student ID.
     *
     * @param studentId the student ID to look for
     * @return the matching Student, or null if not found
     */
    public Student searchByStudentId(String studentId) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, studentId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToStudent(rs);
                }
            }
        }
        return null; // no matching student found
    }

    /**
     * Searches for students whose name contains the given text
     * (case-insensitive, partial match) — e.g. searching "sha" will
     * find "Aarav Sharma".
     *
     * @param name text to search for within student names
     * @return a List of matching Student objects (may be empty)
     */
    public List<Student> searchByName(String name) throws SQLException {
        List<Student> studentList = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE LOWER(name) LIKE ? ORDER BY id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + name.toLowerCase() + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    studentList.add(mapRowToStudent(rs));
                }
            }
        }
        return studentList;
    }

    /**
     * Updates every editable field of an existing student record,
     * matched by its (unique, non-editable) student_id.
     *
     * @param student a Student object containing the new values
     * @return true if exactly one row was updated
     */
    public boolean updateStudent(Student student) throws SQLException {
        String sql = "UPDATE students SET name = ?, email = ?, phone = ?, course = ?, "
                   + "semester = ?, gender = ?, dob = ? WHERE student_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, student.getName());
            stmt.setString(2, student.getEmail());
            stmt.setString(3, student.getPhone());
            stmt.setString(4, student.getCourse());
            stmt.setInt(5, student.getSemester());
            stmt.setString(6, student.getGender());
            stmt.setString(7, student.getDob());
            stmt.setString(8, student.getStudentId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * Deletes a student record identified by its Student ID.
     *
     * @param studentId the student ID of the record to delete
     * @return true if exactly one row was deleted
     */
    public boolean deleteStudent(String studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, studentId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * Checks whether a given Student ID already exists in the table.
     * Used by the GUI before inserting, to give a clear validation
     * message instead of relying only on the database's UNIQUE error.
     */
    public boolean studentIdExists(String studentId) throws SQLException {
        return searchByStudentId(studentId) != null;
    }

    /**
     * Small private helper that converts the CURRENT row of a
     * ResultSet into a Student object. Pulling this logic into one
     * place avoids repeating the same 8 lines in every method above.
     */
    private Student mapRowToStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("student_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("course"),
                rs.getInt("semester"),
                rs.getString("gender"),
                rs.getString("dob")
        );
    }
}
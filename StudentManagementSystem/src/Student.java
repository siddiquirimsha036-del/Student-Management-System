/**
 * Student.java
 * ------------------------------------------------------------
 * A simple JavaBean / POJO (Plain Old Java Object) that represents
 * one Student record.
 *
 * This class demonstrates basic OOP concepts:
 *  - Encapsulation (private fields + public getters/setters)
 *  - Constructors (default, partial, full)
 *  - toString() override for easy debugging/printing
 * ------------------------------------------------------------
 */
public class Student {

    // ---------- Private fields (Encapsulation) ----------
    private int id;            // internal auto-increment id from the database
    private String studentId;  // college roll number / student ID (e.g. BCA2024001)
    private String name;
    private String email;
    private String phone;
    private String course;
    private int semester;
    private String gender;
    private String dob;        // stored/displayed as text in "yyyy-MM-dd" format

    // ---------- Constructors ----------

    /** Empty constructor (needed by some frameworks / general convenience) */
    public Student() {
    }

    /**
     * Constructor used when creating a NEW student (before it has been
     * saved to the database, so there is no internal "id" yet).
     */
    public Student(String studentId, String name, String email, String phone,
                   String course, int semester, String gender, String dob) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.course = course;
        this.semester = semester;
        this.gender = gender;
        this.dob = dob;
    }

    /**
     * Full constructor used when READING a student record back from the
     * database (the internal auto-increment "id" is already known).
     */
    public Student(int id, String studentId, String name, String email, String phone,
                   String course, int semester, String gender, String dob) {
        this.id = id;
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.course = course;
        this.semester = semester;
        this.gender = gender;
        this.dob = dob;
    }

    // ---------- Getters and Setters ----------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", studentId='" + studentId + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", course='" + course + '\'' +
                ", semester=" + semester +
                ", gender='" + gender + '\'' +
                ", dob='" + dob + '\'' +
                '}';
    }
}
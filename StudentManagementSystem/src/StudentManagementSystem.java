import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * StudentManagementSystem.java
 * ------------------------------------------------------------
 * Main dashboard window. It is opened ONLY by LoginFrame after a
 * successful admin login (the constructor needs the logged-in
 * admin's username). Running this class's main() simply shows the
 * Admin Login screen, so the dashboard can never be opened directly.
 *
 * This class builds the Swing window and wires up every button
 * to the corresponding StudentDAO method. It does NOT contain any
 * SQL — all database work is delegated to StudentDAO, which keeps
 * this class focused only on the user interface.
 *
 * NOTE: Only the LOOK of the screen has been improved in this
 * version (colours, fonts, spacing, borders, hover effects).
 * All functionality, validation and DAO calls are unchanged.
 * ------------------------------------------------------------
 */
public class StudentManagementSystem extends JFrame {

    // ==========================================================
    // COLOUR & FONT THEME (kept in one place so it is easy to change)
    // ==========================================================
    private static final Color BG_MAIN      = new Color(240, 244, 248); // light grey-blue background
    private static final Color CARD_BG      = Color.WHITE;              // panels/cards
    private static final Color HEADER_BG    = new Color(25, 55, 109);   // dark navy blue header
    private static final Color HEADER_TEXT  = Color.WHITE;
    private static final Color LABEL_COLOR  = new Color(40, 50, 70);
    private static final Color BORDER_COLOR = new Color(200, 208, 220);
    private static final Color TABLE_HEAD   = new Color(25, 55, 109);
    private static final Color ROW_ALT      = new Color(238, 243, 250);  // alternate row colour
    private static final Color SELECT_BG    = new Color(180, 205, 240);

    // Button colours
    private static final Color GREEN  = new Color(39, 139, 87);   // Add
    private static final Color BLUE   = new Color(30, 110, 190);  // Update
    private static final Color RED    = new Color(190, 55, 55);   // Delete
    private static final Color ORANGE = new Color(214, 133, 30);  // Clear
    private static final Color GREY   = new Color(90, 98, 112);   // Exit
    private static final Color TEAL   = new Color(20, 130, 140);  // Search / Show All

    private static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 26);
    private static final Font FONT_SUB    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_LABEL  = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_FIELD  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TABLE  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_THEAD  = new Font("Segoe UI", Font.BOLD, 13);

    // ---------- DAO (handles all database access) ----------
    private final StudentDAO studentDAO = new StudentDAO();

    // ---------- Admin who logged in (set by LoginFrame) ----------
    private final String loggedInAdmin;

    // ---------- Form fields ----------
    private JTextField studentIdField;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JComboBox<String> courseCombo;
    private JComboBox<String> semesterCombo;
    private JComboBox<String> genderCombo;
    private JTextField dobField; // format: yyyy-MM-dd

    // ---------- Search ----------
    private JTextField searchField;
    private JComboBox<String> searchByCombo;

    // ---------- Table ----------
    private JTable studentTable;
    private DefaultTableModel tableModel;

    // Column names shown in the JTable (matches the project requirement)
    private static final String[] COLUMN_NAMES = {
            "Student ID", "Name", "Email", "Phone", "Course", "Semester", "Gender", "Date of Birth"
    };

    // Simple validation patterns
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[6-9]\\d{9}$"); // 10-digit Indian mobile number
    private static final Pattern DOB_PATTERN =
            Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$"); // yyyy-MM-dd

    /**
     * Constructor: builds the entire window layout.
     * Called only from LoginFrame after the admin's password has been verified.
     *
     * @param loggedInAdmin username of the admin who logged in
     */
    StudentManagementSystem(String loggedInAdmin) {
        if (loggedInAdmin == null || loggedInAdmin.trim().isEmpty()) {
            throw new IllegalStateException("The dashboard can only be opened after admin login.");
        }
        this.loggedInAdmin = loggedInAdmin;

        setTitle("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null); // center the window on screen
        setLayout(new BorderLayout(0, 0));

        getContentPane().setBackground(BG_MAIN);

        // Header banner at the very top
        add(buildHeaderPanel(), BorderLayout.NORTH);

        // Everything else sits inside one padded "body" panel
        JPanel body = new JPanel(new BorderLayout(12, 12));
        body.setBackground(BG_MAIN);
        body.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        body.add(buildFormPanel(), BorderLayout.NORTH);
        body.add(buildTablePanel(), BorderLayout.CENTER);
        body.add(buildButtonPanel(), BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);

        // Load existing records as soon as the window opens
        loadStudentsToTable();
    }

    // ==========================================================
    // UI BUILDING METHODS
    // ==========================================================

    /** Builds the coloured heading banner shown at the top of the window. */
    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // A simple left-to-right colour gradient for a modern look
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(
                        0, 0, HEADER_BG,
                        getWidth(), 0, new Color(45, 105, 170)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setPreferredSize(new Dimension(0, 90));
        header.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel textBox = new JPanel(new GridLayout(2, 1, 0, 4));
        textBox.setOpaque(false);

        JLabel title = new JLabel("Student Management System", SwingConstants.CENTER);
        title.setFont(FONT_TITLE);
        title.setForeground(HEADER_TEXT);

        JLabel subtitle = new JLabel(
                "Java Swing  |  JDBC  |  MySQL  —  Manage Student Records Easily",
                SwingConstants.CENTER);
        subtitle.setFont(FONT_SUB);
        subtitle.setForeground(new Color(215, 228, 245));

        textBox.add(title);
        textBox.add(subtitle);
        header.add(textBox);

        return header;
    }

    /** Builds the top panel containing the Add/Edit student form and the search bar. */
    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new BorderLayout(0, 10));
        outer.setBackground(BG_MAIN);

        // ---------- Card 1: Student Details form ----------
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(CARD_BG);
        formCard.setBorder(createCardBorder("Student Details"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        studentIdField = createTextField();
        nameField = createTextField();
        emailField = createTextField();
        phoneField = createTextField();
        courseCombo = createCombo(new String[]{"BCA", "BBA", "B.Com", "B.Sc Computer Science", "MCA"});
        semesterCombo = createCombo(new String[]{"1", "2", "3", "4", "5", "6"});
        genderCombo = createCombo(new String[]{"Male", "Female", "Other"});
        dobField = createTextField();
        dobField.setToolTipText("Format: yyyy-MM-dd, e.g. 2004-05-12");

        // ---- Row 0 ----
        addFormPair(formCard, gbc, 0, 0, "Student ID:", studentIdField);
        addFormPair(formCard, gbc, 2, 0, "Name:", nameField);
        addFormPair(formCard, gbc, 4, 0, "Email:", emailField);
        addFormPair(formCard, gbc, 6, 0, "Phone:", phoneField);

        // ---- Row 1 ----
        addFormPair(formCard, gbc, 0, 1, "Course:", courseCombo);
        addFormPair(formCard, gbc, 2, 1, "Semester:", semesterCombo);
        addFormPair(formCard, gbc, 4, 1, "Gender:", genderCombo);
        addFormPair(formCard, gbc, 6, 1, "DOB (yyyy-MM-dd):", dobField);

        // ---------- Card 2: Search bar ----------
        JPanel searchCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchCard.setBackground(new Color(232, 241, 252)); // light blue so it stands out
        searchCard.setBorder(createCardBorder("Search Student"));

        searchByCombo = createCombo(new String[]{"Student ID", "Name"});
        searchField = createTextField();
        searchField.setColumns(22);

        JButton searchBtn = createButton("Search", TEAL);
        JButton showAllBtn = createButton("Show All", BLUE);

        searchBtn.addActionListener(this::onSearch);
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            loadStudentsToTable();
        });

        searchCard.add(createLabel("Search by:"));
        searchCard.add(searchByCombo);
        searchCard.add(createLabel("Keyword:"));
        searchCard.add(searchField);
        searchCard.add(searchBtn);
        searchCard.add(showAllBtn);

        outer.add(formCard, BorderLayout.CENTER);
        outer.add(searchCard, BorderLayout.SOUTH);
        return outer;
    }

    /**
     * Small helper that places one "Label + Input" pair inside the
     * GridBagLayout form, so that everything stays neatly aligned.
     */
    private void addFormPair(JPanel panel, GridBagConstraints gbc,
                             int col, int row, String labelText, JComponent field) {
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(createLabel(labelText), gbc);

        gbc.gridx = col + 1;
        gbc.gridy = row;
        gbc.weightx = 1;
        field.setPreferredSize(new Dimension(170, 30));
        panel.add(field, gbc);
    }

    /** Builds the center panel containing the JTable of all students. */
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(createCardBorder("Student Records"));

        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // records are edited through the form, not directly in the table
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(30);
        studentTable.setFont(FONT_TABLE);
        studentTable.setForeground(new Color(35, 40, 55));
        studentTable.setGridColor(new Color(220, 226, 236));
        studentTable.setShowGrid(true);
        studentTable.setIntercellSpacing(new Dimension(0, 1));
        studentTable.setSelectionBackground(SELECT_BG);
        studentTable.setSelectionForeground(Color.BLACK);
        studentTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        studentTable.setAutoCreateRowSorter(true);

        // ---- Table header styling ----
        JTableHeader header = studentTable.getTableHeader();
        header.setFont(FONT_THEAD);
        header.setBackground(TABLE_HEAD);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);
        // Some look-and-feels ignore setBackground on the header, so we also
        // set a simple renderer to be sure the colour is applied.
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                label.setOpaque(true);
                label.setBackground(TABLE_HEAD);
                label.setForeground(Color.WHITE);
                label.setFont(FONT_THEAD);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
                return label;
            }
        });

        // ---- Zebra striping (alternate row colours) for easy reading ----
        DefaultTableCellRenderer rowRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        };
        for (int i = 0; i < studentTable.getColumnCount(); i++) {
            studentTable.getColumnModel().getColumn(i).setCellRenderer(rowRenderer);
        }

        // When a row is clicked, copy its values into the form fields above
        // so the user can Update or Delete that student easily.
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelectedRow();
            }
        });

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        scrollPane.getViewport().setBackground(Color.WHITE);

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    /** Builds the bottom panel containing the action buttons. */
    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 12));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));

        JButton addBtn    = createButton("Add Student", GREEN);
        JButton updateBtn = createButton("Update Student", BLUE);
        JButton deleteBtn = createButton("Delete Student", RED);
        JButton clearBtn  = createButton("Clear Form", ORANGE);
        JButton exitBtn   = createButton("Exit", GREY);
        JButton logoutBtn = createButton("Logout", TEAL);

        addBtn.addActionListener(this::onAddStudent);
        updateBtn.addActionListener(this::onUpdateStudent);
        deleteBtn.addActionListener(this::onDeleteStudent);
        clearBtn.addActionListener(e -> clearForm());
        exitBtn.addActionListener(this::onExit);
        logoutBtn.addActionListener(e -> onLogout());

        panel.add(addBtn);
        panel.add(updateBtn);
        panel.add(deleteBtn);
        panel.add(clearBtn);
        panel.add(exitBtn);
        panel.add(logoutBtn);

        return panel;
    }

    // ==========================================================
    // SMALL UI HELPER METHODS (styling only)
    // ==========================================================

    /** Creates a titled border in the project's colour theme. */
    private Border createCardBorder(String title) {
        Border line = BorderFactory.createLineBorder(BORDER_COLOR);
        javax.swing.border.TitledBorder titled = BorderFactory.createTitledBorder(line, "  " + title + "  ");
        titled.setTitleFont(new Font("Segoe UI", Font.BOLD, 14));
        titled.setTitleColor(HEADER_BG);
        return BorderFactory.createCompoundBorder(
                titled,
                BorderFactory.createEmptyBorder(6, 10, 10, 10));
    }

    /** Creates a styled form label. */
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(LABEL_COLOR);
        return label;
    }

    /** Creates a text field with a clean border and inner padding. */
    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(FONT_FIELD);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        field.setBackground(Color.WHITE);
        return field;
    }

    /** Creates a styled combo box. */
    private JComboBox<String> createCombo(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(FONT_FIELD);
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(150, 30));
        return combo;
    }

    /**
     * Creates a coloured, flat button with a simple mouse-hover effect.
     * On hover the background becomes slightly darker; on exit it goes back.
     */
    private JButton createButton(String text, final Color baseColor) {
        final JButton button = new JButton(text);
        button.setFont(FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setBackground(baseColor);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false); // needed so our colour shows in every look-and-feel
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(baseColor.darker(), 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        final Color hoverColor = baseColor.darker();

        // Simple hover effect using a MouseListener
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }
        });

        return button;
    }

    // ==========================================================
    // BUTTON ACTION HANDLERS  (unchanged logic)
    // ==========================================================

    /** Handles the "Add Student" button: validates input, then inserts a new row. */
    private void onAddStudent(ActionEvent e) {
        Student student = readStudentFromForm();
        if (student == null) return; // validation failed; message already shown

        try {
            if (studentDAO.studentIdExists(student.getStudentId())) {
                showError("A student with this Student ID already exists.");
                return;
            }

            boolean success = studentDAO.addStudent(student);
            if (success) {
                showInfo("Student added successfully.");
                clearForm();
                loadStudentsToTable();
            } else {
                showError("Could not add the student. Please try again.");
            }
        } catch (SQLException ex) {
            showError("Database error while adding student:\n" + ex.getMessage());
        }
    }

    /** Handles the "Update Student" button: updates the currently selected student. */
    private void onUpdateStudent(ActionEvent e) {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a student from the table to update.");
            return;
        }

        Student student = readStudentFromForm();
        if (student == null) return; // validation failed

        try {
            boolean success = studentDAO.updateStudent(student);
            if (success) {
                showInfo("Student updated successfully.");
                clearForm();
                loadStudentsToTable();
            } else {
                showError("Update failed. The student ID may no longer exist.");
            }
        } catch (SQLException ex) {
            showError("Database error while updating student:\n" + ex.getMessage());
        }
    }

    /** Handles the "Delete Student" button: asks for confirmation, then deletes. */
    private void onDeleteStudent(ActionEvent e) {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a student from the table to delete.");
            return;
        }

        int modelRow = studentTable.convertRowIndexToModel(selectedRow);
        String studentId = (String) tableModel.getValueAt(modelRow, 0);
        String name = (String) tableModel.getValueAt(modelRow, 1);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete " + name + " (" + studentId + ")?\nThis cannot be undone.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return; // user cancelled
        }

        try {
            boolean success = studentDAO.deleteStudent(studentId);
            if (success) {
                showInfo("Student deleted successfully.");
                clearForm();
                loadStudentsToTable();
            } else {
                showError("Delete failed. The student may have already been removed.");
            }
        } catch (SQLException ex) {
            showError("Database error while deleting student:\n" + ex.getMessage());
        }
    }

    /** Handles the Search button: searches by Student ID or Name depending on the combo box. */
    private void onSearch(ActionEvent e) {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            showError("Please enter a value to search for.");
            return;
        }

        String searchBy = (String) searchByCombo.getSelectedItem();

        try {
            tableModel.setRowCount(0); // clear the table first

            if ("Student ID".equals(searchBy)) {
                Student found = studentDAO.searchByStudentId(keyword);
                if (found != null) {
                    addStudentRow(found);
                } else {
                    showInfo("No student found with Student ID: " + keyword);
                }
            } else { // Search by Name
                List<Student> results = studentDAO.searchByName(keyword);
                if (results.isEmpty()) {
                    showInfo("No student found with name containing: " + keyword);
                } else {
                    for (Student s : results) {
                        addStudentRow(s);
                    }
                }
            }
        } catch (SQLException ex) {
            showError("Database error while searching:\n" + ex.getMessage());
        }
    }

    /** Handles the Exit button: confirms, then closes the application safely. */
    private void onExit(ActionEvent e) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    /** Handles Logout: returns to the Admin Login screen after confirmation. */
    private void onLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    // ==========================================================
    // HELPER METHODS  (unchanged logic)
    // ==========================================================

    /**
     * Reads and validates all form fields, showing an error dialog and
     * returning null if anything is invalid. Otherwise returns a
     * populated Student object ready to be saved/updated.
     */
    private Student readStudentFromForm() {
        String studentId = studentIdField.getText().trim();
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String course = (String) courseCombo.getSelectedItem();
        String semesterText = (String) semesterCombo.getSelectedItem();
        String gender = (String) genderCombo.getSelectedItem();
        String dob = dobField.getText().trim();

        if (studentId.isEmpty()) {
            showError("Student ID is required.");
            return null;
        }
        if (name.isEmpty() || name.length() < 3) {
            showError("Name is required and must be at least 3 characters.");
            return null;
        }
        if (email.isEmpty() || !EMAIL_PATTERN.matcher(email).matches()) {
            showError("Please enter a valid email address.");
            return null;
        }
        if (phone.isEmpty() || !PHONE_PATTERN.matcher(phone).matches()) {
            showError("Please enter a valid 10-digit phone number.");
            return null;
        }
        if (dob.isEmpty() || !DOB_PATTERN.matcher(dob).matches()) {
            showError("Please enter Date of Birth in yyyy-MM-dd format (e.g. 2004-05-12).");
            return null;
        }

        int semester = Integer.parseInt(semesterText);

        return new Student(studentId, name, email, phone, course, semester, gender, dob);
    }

    /** Clears every field on the form and removes the current table selection. */
    private void clearForm() {
        studentIdField.setText("");
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        dobField.setText("");
        courseCombo.setSelectedIndex(0);
        semesterCombo.setSelectedIndex(0);
        genderCombo.setSelectedIndex(0);
        studentIdField.setEditable(true);
        studentIdField.setBackground(Color.WHITE);
        studentTable.clearSelection();
    }

    /** Loads (or reloads) every student record from the database into the JTable. */
    private void loadStudentsToTable() {
        try {
            tableModel.setRowCount(0); // remove all existing rows first
            List<Student> students = studentDAO.getAllStudents();
            for (Student s : students) {
                addStudentRow(s);
            }
        } catch (SQLException ex) {
            showError("Could not load students from the database:\n" + ex.getMessage()
                    + "\n\nPlease check that MySQL is running and the connection settings "
                    + "in DBConnection.java are correct.");
        }
    }

    /** Appends one Student as a new row at the bottom of the JTable. */
    private void addStudentRow(Student s) {
        tableModel.addRow(new Object[]{
                s.getStudentId(), s.getName(), s.getEmail(), s.getPhone(),
                s.getCourse(), String.valueOf(s.getSemester()), s.getGender(), s.getDob()
        });
    }

    /**
     * Copies the values of the currently selected table row into the
     * form fields above, so the user can review/edit them before
     * clicking "Update Student" or "Delete Student".
     */
    private void populateFormFromSelectedRow() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) return;

        int modelRow = studentTable.convertRowIndexToModel(selectedRow);

        studentIdField.setText((String) tableModel.getValueAt(modelRow, 0));
        nameField.setText((String) tableModel.getValueAt(modelRow, 1));
        emailField.setText((String) tableModel.getValueAt(modelRow, 2));
        phoneField.setText((String) tableModel.getValueAt(modelRow, 3));
        courseCombo.setSelectedItem(tableModel.getValueAt(modelRow, 4));
        semesterCombo.setSelectedItem(tableModel.getValueAt(modelRow, 5));
        genderCombo.setSelectedItem(tableModel.getValueAt(modelRow, 6));
        dobField.setText((String) tableModel.getValueAt(modelRow, 7));

        // Student ID is the unique key used for update/delete, so lock it
        // while a row is selected to avoid accidentally changing it.
        studentIdField.setEditable(false);
        // Grey background gives a visual hint that this field is locked.
        studentIdField.setBackground(new Color(238, 238, 238));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // ==========================================================
    // MAIN METHOD (application entry point)
    // ==========================================================

    /**
     * Kept so that running this file still works, but it never opens the
     * dashboard directly: it always starts with the Admin Login screen.
     */
    public static void main(String[] args) {
        LoginFrame.main(args);
    }
}
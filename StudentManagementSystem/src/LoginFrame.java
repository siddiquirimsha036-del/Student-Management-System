import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.sql.SQLException;
import java.util.Arrays;

/**
 * LoginFrame.java  (REDESIGNED UI - login logic is unchanged)
 * ------------------------------------------------------------
 * The login window. This is the FIRST screen the user sees.
 * The Student Management dashboard opens only after the admin
 * enters a correct username and password.
 *
 * HOW THIS FILE IS ORGANISED
 *  1. Colours and fonts           (the design theme)
 *  2. LoginFrame                  (window, login logic - same as before)
 *  3. Small custom components     (nested classes at the bottom)
 *       BackgroundPanel  - gradient background with decorative shapes
 *       CardPanel        - white rounded card with soft shadow
 *       LogoBadge        - graduation-cap logo
 *       InputField       - rounded text box with an icon
 *       EyeButton        - show / hide password button
 *       StyledButton     - gradient Login button and outlined Exit button
 *       SectionDivider   - the "ADMIN LOGIN" heading with lines
 *
 * Everything is drawn with Java2D (Graphics2D) inside paintComponent(),
 * so NO image files or extra libraries are needed.
 * ------------------------------------------------------------
 */
public class LoginFrame extends JFrame {

    // ==========================================================
    // 1. DESIGN THEME (colours, sizes)
    // ==========================================================
    private static final Color BLUE    = new Color(0x3B82F6);
    private static final Color INDIGO  = new Color(0x4F46E5);
    private static final Color PURPLE  = new Color(0x8B5CF6);
    private static final Color DARK    = new Color(0x1E1B4B); // headings
    private static final Color MUTED   = new Color(0x6B7280); // subtitle / footer
    private static final Color LABEL   = new Color(0x374151); // field labels
    private static final Color BORDER  = new Color(0xD9DDF0); // input border
    private static final Color FIELD_BG = new Color(0xF7F8FF);
    private static final Color ICON_IDLE = new Color(0x8A90B5);
    private static final Color DANGER  = new Color(0xE11D48); // Exit hover colour

    private static final int CONTENT_WIDTH = 372; // width of fields and buttons

    // ==========================================================
    // 2. LOGIN LOGIC FIELDS (same as before)
    // ==========================================================
    private static final int MAX_ATTEMPTS = 5; // wrong tries allowed before the app closes

    private final AdminDAO adminDAO = new AdminDAO();
    private int failedAttempts = 0;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private StyledButton loginBtn;
    private StyledButton exitBtn;

    public LoginFrame() {
        setTitle("Student Management System - Admin Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(createWindowIcon());

        // Window size adapts to small screens and can be resized by the user
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int width = Math.min(980, screen.width - 40);
        int height = Math.min(780, screen.height - 20);
        setSize(width, height);
        setMinimumSize(new Dimension(Math.min(560, width), Math.min(700, height)));
        setResizable(true);
        setLocationRelativeTo(null); // centre on screen

        // Background panel fills the window; the card is centred inside it
        BackgroundPanel background = new BackgroundPanel();
        background.setLayout(new GridBagLayout()); // GridBagLayout centres its single child
        background.add(buildCard());
        setContentPane(background);

        // Pressing the Enter key will click the Login button
        getRootPane().setDefaultButton(loginBtn);

        // Put the cursor in the username box when the window opens
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                usernameField.requestFocusInWindow();
            }
        });

        prepareDefaultAdmin();
    }

    // ==========================================================
    // UI BUILDING
    // ==========================================================

    /** Builds the white login card with logo, heading, fields, buttons and footer. */
    private JPanel buildCard() {
        CardPanel card = new CardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(CardPanel.SHADOW + 24, CardPanel.SHADOW + 36,
                CardPanel.SHADOW + 18, CardPanel.SHADOW + 36));

        // ---- Logo, heading, subtitle ----
        LogoBadge logo = new LogoBadge();
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel heading = new JLabel("Student Management System", SwingConstants.CENTER);
        heading.setFont(font(Font.BOLD, 24f));
        heading.setForeground(DARK);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Welcome Back! Please login to continue.", SwingConstants.CENTER);
        subtitle.setFont(font(Font.PLAIN, 14f));
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ---- "ADMIN LOGIN" section ----
        SectionDivider adminLogin = new SectionDivider("ADMIN LOGIN");
        adminLogin.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ---- Input fields ----
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        final char defaultEchoChar = passwordField.getEchoChar(); // the "dot" character

        InputField usernameBox = new InputField(usernameField, IconKind.USER, null);

        EyeButton eyeBtn = new EyeButton();
        InputField passwordBox = new InputField(passwordField, IconKind.LOCK, eyeBtn);

        // Show / Hide password
        eyeBtn.addActionListener(e -> {
            boolean show = !eyeBtn.isRevealed();
            eyeBtn.setRevealed(show);
            passwordField.setEchoChar(show ? (char) 0 : defaultEchoChar);
        });

        JPanel usernameGroup = fieldGroup("Username", usernameBox);
        JPanel passwordGroup = fieldGroup("Password", passwordBox);

        // ---- Buttons ----
        loginBtn = new StyledButton("LOGIN", true);
        loginBtn.setPreferredSize(new Dimension(CONTENT_WIDTH, 56));
        loginBtn.setMaximumSize(new Dimension(CONTENT_WIDTH, 56));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(this::onLogin);

        exitBtn = new StyledButton("EXIT", false);
        exitBtn.setPreferredSize(new Dimension(CONTENT_WIDTH, 48));
        exitBtn.setMaximumSize(new Dimension(CONTENT_WIDTH, 48));
        exitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitBtn.addActionListener(e -> System.exit(0));

        // ---- Footer ----
        SectionDivider hairline = new SectionDivider("");
        hairline.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel footer = new JLabel("Secure Admin Access | Student Management System", SwingConstants.CENTER);
        footer.setFont(font(Font.PLAIN, 11.5f));
        footer.setForeground(MUTED);
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ---- Put everything in the card, top to bottom ----
        card.add(logo);
        card.add(Box.createVerticalStrut(10));
        card.add(heading);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(22));
        card.add(adminLogin);
        card.add(Box.createVerticalStrut(16));
        card.add(usernameGroup);
        card.add(Box.createVerticalStrut(10));
        card.add(passwordGroup);
        card.add(Box.createVerticalStrut(18));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(8));
        card.add(exitBtn);
        card.add(Box.createVerticalStrut(18));
        card.add(hairline);
        card.add(Box.createVerticalStrut(10));
        card.add(footer);

        return card;
    }

    /** A small label placed above an input box. */
    private JPanel fieldGroup(String labelText, JComponent input) {
        JPanel group = new JPanel(new BorderLayout(0, 6));
        group.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(font(Font.BOLD, 12.5f));
        label.setForeground(LABEL);

        group.add(label, BorderLayout.NORTH);
        group.add(input, BorderLayout.CENTER);

        Dimension size = new Dimension(CONTENT_WIDTH, 78);
        group.setPreferredSize(size);
        group.setMaximumSize(size);
        group.setAlignmentX(Component.CENTER_ALIGNMENT);
        return group;
    }

    /** Draws the logo into a small image so it can also be used as the window/taskbar icon. */
    private Image createWindowIcon() {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        LogoBadge.paintLogo(g2, 64);
        g2.dispose();
        return image;
    }

    // ==========================================================
    // LOGIC  (unchanged from the previous version)
    // ==========================================================

    /**
     * Runs the first-time setup (creates the default admin if the admin
     * table is empty). If the database cannot be reached, a clear message
     * is shown so the problem can be fixed.
     */
    private void prepareDefaultAdmin() {
        try {
            adminDAO.createDefaultAdminIfMissing();
        } catch (SQLException ex) {
            showError("Could not connect to the database.\n\n" + ex.getMessage()
                    + "\n\nPlease check that:\n"
                    + "  - MySQL is running\n"
                    + "  - the user/password in DBConnection.java are correct\n"
                    + "  - you ran student_management.sql (it creates the admin table)");
        }
    }

    /** Handles the Login button. */
    private void onLogin(ActionEvent e) {
        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        if (username.isEmpty() || password.length == 0) {
            showError("Please enter both username and password.");
            Arrays.fill(password, ' ');
            return;
        }

        try {
            boolean valid = adminDAO.authenticate(username, password);

            if (valid) {
                // Open the dashboard first, then close the login window
                StudentManagementSystem dashboard = new StudentManagementSystem(username);
                dashboard.setVisible(true);
                dispose(); // close the login window
            } else {
                failedAttempts++;
                passwordField.setText("");

                if (failedAttempts >= MAX_ATTEMPTS) {
                    JOptionPane.showMessageDialog(this,
                            "Too many failed attempts. The application will now close.",
                            "Login Blocked", JOptionPane.ERROR_MESSAGE);
                    System.exit(0);
                }

                // Same message for "wrong username" and "wrong password" (safer)
                showError("Invalid username or password.\nAttempts left: "
                        + (MAX_ATTEMPTS - failedAttempts));
            }
        } catch (SQLException ex) {
            showError("Database error during login:\n" + ex.getMessage()
                    + "\n\nCheck that MySQL is running and DBConnection.java settings are correct.");
        } finally {
            Arrays.fill(password, ' '); // wipe the password from memory
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Login Error", JOptionPane.ERROR_MESSAGE);
    }

    // ==========================================================
    // 3. SMALL HELPERS
    // ==========================================================

    /** Creates a font. "Segoe UI" is used on Windows; Java falls back to a default font elsewhere. */
    private static Font font(int style, float size) {
        return new Font("Segoe UI", style, 14).deriveFont(style, size);
    }

    /** Turns on smooth edges for shapes and text. */
    private static void smooth(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    /** Same colour with a different transparency (0 = invisible, 255 = solid). */
    private static Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    /** Mixes two colours. t = 0 gives c1, t = 1 gives c2. */
    private static Color mix(Color c1, Color c2, float t) {
        int r = Math.round(c1.getRed() + (c2.getRed() - c1.getRed()) * t);
        int g = Math.round(c1.getGreen() + (c2.getGreen() - c1.getGreen()) * t);
        int b = Math.round(c1.getBlue() + (c2.getBlue() - c1.getBlue()) * t);
        return new Color(r, g, b);
    }

    // ==========================================================
    // 4. CUSTOM COMPONENTS
    // ==========================================================

    /** Light background with soft blue / purple / indigo decorative shapes. */
    private static class BackgroundPanel extends JPanel {

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            smooth(g2);
            int w = getWidth();
            int h = getHeight();

            // Clean light gradient base
            g2.setPaint(new GradientPaint(0, 0, new Color(0xF4F7FF), w, h, new Color(0xEEEAFF)));
            g2.fillRect(0, 0, w, h);

            double big = Math.max(w, h);

            // Large soft circles in the corners
            blob(g2, -big * 0.12, -big * 0.15, big * 0.46, BLUE, INDIGO, 95);
            blob(g2, w - big * 0.30, h - big * 0.34, big * 0.52, PURPLE, BLUE, 85);
            blob(g2, w - big * 0.15, -big * 0.10, big * 0.24, INDIGO, PURPLE, 75);
            blob(g2, -big * 0.05, h - big * 0.20, big * 0.22, BLUE, PURPLE, 65);

            // A rotated rounded square
            Graphics2D rotated = (Graphics2D) g2.create();
            rotated.rotate(Math.toRadians(24), w * 0.88, h * 0.40);
            rotated.setPaint(new GradientPaint((float) (w * 0.84), (float) (h * 0.34), withAlpha(PURPLE, 55),
                    (float) (w * 0.94), (float) (h * 0.48), withAlpha(BLUE, 30)));
            rotated.fill(new RoundRectangle2D.Double(w * 0.84, h * 0.34, big * 0.09, big * 0.09, 26, 26));
            rotated.dispose();

            // Thin outlined rings
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(withAlpha(INDIGO, 45));
            g2.draw(new Ellipse2D.Double(w * 0.10, h * 0.62, big * 0.11, big * 0.11));
            g2.setColor(withAlpha(PURPLE, 40));
            g2.draw(new Ellipse2D.Double(w * 0.80, h * 0.12, big * 0.07, big * 0.07));

            // Small dot grid (left side)
            g2.setColor(withAlpha(INDIGO, 45));
            for (int row = 0; row < 4; row++) {
                for (int col = 0; col < 5; col++) {
                    g2.fill(new Ellipse2D.Double(w * 0.06 + col * 16, h * 0.22 + row * 16, 4, 4));
                }
            }
            g2.dispose();
        }

        private void blob(Graphics2D g2, double x, double y, double size, Color c1, Color c2, int alpha) {
            g2.setPaint(new GradientPaint((float) x, (float) y, withAlpha(c1, alpha),
                    (float) (x + size), (float) (y + size), withAlpha(c2, alpha / 2)));
            g2.fill(new Ellipse2D.Double(x, y, size, size));
        }
    }

    /** White rounded card with a soft shadow and a thin gradient strip on top. */
    private static class CardPanel extends JPanel {
        static final int SHADOW = 28; // space around the card reserved for the shadow
        static final int SHIFT = 8;   // shadow sits slightly lower than the card
        static final int ARC = 32;    // corner roundness

        CardPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            smooth(g2);
            int w = getWidth();
            int h = getHeight();

            // Soft shadow: many faint rounded rectangles, each slightly smaller than the last
            for (int i = SHIFT; i <= SHADOW; i++) {
                g2.setColor(new Color(45, 40, 130, 3));
                g2.fill(new RoundRectangle2D.Double(i, i + SHIFT, w - 2 * i, h - 2 * i, ARC + (SHADOW - i), ARC + (SHADOW - i)));
            }

            RoundRectangle2D card = new RoundRectangle2D.Double(SHADOW, SHADOW, w - 2 * SHADOW, h - 2 * SHADOW, ARC, ARC);

            // White card
            g2.setColor(Color.WHITE);
            g2.fill(card);

            // Gradient strip at the top edge, clipped to the rounded corners
            Graphics2D strip = (Graphics2D) g2.create();
            strip.setClip(card);
            strip.setPaint(new LinearGradientPaint(SHADOW, 0, w - SHADOW, 0,
                    new float[]{0f, 0.5f, 1f}, new Color[]{BLUE, INDIGO, PURPLE}));
            strip.fillRect(SHADOW, SHADOW, w - 2 * SHADOW, 6);
            strip.dispose();

            // Hairline border
            g2.setColor(new Color(0xE6E8F5));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(card);
            g2.dispose();
        }
    }

    /** The logo: a gradient rounded square with a white graduation cap. */
    private static class LogoBadge extends JComponent {

        LogoBadge() {
            Dimension size = new Dimension(84, 84);
            setPreferredSize(size);
            setMinimumSize(size);
            setMaximumSize(size);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            paintLogo(g2, Math.min(getWidth(), getHeight()));
            g2.dispose();
        }

        /** Draws the logo into a square of the given size (also used for the window icon). */
        static void paintLogo(Graphics2D g2, int size) {
            smooth(g2);
            double badge = size * 0.80;
            double offset = (size - badge) / 2.0;

            // Soft glow under the badge
            for (int i = 6; i >= 1; i--) {
                g2.setColor(withAlpha(INDIGO, 9));
                g2.fill(new RoundRectangle2D.Double(offset - i, offset - i + 4, badge + 2 * i, badge + 2 * i, 26 + i, 26 + i));
            }

            // Gradient badge
            RoundRectangle2D shape = new RoundRectangle2D.Double(offset, offset, badge, badge, badge * 0.30, badge * 0.30);
            g2.setPaint(new LinearGradientPaint((float) offset, (float) offset,
                    (float) (offset + badge), (float) (offset + badge),
                    new float[]{0f, 0.55f, 1f}, new Color[]{BLUE, INDIGO, PURPLE}));
            g2.fill(shape);

            // Light gloss on the upper half
            Graphics2D gloss = (Graphics2D) g2.create();
            gloss.setClip(shape);
            gloss.setPaint(new GradientPaint(0, (float) offset, new Color(255, 255, 255, 70),
                    0, (float) (offset + badge * 0.55), new Color(255, 255, 255, 0)));
            gloss.fillRect((int) offset, (int) offset, (int) badge + 1, (int) (badge * 0.55));
            gloss.dispose();

            // Graduation cap (drawn around the centre, scaled to the badge size)
            Graphics2D cap = (Graphics2D) g2.create();
            cap.translate(size / 2.0, size / 2.0 + badge * 0.02);
            double scale = badge / 68.0;
            cap.scale(scale, scale);
            cap.setColor(Color.WHITE);

            Path2D bowl = new Path2D.Double(); // the round part under the flat top
            bowl.moveTo(-14, -2);
            bowl.lineTo(-14, 9);
            bowl.quadTo(0, 19, 14, 9);
            bowl.lineTo(14, -2);
            bowl.closePath();
            cap.setColor(new Color(255, 255, 255, 225));
            cap.fill(bowl);

            Path2D top = new Path2D.Double(); // flat diamond-shaped board
            top.moveTo(0, -19);
            top.lineTo(27, -8);
            top.lineTo(0, 3);
            top.lineTo(-27, -8);
            top.closePath();
            cap.setColor(Color.WHITE);
            cap.fill(top);

            cap.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); // tassel
            cap.drawLine(23, -7, 23, 8);
            cap.fill(new Ellipse2D.Double(20.4, 8.5, 5.2, 5.2));
            cap.dispose();
        }
    }

    /** Which small icon to draw inside an input box. */
    private enum IconKind { USER, LOCK }

    /** Draws the user / lock icon. Turns indigo while its text box is focused. */
    private static class IconBadge extends JComponent {
        private final IconKind kind;
        private boolean active = false;

        IconBadge(IconKind kind) {
            this.kind = kind;
            setPreferredSize(new Dimension(34, 24));
        }

        void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            smooth(g2);
            double cx = getWidth() / 2.0;
            double cy = getHeight() / 2.0;
            g2.setColor(active ? INDIGO : ICON_IDLE);
            g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            if (kind == IconKind.USER) {
                g2.draw(new Ellipse2D.Double(cx - 4.5, cy - 8, 9, 9));                         // head
                g2.draw(new Arc2D.Double(cx - 8.5, cy + 3, 17, 15, 0, 180, Arc2D.OPEN));      // shoulders
            } else {
                g2.draw(new RoundRectangle2D.Double(cx - 7, cy - 1, 14, 10, 4, 4));           // lock body
                g2.draw(new Arc2D.Double(cx - 4.5, cy - 9, 9, 12, 0, 180, Arc2D.OPEN));       // shackle
                g2.fill(new Ellipse2D.Double(cx - 1.5, cy + 2.5, 3, 3));                       // keyhole
            }
            g2.dispose();
        }
    }

    /** Show / Hide password button (an eye; crossed out while the password is visible). */
    private static class EyeButton extends JButton {
        private boolean revealed = false;
        private boolean hover = false;

        EyeButton() {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(38, 38));
            setToolTipText("Show password");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }

                @Override
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        boolean isRevealed() {
            return revealed;
        }

        void setRevealed(boolean revealed) {
            this.revealed = revealed;
            setToolTipText(revealed ? "Hide password" : "Show password");
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            smooth(g2);
            double cx = getWidth() / 2.0;
            double cy = getHeight() / 2.0;

            if (hover) {
                g2.setColor(withAlpha(INDIGO, 22));
                g2.fill(new Ellipse2D.Double(cx - 15, cy - 15, 30, 30));
            }

            g2.setColor(revealed || hover ? INDIGO : ICON_IDLE);
            g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            Path2D eye = new Path2D.Double();
            eye.moveTo(cx - 9, cy);
            eye.quadTo(cx, cy - 10, cx + 9, cy);
            eye.quadTo(cx, cy + 10, cx - 9, cy);
            g2.draw(eye);
            g2.fill(new Ellipse2D.Double(cx - 2.6, cy - 2.6, 5.2, 5.2)); // pupil

            if (revealed) { // diagonal slash = "click to hide"
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine((int) (cx - 8), (int) (cy + 8), (int) (cx + 8), (int) (cy - 8));
            }
            g2.dispose();
        }
    }

    /** Rounded input box: icon on the left, text field in the middle, optional button on the right. */
    private static class InputField extends JPanel {
        private boolean focused = false;

        InputField(JTextField field, IconKind iconKind, JComponent trailing) {
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(2, 8, 2, 6));
            setPreferredSize(new Dimension(CONTENT_WIDTH, 52));

            IconBadge icon = new IconBadge(iconKind);

            // The text field itself has no border/background: this panel draws the box
            field.setBorder(null);
            field.setOpaque(false);
            field.setFont(font(Font.PLAIN, 15f));
            field.setForeground(DARK);
            field.setCaretColor(INDIGO);
            field.setSelectionColor(withAlpha(INDIGO, 70));
            field.setToolTipText(iconKind == IconKind.USER ? "Enter your admin username" : "Enter your password");

            // Highlight the box when the text field has the cursor
            field.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) { setFocused(true, icon); }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) { setFocused(false, icon); }
            });

            add(icon, BorderLayout.WEST);
            add(field, BorderLayout.CENTER);
            if (trailing != null) {
                add(trailing, BorderLayout.EAST);
            }
        }

        private void setFocused(boolean focused, IconBadge icon) {
            this.focused = focused;
            icon.setActive(focused);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            smooth(g2);
            int w = getWidth();
            int h = getHeight();

            if (focused) { // soft glow ring
                g2.setColor(withAlpha(INDIGO, 40));
                g2.setStroke(new BasicStroke(4f));
                g2.draw(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 18, 18));
            }

            g2.setColor(focused ? Color.WHITE : FIELD_BG);
            g2.fill(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 16, 16));

            g2.setStroke(new BasicStroke(focused ? 1.7f : 1f));
            g2.setColor(focused ? INDIGO : BORDER);
            g2.draw(new RoundRectangle2D.Double(2.5, 2.5, w - 5, h - 5, 16, 16));
            g2.dispose();
        }
    }

    /**
     * Rounded button.
     *  primary = true  -> colourful blue/indigo/purple gradient (Login), brightens on hover
     *  primary = false -> white outlined button (Exit), turns soft red on hover
     */
    private static class StyledButton extends JButton {
        private final boolean primary;
        private boolean hover = false;
        private boolean pressed = false;

        StyledButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(font(Font.BOLD, 14.5f));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }

                @Override
                public void mouseExited(MouseEvent e) { hover = false; pressed = false; repaint(); }

                @Override
                public void mousePressed(MouseEvent e) { pressed = true; repaint(); }

                @Override
                public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            smooth(g2);

            int w = getWidth();
            int h = getHeight();
            int gap = primary ? 6 : 0;              // room below the button for the glow
            int top = pressed ? 1 : 0;              // button moves 1px down when pressed
            double bw = w - 4;
            double bh = h - gap - 2;
            RoundRectangle2D shape = new RoundRectangle2D.Double(2, 1 + top, bw, bh, 16, 16);

            if (primary) {
                // Glow under the button (stronger on hover)
                int glow = hover ? 34 : 20;
                for (int i = 0; i < 4; i++) {
                    g2.setColor(withAlpha(INDIGO, glow / (i + 1)));
                    g2.fill(new RoundRectangle2D.Double(6 - i, 6 + top - i / 2.0, bw - 8 + 2 * i, bh + i, 18, 18));
                }

                // Gradient fill (mixed with white on hover = lighter)
                float lighten = pressed ? -0.08f : (hover ? 0.18f : 0f);
                Color c1 = lighten >= 0 ? mix(BLUE, Color.WHITE, lighten) : mix(BLUE, Color.BLACK, -lighten);
                Color c2 = lighten >= 0 ? mix(INDIGO, Color.WHITE, lighten) : mix(INDIGO, Color.BLACK, -lighten);
                Color c3 = lighten >= 0 ? mix(PURPLE, Color.WHITE, lighten) : mix(PURPLE, Color.BLACK, -lighten);
                g2.setPaint(new LinearGradientPaint(2, 0, w - 2, 0, new float[]{0f, 0.5f, 1f}, new Color[]{c1, c2, c3}));
                g2.fill(shape);

                // Light gloss on the top half
                Graphics2D gloss = (Graphics2D) g2.create();
                gloss.setClip(shape);
                gloss.setPaint(new GradientPaint(0, 1, new Color(255, 255, 255, 55), 0, (float) (bh * 0.6), new Color(255, 255, 255, 0)));
                gloss.fillRect(0, 0, w, (int) (bh * 0.6));
                gloss.dispose();

                g2.setColor(Color.WHITE);
            } else {
                Color accent = hover ? DANGER : MUTED;
                g2.setColor(hover ? new Color(0xFFF1F4) : Color.WHITE);
                g2.fill(shape);
                g2.setStroke(new BasicStroke(1.5f));
                g2.setColor(hover ? withAlpha(DANGER, 170) : BORDER);
                g2.draw(new RoundRectangle2D.Double(2.75, 1.75 + top, bw - 1.5, bh - 1.5, 16, 16));
                g2.setColor(accent);
            }

            // Button text with a little extra letter spacing, centred
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            String text = getText();
            float spacing = 1.6f;
            float textWidth = 0;
            for (char c : text.toCharArray()) {
                textWidth += fm.charWidth(c) + spacing;
            }
            textWidth -= spacing;
            float x = (float) ((w - textWidth) / 2.0);
            float y = (float) (1 + top + (bh - fm.getHeight()) / 2.0 + fm.getAscent());
            for (char c : text.toCharArray()) {
                g2.drawString(String.valueOf(c), x, y);
                x += fm.charWidth(c) + spacing;
            }

            // Thin focus ring when reached with the keyboard (Tab key)
            if (isFocusOwner()) {
                g2.setColor(withAlpha(primary ? Color.WHITE : INDIGO, 200));
                g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{3f, 3f}, 0f));
                g2.draw(new RoundRectangle2D.Double(5, 4 + top, bw - 6, bh - 6, 12, 12));
            }
            g2.dispose();
        }
    }

    /** A centred heading with a line on each side ("-----  ADMIN LOGIN  -----"). Empty text = plain line. */
    private static class SectionDivider extends JComponent {
        private final String text;

        SectionDivider(String text) {
            this.text = text;
            Dimension size = new Dimension(CONTENT_WIDTH, text.isEmpty() ? 2 : 22);
            setPreferredSize(size);
            setMaximumSize(size);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            smooth(g2);
            int w = getWidth();
            int midY = getHeight() / 2;

            if (text.isEmpty()) {
                g2.setColor(new Color(0xEDEFF8));
                g2.drawLine(0, midY, w, midY);
                g2.dispose();
                return;
            }

            g2.setFont(font(Font.BOLD, 12f));
            FontMetrics fm = g2.getFontMetrics();
            float spacing = 2.6f;
            float textWidth = 0;
            for (char c : text.toCharArray()) {
                textWidth += fm.charWidth(c) + spacing;
            }
            textWidth -= spacing;
            float startX = (w - textWidth) / 2f;

            // Lines on both sides that fade out towards the edges
            g2.setStroke(new BasicStroke(1.4f));
            g2.setPaint(new GradientPaint(0, 0, withAlpha(INDIGO, 0), startX - 14, 0, withAlpha(INDIGO, 110)));
            g2.drawLine(0, midY, (int) (startX - 14), midY);
            g2.setPaint(new GradientPaint(startX + textWidth + 14, 0, withAlpha(PURPLE, 110), w, 0, withAlpha(PURPLE, 0)));
            g2.drawLine((int) (startX + textWidth + 14), midY, w, midY);

            // Text with a blue -> purple gradient
            g2.setPaint(new GradientPaint(startX, 0, INDIGO, startX + textWidth, 0, PURPLE));
            float x = startX;
            float y = midY + (fm.getAscent() - fm.getDescent()) / 2f;
            for (char c : text.toCharArray()) {
                g2.drawString(String.valueOf(c), x, y);
                x += fm.charWidth(c) + spacing;
            }
            g2.dispose();
        }
    }

    // ==========================================================
    // 5. MAIN METHOD (application entry point)
    // ==========================================================

    /**
     * The application ALWAYS starts here, with the Admin Login screen.
     * The dashboard is opened only by onLogin() after a successful login.
     */
    public static void main(String[] args) {
        // Same look and feel the dashboard has always used
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // If it fails, Swing simply falls back to its default look and feel.
        }

        // Swing GUIs must be created on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
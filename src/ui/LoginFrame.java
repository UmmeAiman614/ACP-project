package ui;

import dao.StaffDAOImpl;
import models.Staff;
import utils.ErrorHandler;
import utils.SessionManager;
import utils.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;

/**
 * LoginFrame - Professional Login Screen for SkyWing Airline System
 */
public class LoginFrame extends JFrame {

    private JTextField txtStaffCode;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnToggleTheme;
    private JLabel lblStatus;

    public LoginFrame() {
        initUI();
    }

    private void initUI() {
        setTitle("SkyWing Airline — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);

        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Gradient background
                GradientPaint gp = new GradientPaint(0, 0, UIStyle.bg(),
                        getWidth(), getHeight(), UIStyle.sidebar());
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.setOpaque(false);
        setContentPane(root);

        // Make window draggable
        final Point[] dragStart = {null};
        root.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { dragStart[0] = e.getPoint(); }
        });
        root.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                Point loc = getLocation();
                setLocation(loc.x + e.getX() - dragStart[0].x, loc.y + e.getY() - dragStart[0].y);
            }
        });

        // Left panel - branding
        JPanel leftPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UIStyle.accent().darker(),
                        getWidth(), getHeight(), UIStyle.accent2().darker());
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Decorative circles
                g2.setColor(new Color(255, 255, 255, 15));
                g2.fillOval(-60, -60, 220, 220);
                g2.fillOval(180, 300, 200, 200);
                g2.fillOval(80, 150, 150, 150);
                g2.dispose();
            }
        };
        leftPanel.setPreferredSize(new Dimension(380, 600));
        leftPanel.setLayout(new GridBagLayout());

        JPanel brandContent = new JPanel();
        brandContent.setLayout(new BoxLayout(brandContent, BoxLayout.Y_AXIS));
        brandContent.setOpaque(false);

        JLabel logoLabel = new JLabel("✈");
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appName = new JLabel("SkyWing");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 34));
        appName.setForeground(Color.WHITE);
        appName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appSub = new JLabel("Airline Reservation & Management");
        appSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        appSub.setForeground(new Color(255, 255, 255, 180));
        appSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 255, 255, 60));
        sep.setMaximumSize(new Dimension(200, 1));
        sep.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("<html><center>Your journey begins here.<br>Professional. Reliable. Efficient.</center></html>");
        tagline.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        tagline.setForeground(new Color(255, 255, 255, 150));
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);
        tagline.setHorizontalAlignment(SwingConstants.CENTER);

        brandContent.add(logoLabel);
        brandContent.add(Box.createVerticalStrut(12));
        brandContent.add(appName);
        brandContent.add(Box.createVerticalStrut(6));
        brandContent.add(appSub);
        brandContent.add(Box.createVerticalStrut(20));
        brandContent.add(sep);
        brandContent.add(Box.createVerticalStrut(20));
        brandContent.add(tagline);

        leftPanel.add(brandContent);

        // Right panel - login form
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setOpaque(false);
        rightPanel.setBorder(new EmptyBorder(40, 50, 40, 50));

        JPanel formCard = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIStyle.card());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
            }
        };
        formCard.setOpaque(false);
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(new EmptyBorder(40, 40, 40, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);

        // Title
        JLabel lblTitle = new JLabel("Welcome Back");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(UIStyle.text());
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formCard.add(lblTitle, gbc);

        JLabel lblSub = new JLabel("Sign in to your account");
        lblSub.setFont(UIStyle.FONT_BODY);
        lblSub.setForeground(UIStyle.textMuted());
        gbc.gridy = 1;
        formCard.add(lblSub, gbc);

        formCard.add(Box.createVerticalStrut(10), new GridBagConstraints() {{ gridy = 2; gridx = 0; }});

        // Staff Code
        JLabel lblCode = UIStyle.createLabel("Staff Code", UIStyle.FONT_SUBHEAD, UIStyle.text());
        gbc.gridy = 3;
        formCard.add(lblCode, gbc);

        txtStaffCode = UIStyle.createTextField();
        txtStaffCode.setPreferredSize(new Dimension(300, 42));
        gbc.gridy = 4;
        formCard.add(txtStaffCode, gbc);

        // Password
        JLabel lblPass = UIStyle.createLabel("Password", UIStyle.FONT_SUBHEAD, UIStyle.text());
        gbc.gridy = 5;
        formCard.add(lblPass, gbc);

        txtPassword = UIStyle.createPasswordField();
        txtPassword.setPreferredSize(new Dimension(300, 42));
        gbc.gridy = 6;
        formCard.add(txtPassword, gbc);

        // Status label
        lblStatus = UIStyle.createLabel(" ", UIStyle.FONT_SMALL, UIStyle.danger());
        gbc.gridy = 7;
        formCard.add(lblStatus, gbc);

        // Login button
        btnLogin = UIStyle.createAccentButton("  ✈  Sign In  ");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setPreferredSize(new Dimension(300, 44));
        gbc.gridy = 8;
        formCard.add(btnLogin, gbc);

        // Default credentials hint
        JLabel hint = new JLabel("<html><center><small>Default: Code <b>ADM001</b> | Password <b>admin123</b></small></center></html>");
        hint.setFont(UIStyle.FONT_SMALL);
        hint.setForeground(UIStyle.textMuted());
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 9;
        gbc.insets = new Insets(12, 0, 0, 0);
        formCard.add(hint, gbc);

        rightPanel.add(formCard);

        // Top bar with close + theme buttons
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        topBar.setOpaque(false);

        btnToggleTheme = new JButton("🌙");
        btnToggleTheme.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        btnToggleTheme.setBackground(UIStyle.sidebar());
        btnToggleTheme.setForeground(UIStyle.text());
        btnToggleTheme.setBorderPainted(false);
        btnToggleTheme.setFocusPainted(false);
        btnToggleTheme.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnToggleTheme.setPreferredSize(new Dimension(36, 36));

        JButton btnClose = new JButton("✕");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnClose.setBackground(UIStyle.danger());
        btnClose.setForeground(Color.WHITE);
        btnClose.setBorderPainted(false);
        btnClose.setFocusPainted(false);
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.setPreferredSize(new Dimension(36, 36));
        btnClose.addActionListener(e -> System.exit(0));

        topBar.add(btnToggleTheme);
        topBar.add(btnClose);

        root.add(topBar, BorderLayout.NORTH);
        root.add(leftPanel, BorderLayout.WEST);
        root.add(rightPanel, BorderLayout.CENTER);

        // Events
        btnLogin.addActionListener(e -> performLogin());
        txtPassword.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) performLogin();
            }
        });
        btnToggleTheme.addActionListener(e -> toggleTheme());

        // Enter key on staff code moves to password
        txtStaffCode.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) txtPassword.requestFocus();
            }
        });

        // Round window corners
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));
            }
        });
    }

    private void performLogin() {
        String code = txtStaffCode.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (code.isEmpty() || pass.isEmpty()) {
            lblStatus.setText("⚠ Staff code and password are required.");
            return;
        }

        lblStatus.setText("Authenticating...");
        btnLogin.setEnabled(false);

        SwingWorker<Staff, Void> worker = new SwingWorker<>() {
            @Override protected Staff doInBackground() throws Exception {
                return new StaffDAOImpl().getStaffByCodeAndPassword(code, pass);
            }
            @Override protected void done() {
                btnLogin.setEnabled(true);
                try {
                    Staff staff = get();
                    if (staff != null) {
                        SessionManager.getInstance().login(staff);
                        lblStatus.setText("✓ Login successful!");
                        Timer t = new Timer(600, ev -> {
                            dispose();
                            new MainDashboard().setVisible(true);
                        });
                        t.setRepeats(false);
                        t.start();
                    } else {
                        lblStatus.setText("✗ Invalid credentials or account inactive.");
                        txtPassword.setText("");
                    }
                } catch (Exception ex) {
                    if (ex.getCause() instanceof java.sql.SQLException) {
                        lblStatus.setText("✗ Database error. Is XAMPP running?");
                    } else {
                        lblStatus.setText("✗ Error: " + ex.getMessage());
                    }
                }
            }
        };
        worker.execute();
    }

    private void toggleTheme() {
        if (UIStyle.isDark()) {
            UIStyle.setTheme(UIStyle.Theme.LIGHT);
            btnToggleTheme.setText("☀");
        } else {
            UIStyle.setTheme(UIStyle.Theme.DARK);
            btnToggleTheme.setText("🌙");
        }
        dispose();
        new LoginFrame().setVisible(true);
    }
}

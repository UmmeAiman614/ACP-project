package ui;

import dao.*;
import utils.ErrorHandler;
import utils.SessionManager;
import utils.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;

/**
 * MainDashboard - Main Application Window
 * Contains sidebar navigation + module panels
 */
public class MainDashboard extends JFrame {

    private JPanel sidebarPanel;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JLabel lblUserName;
    private JLabel lblUserRole;
    private JButton activeSidebarBtn;

    // Dashboard stat labels
    private JLabel statFlights, statStaff, statPassengers, statBookings;

    // Navigation buttons
    private JButton btnDashboard, btnFlights, btnStaff, btnPassengers,
                    btnBookings, btnBaggage, btnPayments, btnLogout;

    public MainDashboard() {
        initUI();
        loadDashboardStats();
    }

    private void initUI() {
        setTitle("SkyWing Airline Reservation & Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 780);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1100, 700));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyle.bg());
        setContentPane(root);

        // ---- SIDEBAR ----
        sidebarPanel = new JPanel();
        sidebarPanel.setBackground(UIStyle.sidebar());
        sidebarPanel.setPreferredSize(new Dimension(240, 780));
        sidebarPanel.setLayout(new BorderLayout());

        // Logo area
        JPanel logoArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 20));
        logoArea.setBackground(UIStyle.sidebar());
        JLabel logo = new JLabel("✈ SkyWing");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(UIStyle.accent());
        logoArea.add(logo);

        // Navigation menu
        JPanel navMenu = new JPanel();
        navMenu.setBackground(UIStyle.sidebar());
        navMenu.setLayout(new BoxLayout(navMenu, BoxLayout.Y_AXIS));
        navMenu.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel navTitle = new JLabel("  NAVIGATION");
        navTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        navTitle.setForeground(UIStyle.textMuted());
        navTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        navTitle.setBorder(new EmptyBorder(4, 16, 8, 0));
        navMenu.add(navTitle);

        btnDashboard  = createNavButton("🏠  Dashboard",  "DASHBOARD");
        btnFlights    = createNavButton("✈  Flights",     "FLIGHTS");
        btnStaff      = createNavButton("👔  Staff",       "STAFF");
        btnPassengers = createNavButton("👤  Passengers",  "PASSENGERS");
        btnBookings   = createNavButton("📋  Bookings",    "BOOKINGS");
        btnBaggage    = createNavButton("🧳  Baggage",     "BAGGAGE");
        btnPayments   = createNavButton("💳  Payments",    "PAYMENTS");

        navMenu.add(btnDashboard);
        navMenu.add(Box.createVerticalStrut(2));
        navMenu.add(addSectionLabel("MODULE 1 — SCHEDULING"));
        navMenu.add(btnFlights);
        navMenu.add(Box.createVerticalStrut(2));
        navMenu.add(btnStaff);
        navMenu.add(Box.createVerticalStrut(2));
        navMenu.add(addSectionLabel("MODULE 2 — BOOKING"));
        navMenu.add(btnPassengers);
        navMenu.add(Box.createVerticalStrut(2));
        navMenu.add(btnBookings);
        navMenu.add(Box.createVerticalStrut(2));
        navMenu.add(addSectionLabel("MODULE 3 — LOGISTICS"));
        navMenu.add(btnBaggage);
        navMenu.add(Box.createVerticalStrut(2));
        navMenu.add(btnPayments);

        // User info at bottom of sidebar
        JPanel userArea = new JPanel();
        userArea.setBackground(new Color(UIStyle.sidebar().getRed(),
                UIStyle.sidebar().getGreen(), UIStyle.sidebar().getBlue()));
        userArea.setLayout(new BorderLayout());
        userArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, UIStyle.border()),
            new EmptyBorder(14, 16, 14, 16)
        ));

        JPanel userInfo = new JPanel(new GridLayout(2, 1, 0, 2));
        userInfo.setOpaque(false);
        lblUserName = new JLabel("👤 " + SessionManager.getInstance().getCurrentUserName());
        lblUserName.setFont(UIStyle.FONT_SUBHEAD);
        lblUserName.setForeground(UIStyle.text());
        lblUserRole = new JLabel("   " + SessionManager.getInstance().getCurrentUserRole());
        lblUserRole.setFont(UIStyle.FONT_SMALL);
        lblUserRole.setForeground(UIStyle.textMuted());
        userInfo.add(lblUserName);
        userInfo.add(lblUserRole);

        btnLogout = new JButton("Logout");
        btnLogout.setFont(UIStyle.FONT_SMALL);
        btnLogout.setBackground(UIStyle.danger());
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setBorderPainted(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> performLogout());

        // Theme toggle in sidebar
        JButton btnTheme = new JButton(UIStyle.isDark() ? "☀ Light" : "🌙 Dark");
        btnTheme.setFont(UIStyle.FONT_SMALL);
        btnTheme.setBackground(UIStyle.sidebar());
        btnTheme.setForeground(UIStyle.textMuted());
        btnTheme.setBorderPainted(false);
        btnTheme.setFocusPainted(false);
        btnTheme.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTheme.addActionListener(e -> {
            UIStyle.setTheme(UIStyle.isDark() ? UIStyle.Theme.LIGHT : UIStyle.Theme.DARK);
            dispose();
            new MainDashboard().setVisible(true);
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        btnRow.setOpaque(false);
        btnRow.add(btnLogout);
        btnRow.add(Box.createHorizontalStrut(8));
        btnRow.add(btnTheme);

        userArea.add(userInfo, BorderLayout.CENTER);
        userArea.add(btnRow, BorderLayout.SOUTH);

        sidebarPanel.add(logoArea, BorderLayout.NORTH);
        sidebarPanel.add(navMenu, BorderLayout.CENTER);
        sidebarPanel.add(userArea, BorderLayout.SOUTH);

        // ---- CONTENT AREA ----
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UIStyle.bg());

        contentPanel.add(buildDashboardPanel(), "DASHBOARD");
        contentPanel.add(new FlightPanel(), "FLIGHTS");
        contentPanel.add(new StaffPanel(), "STAFF");
        contentPanel.add(new PassengerPanel(), "PASSENGERS");
        contentPanel.add(new BookingPanel(), "BOOKINGS");
        contentPanel.add(new BaggagePanel(), "BAGGAGE");
        contentPanel.add(new PaymentPanel(), "PAYMENTS");

        root.add(sidebarPanel, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);

        // Default selection
        setActiveNav(btnDashboard, "DASHBOARD");
    }

    private JLabel addSectionLabel(String text) {
        JLabel lbl = new JLabel("  " + text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lbl.setForeground(UIStyle.textMuted());
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(12, 0, 4, 0));
        lbl.setMaximumSize(new Dimension(240, 24));
        return lbl;
    }

    private JButton createNavButton(String text, String card) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getBackground().equals(UIStyle.accent())) {
                    // Active state
                    g2.setColor(new Color(UIStyle.accent().getRed(), UIStyle.accent().getGreen(),
                            UIStyle.accent().getBlue(), 30));
                    g2.fillRoundRect(8, 2, getWidth() - 16, getHeight() - 4, 8, 8);
                    // Left indicator bar
                    g2.setColor(UIStyle.accent());
                    g2.fillRoundRect(0, 4, 4, getHeight() - 8, 4, 4);
                }
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btn.setFont(UIStyle.FONT_BODY);
        btn.setForeground(UIStyle.textMuted());
        btn.setBackground(UIStyle.sidebar());
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setMaximumSize(new Dimension(240, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> setActiveNav(btn, card));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (!btn.equals(activeSidebarBtn)) btn.setForeground(UIStyle.text());
            }
            @Override public void mouseExited(MouseEvent e) {
                if (!btn.equals(activeSidebarBtn)) btn.setForeground(UIStyle.textMuted());
            }
        });
        return btn;
    }

    private void setActiveNav(JButton btn, String card) {
        if (activeSidebarBtn != null) {
            activeSidebarBtn.setForeground(UIStyle.textMuted());
            activeSidebarBtn.setBackground(UIStyle.sidebar());
        }
        activeSidebarBtn = btn;
        btn.setForeground(UIStyle.accent());
        btn.setBackground(UIStyle.accent()); // triggers paint
        btn.repaint();
        cardLayout.show(contentPanel, card);
    }

    // ---- DASHBOARD PANEL ----
    private JPanel buildDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(UIStyle.bg());
        panel.setBorder(new EmptyBorder(28, 28, 28, 28));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 24, 0));

        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(UIStyle.FONT_TITLE);
        title.setForeground(UIStyle.text());

        JLabel subtitle = new JLabel("Welcome back, " + SessionManager.getInstance().getCurrentUserName() +
                "  •  " + new java.util.Date().toString().substring(0, 24));
        subtitle.setFont(UIStyle.FONT_BODY);
        subtitle.setForeground(UIStyle.textMuted());

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(subtitle);
        header.add(titleBlock, BorderLayout.WEST);

        panel.add(header, BorderLayout.NORTH);

        // Stats grid
        JPanel statsGrid = new JPanel(new GridLayout(2, 4, 16, 16));
        statsGrid.setOpaque(false);

        // Placeholders – populated by loadDashboardStats()
        statsGrid.add(UIStyle.createStatCard("✈", "Total Flights", "...", UIStyle.accent()));
        statsGrid.add(UIStyle.createStatCard("📅", "Scheduled", "...", UIStyle.success()));
        statsGrid.add(UIStyle.createStatCard("👔", "Active Staff", "...", UIStyle.accent2()));
        statsGrid.add(UIStyle.createStatCard("👤", "Passengers", "...", UIStyle.warning()));
        statsGrid.add(UIStyle.createStatCard("📋", "Bookings", "...", UIStyle.success()));
        statsGrid.add(UIStyle.createStatCard("✅", "Confirmed", "...", UIStyle.accent()));
        statsGrid.add(UIStyle.createStatCard("🧳", "Baggage Items", "...", UIStyle.accent2()));
        statsGrid.add(UIStyle.createStatCard("💰", "Revenue (PKR)", "...", UIStyle.warning()));

        // Store refs to value labels for updating
        statFlights = getStatValueLabel(statsGrid, 0);
        JLabel statSched = getStatValueLabel(statsGrid, 1);
        statStaff = getStatValueLabel(statsGrid, 2);
        statPassengers = getStatValueLabel(statsGrid, 3);
        statBookings = getStatValueLabel(statsGrid, 4);
        JLabel statConf = getStatValueLabel(statsGrid, 5);
        JLabel statBag = getStatValueLabel(statsGrid, 6);
        JLabel statRev = getStatValueLabel(statsGrid, 7);

        panel.add(statsGrid, BorderLayout.CENTER);

        // Quick actions
        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        quickActions.setOpaque(false);
        quickActions.setBorder(new EmptyBorder(20, 0, 0, 0));

        JLabel qaLabel = UIStyle.createLabel("Quick Actions:  ", UIStyle.FONT_SUBHEAD, UIStyle.textMuted());
        quickActions.add(qaLabel);

        JButton qaFlight = UIStyle.createAccentButton("+ New Flight");
        qaFlight.addActionListener(e -> setActiveNav(btnFlights, "FLIGHTS"));
        JButton qaPassenger = UIStyle.createSuccessButton("+ New Passenger");
        qaPassenger.addActionListener(e -> setActiveNav(btnPassengers, "PASSENGERS"));
        JButton qaBooking = UIStyle.createButton("+ New Booking", UIStyle.accent2());
        qaBooking.addActionListener(e -> setActiveNav(btnBookings, "BOOKINGS"));
        JButton qaRefresh = UIStyle.createButton("↻ Refresh", UIStyle.textMuted());
        qaRefresh.addActionListener(e -> loadDashboardStats());

        quickActions.add(qaFlight);
        quickActions.add(qaPassenger);
        quickActions.add(qaBooking);
        quickActions.add(qaRefresh);

        panel.add(quickActions, BorderLayout.SOUTH);
        return panel;
    }

    private JLabel getStatValueLabel(JPanel grid, int index) {
        JPanel card = (JPanel) grid.getComponent(index);
        for (Component c : card.getComponents()) {
            if (c instanceof JPanel inner) {
                for (Component inner2 : inner.getComponents()) {
                    if (inner2 instanceof JLabel lbl &&
                            lbl.getFont().getSize() == 26) return lbl;
                }
            }
        }
        return new JLabel();
    }

    private void loadDashboardStats() {
        SwingWorker<int[], Void> worker = new SwingWorker<>() {
            double revenue = 0;
            @Override protected int[] doInBackground() throws Exception {
                FlightDAOImpl fd = new FlightDAOImpl();
                StaffDAOImpl sd = new StaffDAOImpl();
                PassengerDAOImpl pd = new PassengerDAOImpl();
                BookingDAOImpl bd = new BookingDAOImpl();
                BaggageDAOImpl bgd = new BaggageDAOImpl();
                revenue = new PaymentDAOImpl().getTotalRevenue();
                return new int[]{
                    fd.getTotalFlights(), fd.getScheduledFlights(),
                    sd.getTotalStaff(), pd.getTotalPassengers(),
                    bd.getTotalBookings(), bd.getConfirmedBookings(),
                    bgd.getTotalBaggageItems()
                };
            }
            @Override protected void done() {
                try {
                    int[] stats = get();
                    // Update stats grid (re-build it)
                    JPanel center = (JPanel) ((JPanel) contentPanel.getComponent(0)).getComponent(1);
                    Component[] cards = center.getComponents();
                    String[] values = {
                        String.valueOf(stats[0]), String.valueOf(stats[1]),
                        String.valueOf(stats[2]), String.valueOf(stats[3]),
                        String.valueOf(stats[4]), String.valueOf(stats[5]),
                        String.valueOf(stats[6]), String.format("%.0f", revenue)
                    };
                    for (int i = 0; i < Math.min(cards.length, values.length); i++) {
                        updateCardValue((JPanel) cards[i], values[i]);
                    }
                } catch (Exception ignored) {}
            }
        };
        worker.execute();
    }

    private void updateCardValue(JPanel card, String value) {
        for (Component c : card.getComponents()) {
            if (c instanceof JPanel inner) {
                for (Component c2 : inner.getComponents()) {
                    if (c2 instanceof JLabel lbl && lbl.getFont().getSize() == 26) {
                        lbl.setText(value);
                        return;
                    }
                }
            }
        }
    }

    private void performLogout() {
        if (ErrorHandler.showConfirm(this, "Are you sure you want to logout?")) {
            SessionManager.getInstance().logout();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}

package view;

import dao.ItemDAO;
import model.Item;
import model.User;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * DashboardFrame - Main Application Window for CampusConnect.
 * Features a modern sidebar navigation and CardLayout workspace
 * implementing Dashboard, Reporting, Viewing, Searching, and Managing items.
 */
public class DashboardFrame extends JFrame {

    // Card Names
    private static final String CARD_DASHBOARD     = "DASHBOARD";
    private static final String CARD_REPORT_LOST   = "REPORT_LOST";
    private static final String CARD_REPORT_FOUND  = "REPORT_FOUND";
    private static final String CARD_VIEW_ALL      = "VIEW_ALL";
    private static final String CARD_SEARCH        = "SEARCH";
    private static final String CARD_MANAGE        = "MANAGE";

    // Categories
    public static final String[] CATEGORIES = {
            "Electronics",
            "Documents & IDs",
            "Books & Notes",
            "Wallets & Bags",
            "Keys",
            "Clothing",
            "Accessories",
            "Sports Equipment",
            "Other"
    };

    private final User currentUser;
    private final ItemDAO itemDAO = new ItemDAO();

    // Navigation and Layout
    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    private final List<JButton> navButtons = new ArrayList<>();

    // Dashboard Metric Labels
    private JLabel lblLostCount;
    private JLabel lblFoundCount;
    private JLabel lblResolvedCount;
    private JLabel lblTotalCount;
    private DefaultTableModel recentItemsTableModel;

    // View All Table Model
    private DefaultTableModel viewAllTableModel;
    private JTable viewAllTable;

    // Search Components
    private JTextField txtSearchKeyword;
    private JComboBox<String> cmbSearchCategory;
    private JComboBox<String> cmbSearchType;
    private JComboBox<String> cmbSearchStatus;
    private DefaultTableModel searchTableModel;
    private JLabel lblSearchResultCount;

    // Manage Components
    private DefaultTableModel manageTableModel;
    private JTable manageTable;
    private JTextField txtManageId;
    private JTextField txtManageName;
    private JComboBox<String> cmbManageCategory;
    private JComboBox<String> cmbManageType;
    private JComboBox<String> cmbManageStatus;
    private JTextField txtManageLocation;
    private JTextField txtManageDate;
    private JTextField txtManageReportedBy;
    private JTextArea txtManageDesc;

    public DashboardFrame(User user) {
        this.currentUser = user;

        setTitle("CampusConnect – Smart Lost and Found Management System");
        setSize(1120, 720);
        setMinimumSize(new Dimension(980, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        refreshAllData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // 1. Sidebar Navigation (Left)
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        // 2. Main Workspace (Center with CardLayout)
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(UITheme.BG_LIGHT);

        mainContentPanel.add(createDashboardPanel(), CARD_DASHBOARD);
        mainContentPanel.add(createReportLostPanel(), CARD_REPORT_LOST);
        mainContentPanel.add(createReportFoundPanel(), CARD_REPORT_FOUND);
        mainContentPanel.add(createViewAllPanel(), CARD_VIEW_ALL);
        mainContentPanel.add(createSearchPanel(), CARD_SEARCH);
        mainContentPanel.add(createManagePanel(), CARD_MANAGE);

        add(mainContentPanel, BorderLayout.CENTER);
    }

    // =========================================================================
    // SIDEBAR NAVIGATION
    // =========================================================================
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(UITheme.PRIMARY_NAVY);
        sidebar.setLayout(new BorderLayout());

        // Top Brand Header
        JPanel brandHeader = new JPanel();
        brandHeader.setBackground(UITheme.PRIMARY_NAVY);
        brandHeader.setLayout(new BoxLayout(brandHeader, BoxLayout.Y_AXIS));
        brandHeader.setBorder(new EmptyBorder(25, 20, 20, 20));

        JLabel lblLogo = new JLabel("🎓 CampusConnect");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTag = new JLabel("Lost & Found Portal");
        lblTag.setFont(UITheme.FONT_SMALL);
        lblTag.setForeground(new Color(191, 219, 254));
        lblTag.setAlignmentX(Component.LEFT_ALIGNMENT);

        brandHeader.add(lblLogo);
        brandHeader.add(Box.createRigidArea(new Dimension(0, 4)));
        brandHeader.add(lblTag);

        // Navigation Items List
        JPanel navList = new JPanel();
        navList.setBackground(UITheme.PRIMARY_NAVY);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton btnNavDash   = createNavButton("📊  Dashboard", CARD_DASHBOARD);
        JButton btnNavLost   = createNavButton("📢  Report Lost Item", CARD_REPORT_LOST);
        JButton btnNavFound  = createNavButton("🎁  Report Found Item", CARD_REPORT_FOUND);
        JButton btnNavView   = createNavButton("📋  View All Items", CARD_VIEW_ALL);
        JButton btnNavSearch = createNavButton("🔍  Search Catalog", CARD_SEARCH);
        JButton btnNavManage = createNavButton("⚙️  Manage Items", CARD_MANAGE);

        navList.add(btnNavDash);
        navList.add(Box.createRigidArea(new Dimension(0, 5)));
        navList.add(btnNavLost);
        navList.add(Box.createRigidArea(new Dimension(0, 5)));
        navList.add(btnNavFound);
        navList.add(Box.createRigidArea(new Dimension(0, 5)));
        navList.add(btnNavView);
        navList.add(Box.createRigidArea(new Dimension(0, 5)));
        navList.add(btnNavSearch);
        navList.add(Box.createRigidArea(new Dimension(0, 5)));
        navList.add(btnNavManage);

        // Highlight initial button
        setActiveNavButton(btnNavDash);

        // Bottom User Profile & Logout
        JPanel userFooter = new JPanel();
        userFooter.setBackground(new Color(23, 37, 84)); // Darker Navy
        userFooter.setLayout(new BoxLayout(userFooter, BoxLayout.Y_AXIS));
        userFooter.setBorder(new EmptyBorder(15, 18, 15, 18));

        JLabel lblUserIcon = new JLabel("👤 " + currentUser.getName());
        lblUserIcon.setFont(UITheme.FONT_BODY_BOLD);
        lblUserIcon.setForeground(Color.WHITE);
        lblUserIcon.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblUsername = new JLabel("@" + currentUser.getUsername() + " • Student");
        lblUsername.setFont(UITheme.FONT_SMALL);
        lblUsername.setForeground(new Color(191, 219, 254));
        lblUsername.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnLogout = new JButton("🚪 Log Out");
        btnLogout.setFont(UITheme.FONT_BODY_BOLD);
        btnLogout.setForeground(new Color(254, 202, 202)); // Light red text
        btnLogout.setBackground(new Color(185, 28, 28));   // Dark red bg
        btnLogout.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        btnLogout.addActionListener(e -> handleLogout());

        userFooter.add(lblUserIcon);
        userFooter.add(Box.createRigidArea(new Dimension(0, 2)));
        userFooter.add(lblUsername);
        userFooter.add(Box.createRigidArea(new Dimension(0, 10)));
        userFooter.add(btnLogout);

        sidebar.add(brandHeader, BorderLayout.NORTH);
        sidebar.add(navList, BorderLayout.CENTER);
        sidebar.add(userFooter, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton createNavButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.FONT_BODY_BOLD);
        btn.setForeground(new Color(224, 231, 255));
        btn.setBackground(UITheme.PRIMARY_NAVY);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 16, 10, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.getBackground() != UITheme.SIDEBAR_ACTIVE) {
                    btn.setBackground(UITheme.SIDEBAR_HOVER);
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (btn.getBackground() != UITheme.SIDEBAR_ACTIVE) {
                    btn.setBackground(UITheme.PRIMARY_NAVY);
                }
            }
        });

        btn.addActionListener(e -> {
            setActiveNavButton(btn);
            cardLayout.show(mainContentPanel, cardName);
            // Refresh specific tables on navigation
            if (CARD_DASHBOARD.equals(cardName)) {
                refreshDashboard();
            } else if (CARD_VIEW_ALL.equals(cardName)) {
                loadViewAllTable();
            } else if (CARD_MANAGE.equals(cardName)) {
                loadManageTable();
            }
        });

        navButtons.add(btn);
        return btn;
    }

    private void setActiveNavButton(JButton activeBtn) {
        for (JButton b : navButtons) {
            if (b == activeBtn) {
                b.setBackground(UITheme.SIDEBAR_ACTIVE);
                b.setForeground(Color.WHITE);
            } else {
                b.setBackground(UITheme.PRIMARY_NAVY);
                b.setForeground(new Color(224, 231, 255));
            }
        }
    }

    private void switchCard(String cardName, int buttonIndex) {
        cardLayout.show(mainContentPanel, cardName);
        if (buttonIndex >= 0 && buttonIndex < navButtons.size()) {
            setActiveNavButton(navButtons.get(buttonIndex));
        }
    }

    // =========================================================================
    // 1. DASHBOARD PANEL
    // =========================================================================
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(UITheme.BG_LIGHT);
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header with Welcome and Refresh
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel lblWelcome = new JLabel("Welcome back, " + currentUser.getName() + " 👋");
        lblWelcome.setFont(UITheme.FONT_TITLE);
        lblWelcome.setForeground(UITheme.TEXT_DARK);

        JLabel lblSub = new JLabel("Campus Lost and Found Activity Overview • " + getTodayDateString());
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_MUTED);

        titles.add(lblWelcome);
        titles.add(Box.createRigidArea(new Dimension(0, 4)));
        titles.add(lblSub);

        JButton btnRefresh = UITheme.createSecondaryButton("🔄 Refresh Stats");
        btnRefresh.addActionListener(e -> refreshDashboard());

        headerPanel.add(titles, BorderLayout.CENTER);
        headerPanel.add(btnRefresh, BorderLayout.EAST);

        // Metric Cards Grid
        JPanel metricsGrid = new JPanel(new GridLayout(1, 4, 15, 0));
        metricsGrid.setOpaque(false);

        lblLostCount     = new JLabel("0");
        lblFoundCount    = new JLabel("0");
        lblResolvedCount = new JLabel("0");
        lblTotalCount    = new JLabel("0");

        metricsGrid.add(createMetricBox("Total Lost Items", lblLostCount, "Missing items", "📢", UITheme.DANGER_RED));
        metricsGrid.add(createMetricBox("Total Found Items", lblFoundCount, "Recovered items", "🎁", UITheme.WARNING_AMBER));
        metricsGrid.add(createMetricBox("Resolved / Returned", lblResolvedCount, "Claimed by owner", "✅", UITheme.SUCCESS_GREEN));
        metricsGrid.add(createMetricBox("Total Reports", lblTotalCount, "System records", "📊", UITheme.INFO_PURPLE));

        // Quick Actions Row
        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        quickActions.setOpaque(false);

        JLabel lblQuick = new JLabel("Quick Actions:");
        lblQuick.setFont(UITheme.FONT_BODY_BOLD);
        lblQuick.setForeground(UITheme.TEXT_DARK);

        JButton btnQReportLost = UITheme.createDangerButton("+ Report Lost Item");
        btnQReportLost.addActionListener(e -> switchCard(CARD_REPORT_LOST, 1));

        JButton btnQReportFound = UITheme.createSuccessButton("+ Report Found Item");
        btnQReportFound.addActionListener(e -> switchCard(CARD_REPORT_FOUND, 2));

        JButton btnQSearch = UITheme.createSecondaryButton("🔍 Search Items");
        btnQSearch.addActionListener(e -> switchCard(CARD_SEARCH, 4));

        quickActions.add(lblQuick);
        quickActions.add(btnQReportLost);
        quickActions.add(btnQReportFound);
        quickActions.add(btnQSearch);

        // Top Wrapper
        JPanel topWrapper = new JPanel(new BorderLayout(0, 15));
        topWrapper.setOpaque(false);
        topWrapper.add(headerPanel, BorderLayout.NORTH);
        topWrapper.add(metricsGrid, BorderLayout.CENTER);
        topWrapper.add(quickActions, BorderLayout.SOUTH);

        // Recent Items Table Section
        JPanel recentCard = UITheme.createCardPanel();
        recentCard.setLayout(new BorderLayout(0, 10));

        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);

        JLabel lblRecentTitle = new JLabel("📌 Recently Reported Items");
        lblRecentTitle.setFont(UITheme.FONT_SECTION);
        lblRecentTitle.setForeground(UITheme.TEXT_DARK);

        JButton btnViewAll = UITheme.createSecondaryButton("View Full Catalog →");
        btnViewAll.addActionListener(e -> switchCard(CARD_VIEW_ALL, 3));

        recentHeader.add(lblRecentTitle, BorderLayout.WEST);
        recentHeader.add(btnViewAll, BorderLayout.EAST);

        String[] recentCols = {"ID", "Type", "Item Name", "Category", "Location", "Date", "Status"};
        recentItemsTableModel = new DefaultTableModel(recentCols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable recentTable = new JTable(recentItemsTableModel);
        UITheme.styleTable(recentTable);
        recentTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        recentTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        recentTable.getColumnModel().getColumn(2).setPreferredWidth(180);
        recentTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        recentTable.getColumnModel().getColumn(4).setPreferredWidth(160);
        recentTable.getColumnModel().getColumn(5).setPreferredWidth(95);
        recentTable.getColumnModel().getColumn(6).setPreferredWidth(95);

        JScrollPane recentScroll = new JScrollPane(recentTable);
        recentScroll.setBorder(new LineBorder(UITheme.BORDER_COLOR, 1, true));

        recentCard.add(recentHeader, BorderLayout.NORTH);
        recentCard.add(recentScroll, BorderLayout.CENTER);

        panel.add(topWrapper, BorderLayout.NORTH);
        panel.add(recentCard, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createMetricBox(String title, JLabel valueLabel, String subtitle, String icon, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(8, 4));
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel lblIcon = new JLabel(icon + " ");
        lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 20));

        JLabel lblTitle = new JLabel(title.toUpperCase());
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblTitle.setForeground(UITheme.TEXT_MUTED);

        top.add(lblIcon, BorderLayout.WEST);
        top.add(lblTitle, BorderLayout.CENTER);

        valueLabel.setFont(UITheme.FONT_METRIC);
        valueLabel.setForeground(accentColor);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.TEXT_MUTED);

        card.add(top, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
        return card;
    }

    private void refreshDashboard() {
        int lost = itemDAO.getLostCount();
        int found = itemDAO.getFoundCount();
        int resolved = itemDAO.getReturnedOrResolvedCount();
        int total = itemDAO.getTotalCount();

        lblLostCount.setText(String.valueOf(lost));
        lblFoundCount.setText(String.valueOf(found));
        lblResolvedCount.setText(String.valueOf(resolved));
        lblTotalCount.setText(String.valueOf(total));

        // Load recent 5 items
        recentItemsTableModel.setRowCount(0);
        List<Item> recent = itemDAO.getRecentItems(5);
        for (Item it : recent) {
            recentItemsTableModel.addRow(new Object[]{
                    it.getItemId(),
                    it.getItemType(),
                    it.getItemName(),
                    it.getCategory(),
                    it.getLocation(),
                    it.getItemDate(),
                    it.getStatus()
            });
        }
    }

    // =========================================================================
    // 2. REPORT LOST ITEM PANEL
    // =========================================================================
    private JPanel createReportLostPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UITheme.BG_LIGHT);
        outer.setBorder(new EmptyBorder(25, 40, 25, 40));

        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Title
        JLabel lblTitle = new JLabel("📢 Report a Lost Item");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.DANGER_RED);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Fill out this form to notify everyone on campus about your lost belongings.");
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Form Fields
        JTextField txtName = UITheme.createTextField(25);
        JComboBox<String> cmbCat = UITheme.createComboBox(CATEGORIES);
        JTextArea txtDesc = new JTextArea(4, 25);
        JScrollPane spDesc = UITheme.createTextAreaWithScroll(txtDesc, 4, 25);
        JTextField txtLoc = UITheme.createTextField(25);
        JTextField txtDate = UITheme.createTextField(25);
        txtDate.setText(getTodayDateString());
        JTextField txtStudent = UITheme.createTextField(25);
        txtStudent.setText(currentUser.getName());

        JPanel formGrid = new JPanel(new GridLayout(6, 2, 15, 12));
        formGrid.setOpaque(false);
        formGrid.setMaximumSize(new Dimension(800, 320));
        formGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        formGrid.add(UITheme.createFormLabel("Item Name *"));
        formGrid.add(txtName);

        formGrid.add(UITheme.createFormLabel("Category *"));
        formGrid.add(cmbCat);

        formGrid.add(UITheme.createFormLabel("Detailed Description"));
        formGrid.add(spDesc);

        formGrid.add(UITheme.createFormLabel("Where was it lost? (Location) *"));
        formGrid.add(txtLoc);

        formGrid.add(UITheme.createFormLabel("Date Lost (YYYY-MM-DD) *"));
        formGrid.add(txtDate);

        formGrid.add(UITheme.createFormLabel("Student / Reporter Name *"));
        formGrid.add(txtStudent);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        btnPanel.setOpaque(false);
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnSubmit = UITheme.createPrimaryButton("Submit Lost Item Report");
        btnSubmit.addActionListener(e -> {
            String name = txtName.getText().trim();
            String cat = (String) cmbCat.getSelectedItem();
            String desc = txtDesc.getText().trim();
            String loc = txtLoc.getText().trim();
            String date = txtDate.getText().trim();
            String rep = txtStudent.getText().trim();

            if (name.isEmpty() || loc.isEmpty() || date.isEmpty() || rep.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please fill in all required fields (Item Name, Location, Date, Reporter).",
                        "Missing Information", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Item item = new Item("Lost", name, cat, desc, loc, date, rep, "Lost", currentUser.getUserId());
            boolean success = itemDAO.addItem(item);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Lost item reported successfully!\nIt is now listed in the public catalog.",
                        "Report Submitted", JOptionPane.INFORMATION_MESSAGE);
                txtName.setText("");
                txtDesc.setText("");
                txtLoc.setText("");
                txtDate.setText(getTodayDateString());
                refreshAllData();
                switchCard(CARD_VIEW_ALL, 3);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to submit report. Please check database connection.",
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnClear = UITheme.createSecondaryButton("Clear Form");
        btnClear.addActionListener(e -> {
            txtName.setText("");
            txtDesc.setText("");
            txtLoc.setText("");
            txtDate.setText(getTodayDateString());
        });

        btnPanel.add(btnSubmit);
        btnPanel.add(btnClear);

        card.add(lblTitle);
        card.add(lblSub);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(formGrid);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(btnPanel);

        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    // =========================================================================
    // 3. REPORT FOUND ITEM PANEL
    // =========================================================================
    private JPanel createReportFoundPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UITheme.BG_LIGHT);
        outer.setBorder(new EmptyBorder(25, 40, 25, 40));

        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Title
        JLabel lblTitle = new JLabel("🎁 Report a Found Item");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(new Color(217, 119, 6)); // Amber
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Found something on campus? Help reunite it with its rightful owner.");
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Form Fields
        JTextField txtName = UITheme.createTextField(25);
        JComboBox<String> cmbCat = UITheme.createComboBox(CATEGORIES);
        JTextArea txtDesc = new JTextArea(4, 25);
        JScrollPane spDesc = UITheme.createTextAreaWithScroll(txtDesc, 4, 25);
        JTextField txtLoc = UITheme.createTextField(25);
        JTextField txtDate = UITheme.createTextField(25);
        txtDate.setText(getTodayDateString());
        JTextField txtStudent = UITheme.createTextField(25);
        txtStudent.setText(currentUser.getName());

        JPanel formGrid = new JPanel(new GridLayout(6, 2, 15, 12));
        formGrid.setOpaque(false);
        formGrid.setMaximumSize(new Dimension(800, 320));
        formGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        formGrid.add(UITheme.createFormLabel("Item Name *"));
        formGrid.add(txtName);

        formGrid.add(UITheme.createFormLabel("Category *"));
        formGrid.add(cmbCat);

        formGrid.add(UITheme.createFormLabel("Detailed Description"));
        formGrid.add(spDesc);

        formGrid.add(UITheme.createFormLabel("Where was it found? (Location) *"));
        formGrid.add(txtLoc);

        formGrid.add(UITheme.createFormLabel("Date Found (YYYY-MM-DD) *"));
        formGrid.add(txtDate);

        formGrid.add(UITheme.createFormLabel("Finder / Student Name *"));
        formGrid.add(txtStudent);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        btnPanel.setOpaque(false);
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnSubmit = UITheme.createSuccessButton("Submit Found Item Report");
        btnSubmit.addActionListener(e -> {
            String name = txtName.getText().trim();
            String cat = (String) cmbCat.getSelectedItem();
            String desc = txtDesc.getText().trim();
            String loc = txtLoc.getText().trim();
            String date = txtDate.getText().trim();
            String rep = txtStudent.getText().trim();

            if (name.isEmpty() || loc.isEmpty() || date.isEmpty() || rep.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please fill in all required fields (Item Name, Location, Date, Reporter).",
                        "Missing Information", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Item item = new Item("Found", name, cat, desc, loc, date, rep, "Found", currentUser.getUserId());
            boolean success = itemDAO.addItem(item);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Found item reported successfully!\nThank you for helping keep our campus honest and safe.",
                        "Report Submitted", JOptionPane.INFORMATION_MESSAGE);
                txtName.setText("");
                txtDesc.setText("");
                txtLoc.setText("");
                txtDate.setText(getTodayDateString());
                refreshAllData();
                switchCard(CARD_VIEW_ALL, 3);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to submit report. Please check database connection.",
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnClear = UITheme.createSecondaryButton("Clear Form");
        btnClear.addActionListener(e -> {
            txtName.setText("");
            txtDesc.setText("");
            txtLoc.setText("");
            txtDate.setText(getTodayDateString());
        });

        btnPanel.add(btnSubmit);
        btnPanel.add(btnClear);

        card.add(lblTitle);
        card.add(lblSub);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(formGrid);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(btnPanel);

        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    // =========================================================================
    // 4. VIEW ALL ITEMS PANEL
    // =========================================================================
    private JPanel createViewAllPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(UITheme.BG_LIGHT);
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("📋 All Reported Items");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_DARK);

        JLabel lblSub = new JLabel("Live list of all lost and found reports recorded in the database");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_MUTED);

        titleBlock.add(lblTitle);
        titleBlock.add(Box.createRigidArea(new Dimension(0, 4)));
        titleBlock.add(lblSub);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        JButton btnRefresh = UITheme.createSecondaryButton("🔄 Refresh List");
        btnRefresh.addActionListener(e -> loadViewAllTable());

        JButton btnManageSelected = UITheme.createPrimaryButton("✏️ Manage Selected");
        btnManageSelected.addActionListener(e -> {
            int selectedRow = viewAllTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                        "Please select an item from the table first.",
                        "No Item Selected", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int itemId = (int) viewAllTableModel.getValueAt(selectedRow, 0);
            selectItemInManage(itemId);
            switchCard(CARD_MANAGE, 5);
        });

        actions.add(btnRefresh);
        actions.add(btnManageSelected);

        header.add(titleBlock, BorderLayout.CENTER);
        header.add(actions, BorderLayout.EAST);

        // Table Card
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout());

        String[] cols = {"ID", "Type", "Item Name", "Category", "Description", "Location", "Date", "Reported By", "Status"};
        viewAllTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        viewAllTable = new JTable(viewAllTableModel);
        UITheme.styleTable(viewAllTable);
        viewAllTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        viewAllTable.getColumnModel().getColumn(1).setPreferredWidth(75);
        viewAllTable.getColumnModel().getColumn(2).setPreferredWidth(170);
        viewAllTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        viewAllTable.getColumnModel().getColumn(4).setPreferredWidth(210);
        viewAllTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        viewAllTable.getColumnModel().getColumn(6).setPreferredWidth(90);
        viewAllTable.getColumnModel().getColumn(7).setPreferredWidth(110);
        viewAllTable.getColumnModel().getColumn(8).setPreferredWidth(85);

        JScrollPane scrollPane = new JScrollPane(viewAllTable);
        scrollPane.setBorder(new LineBorder(UITheme.BORDER_COLOR, 1, true));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        panel.add(header, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);

        return panel;
    }

    private void loadViewAllTable() {
        viewAllTableModel.setRowCount(0);
        List<Item> items = itemDAO.getAllItems();
        for (Item it : items) {
            viewAllTableModel.addRow(new Object[]{
                    it.getItemId(),
                    it.getItemType(),
                    it.getItemName(),
                    it.getCategory(),
                    it.getDescription(),
                    it.getLocation(),
                    it.getItemDate(),
                    it.getReportedBy(),
                    it.getStatus()
            });
        }
    }

    // =========================================================================
    // 5. SEARCH & FILTER PANEL
    // =========================================================================
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(UITheme.BG_LIGHT);
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Filter Card (Top)
        JPanel filterCard = UITheme.createCardPanel();
        filterCard.setLayout(new BorderLayout(0, 12));

        JLabel lblTitle = new JLabel("🔍 Search & Filter Items");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_DARK);

        // Filter Inputs Row
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        filterRow.setOpaque(false);

        txtSearchKeyword = UITheme.createTextField(14);
        txtSearchKeyword.setToolTipText("Enter keyword to match item name, description, location, or reporter");

        List<String> catOptions = new ArrayList<>();
        catOptions.add("All Categories");
        for (String c : CATEGORIES) catOptions.add(c);
        cmbSearchCategory = UITheme.createComboBox(catOptions.toArray(new String[0]));

        cmbSearchType = UITheme.createComboBox(new String[]{"All Types", "Lost", "Found"});
        cmbSearchStatus = UITheme.createComboBox(new String[]{"All Statuses", "Lost", "Found", "Returned", "Resolved"});

        JButton btnSearch = UITheme.createPrimaryButton("Search");
        btnSearch.addActionListener(e -> executeSearch());

        JButton btnReset = UITheme.createSecondaryButton("Reset");
        btnReset.addActionListener(e -> {
            txtSearchKeyword.setText("");
            cmbSearchCategory.setSelectedIndex(0);
            cmbSearchType.setSelectedIndex(0);
            cmbSearchStatus.setSelectedIndex(0);
            executeSearch();
        });

        // Trigger search on Enter in keyword box
        txtSearchKeyword.addActionListener(e -> executeSearch());

        filterRow.add(UITheme.createFormLabel("Keyword:"));
        filterRow.add(txtSearchKeyword);
        filterRow.add(UITheme.createFormLabel("Category:"));
        filterRow.add(cmbSearchCategory);
        filterRow.add(UITheme.createFormLabel("Type:"));
        filterRow.add(cmbSearchType);
        filterRow.add(UITheme.createFormLabel("Status:"));
        filterRow.add(cmbSearchStatus);
        filterRow.add(btnSearch);
        filterRow.add(btnReset);

        filterCard.add(lblTitle, BorderLayout.NORTH);
        filterCard.add(filterRow, BorderLayout.CENTER);

        // Results Card (Center)
        JPanel resultsCard = UITheme.createCardPanel();
        resultsCard.setLayout(new BorderLayout(0, 8));

        JPanel resultHeader = new JPanel(new BorderLayout());
        resultHeader.setOpaque(false);

        lblSearchResultCount = new JLabel("Showing all results");
        lblSearchResultCount.setFont(UITheme.FONT_BODY_BOLD);
        lblSearchResultCount.setForeground(UITheme.TEXT_MUTED);
        resultHeader.add(lblSearchResultCount, BorderLayout.WEST);

        String[] cols = {"ID", "Type", "Item Name", "Category", "Description", "Location", "Date", "Reported By", "Status"};
        searchTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable searchTable = new JTable(searchTableModel);
        UITheme.styleTable(searchTable);
        searchTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        searchTable.getColumnModel().getColumn(1).setPreferredWidth(75);
        searchTable.getColumnModel().getColumn(2).setPreferredWidth(170);
        searchTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        searchTable.getColumnModel().getColumn(4).setPreferredWidth(210);
        searchTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        searchTable.getColumnModel().getColumn(6).setPreferredWidth(90);
        searchTable.getColumnModel().getColumn(7).setPreferredWidth(110);
        searchTable.getColumnModel().getColumn(8).setPreferredWidth(85);

        JScrollPane scrollPane = new JScrollPane(searchTable);
        scrollPane.setBorder(new LineBorder(UITheme.BORDER_COLOR, 1, true));

        resultsCard.add(resultHeader, BorderLayout.NORTH);
        resultsCard.add(scrollPane, BorderLayout.CENTER);

        panel.add(filterCard, BorderLayout.NORTH);
        panel.add(resultsCard, BorderLayout.CENTER);

        return panel;
    }

    private void executeSearch() {
        String keyword = txtSearchKeyword.getText().trim();
        String cat = (String) cmbSearchCategory.getSelectedItem();
        String type = (String) cmbSearchType.getSelectedItem();
        String status = (String) cmbSearchStatus.getSelectedItem();

        List<Item> results = itemDAO.searchAndFilter(keyword, cat, type, status);

        searchTableModel.setRowCount(0);
        for (Item it : results) {
            searchTableModel.addRow(new Object[]{
                    it.getItemId(),
                    it.getItemType(),
                    it.getItemName(),
                    it.getCategory(),
                    it.getDescription(),
                    it.getLocation(),
                    it.getItemDate(),
                    it.getReportedBy(),
                    it.getStatus()
            });
        }

        lblSearchResultCount.setText("Found " + results.size() + " matching item" + (results.size() == 1 ? "" : "s"));
    }

    // =========================================================================
    // 6. MANAGE ITEMS PANEL (UPDATE, STATUS CHANGE, DELETE)
    // =========================================================================
    private JPanel createManagePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(UITheme.BG_LIGHT);
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel lblTitle = new JLabel("⚙️ Manage Reported Items");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_DARK);

        JLabel lblSub = new JLabel("Select an item from the table to edit its details, update its status, or delete it.");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_MUTED);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(lblTitle);
        titles.add(Box.createRigidArea(new Dimension(0, 3)));
        titles.add(lblSub);

        header.add(titles, BorderLayout.CENTER);

        // Split Area: Table on Top (60%), Edit Form at Bottom (40%)
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.setPreferredSize(new Dimension(0, 230));

        String[] cols = {"ID", "Type", "Item Name", "Category", "Location", "Date", "Reported By", "Status"};
        manageTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        manageTable = new JTable(manageTableModel);
        UITheme.styleTable(manageTable);
        manageTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        manageTable.getColumnModel().getColumn(1).setPreferredWidth(75);
        manageTable.getColumnModel().getColumn(2).setPreferredWidth(170);
        manageTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        manageTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        manageTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        manageTable.getColumnModel().getColumn(6).setPreferredWidth(110);
        manageTable.getColumnModel().getColumn(7).setPreferredWidth(90);

        // Selection Listener to populate form
        manageTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = manageTable.getSelectedRow();
                if (row != -1) {
                    int itemId = (int) manageTableModel.getValueAt(row, 0);
                    populateManageForm(itemId);
                }
            }
        });

        JScrollPane tableScroll = new JScrollPane(manageTable);
        tableScroll.setBorder(new LineBorder(UITheme.BORDER_COLOR, 1, true));
        tableCard.add(tableScroll, BorderLayout.CENTER);

        // Edit Form Card (Bottom)
        JPanel formCard = UITheme.createCardPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));

        JLabel lblFormTitle = new JLabel("✏️ Edit Selected Item Details");
        lblFormTitle.setFont(UITheme.FONT_SECTION);
        lblFormTitle.setForeground(UITheme.TEXT_DARK);
        lblFormTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtManageId = UITheme.createTextField(10);
        txtManageId.setEditable(false);
        txtManageId.setBackground(new Color(241, 245, 249));

        txtManageName = UITheme.createTextField(20);
        cmbManageCategory = UITheme.createComboBox(CATEGORIES);
        cmbManageType = UITheme.createComboBox(new String[]{"Lost", "Found"});
        cmbManageStatus = UITheme.createComboBox(new String[]{"Lost", "Found", "Returned", "Resolved"});
        txtManageLocation = UITheme.createTextField(20);
        txtManageDate = UITheme.createTextField(15);
        txtManageReportedBy = UITheme.createTextField(20);
        txtManageDesc = new JTextArea(2, 25);
        JScrollPane spManageDesc = UITheme.createTextAreaWithScroll(txtManageDesc, 2, 25);

        // Form Layout Grid
        JPanel formGrid = new JPanel(new GridLayout(4, 4, 12, 8));
        formGrid.setOpaque(false);
        formGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        formGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        formGrid.add(UITheme.createFormLabel("Item ID:"));
        formGrid.add(txtManageId);
        formGrid.add(UITheme.createFormLabel("Item Name:"));
        formGrid.add(txtManageName);

        formGrid.add(UITheme.createFormLabel("Category:"));
        formGrid.add(cmbManageCategory);
        formGrid.add(UITheme.createFormLabel("Type:"));
        formGrid.add(cmbManageType);

        formGrid.add(UITheme.createFormLabel("Status:"));
        formGrid.add(cmbManageStatus);
        formGrid.add(UITheme.createFormLabel("Location:"));
        formGrid.add(txtManageLocation);

        formGrid.add(UITheme.createFormLabel("Date:"));
        formGrid.add(txtManageDate);
        formGrid.add(UITheme.createFormLabel("Reported By:"));
        formGrid.add(txtManageReportedBy);

        // Description Row
        JPanel descRow = new JPanel(new BorderLayout(10, 0));
        descRow.setOpaque(false);
        descRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        descRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        JLabel lblDesc = UITheme.createFormLabel("Description:");
        lblDesc.setPreferredSize(new Dimension(80, 20));
        descRow.add(lblDesc, BorderLayout.WEST);
        descRow.add(spManageDesc, BorderLayout.CENTER);

        // Buttons Bar
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        btnBar.setOpaque(false);
        btnBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnUpdate = UITheme.createPrimaryButton("💾 Update Item");
        btnUpdate.addActionListener(e -> handleUpdateItem());

        JButton btnResolve = UITheme.createSuccessButton("✅ Mark as Returned / Resolved");
        btnResolve.addActionListener(e -> handleQuickStatusChange());

        JButton btnDelete = UITheme.createDangerButton("🗑️ Delete Report");
        btnDelete.addActionListener(e -> handleDeleteItem());

        JButton btnClear = UITheme.createSecondaryButton("Clear Selection");
        btnClear.addActionListener(e -> clearManageForm());

        btnBar.add(btnUpdate);
        btnBar.add(btnResolve);
        btnBar.add(btnDelete);
        btnBar.add(btnClear);

        formCard.add(lblFormTitle);
        formCard.add(Box.createRigidArea(new Dimension(0, 10)));
        formCard.add(formGrid);
        formCard.add(Box.createRigidArea(new Dimension(0, 8)));
        formCard.add(descRow);
        formCard.add(Box.createRigidArea(new Dimension(0, 12)));
        formCard.add(btnBar);

        // Combine into panel
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(tableCard, BorderLayout.NORTH);
        body.add(formCard, BorderLayout.CENTER);

        panel.add(header, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);

        return panel;
    }

    private void loadManageTable() {
        manageTableModel.setRowCount(0);
        List<Item> items = itemDAO.getAllItems();
        for (Item it : items) {
            manageTableModel.addRow(new Object[]{
                    it.getItemId(),
                    it.getItemType(),
                    it.getItemName(),
                    it.getCategory(),
                    it.getLocation(),
                    it.getItemDate(),
                    it.getReportedBy(),
                    it.getStatus()
            });
        }
    }

    private void populateManageForm(int itemId) {
        Item item = itemDAO.getItemById(itemId);
        if (item != null) {
            txtManageId.setText(String.valueOf(item.getItemId()));
            txtManageName.setText(item.getItemName());
            cmbManageCategory.setSelectedItem(item.getCategory());
            cmbManageType.setSelectedItem(item.getItemType());
            cmbManageStatus.setSelectedItem(item.getStatus());
            txtManageLocation.setText(item.getLocation());
            txtManageDate.setText(item.getItemDate());
            txtManageReportedBy.setText(item.getReportedBy());
            txtManageDesc.setText(item.getDescription() != null ? item.getDescription() : "");
        }
    }

    public void selectItemInManage(int itemId) {
        loadManageTable();
        for (int i = 0; i < manageTableModel.getRowCount(); i++) {
            if ((int) manageTableModel.getValueAt(i, 0) == itemId) {
                manageTable.setRowSelectionInterval(i, i);
                populateManageForm(itemId);
                break;
            }
        }
    }

    private void handleUpdateItem() {
        String idStr = txtManageId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please select an item from the table above to update.",
                    "No Item Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int itemId = Integer.parseInt(idStr);
        String name = txtManageName.getText().trim();
        String cat = (String) cmbManageCategory.getSelectedItem();
        String type = (String) cmbManageType.getSelectedItem();
        String status = (String) cmbManageStatus.getSelectedItem();
        String loc = txtManageLocation.getText().trim();
        String date = txtManageDate.getText().trim();
        String rep = txtManageReportedBy.getText().trim();
        String desc = txtManageDesc.getText().trim();

        if (name.isEmpty() || loc.isEmpty() || date.isEmpty() || rep.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Item Name, Location, Date, and Reporter cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Item item = new Item(itemId, type, name, cat, desc, loc, date, rep, status, currentUser.getUserId(), null);
        boolean success = itemDAO.updateItem(item);

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Item #" + itemId + " details updated successfully!",
                    "Update Successful", JOptionPane.INFORMATION_MESSAGE);
            refreshAllData();
            loadManageTable();
            populateManageForm(itemId);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to update item in database.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleQuickStatusChange() {
        String idStr = txtManageId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please select an item from the table above.",
                    "No Item Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int itemId = Integer.parseInt(idStr);
        String currentType = (String) cmbManageType.getSelectedItem();
        String newStatus = "Lost".equalsIgnoreCase(currentType) ? "Returned" : "Resolved";

        int confirm = JOptionPane.showConfirmDialog(this,
                "Change status of Item #" + itemId + " to '" + newStatus + "'?",
                "Confirm Status Change", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = itemDAO.updateStatus(itemId, newStatus);
            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Status updated to '" + newStatus + "' successfully!",
                        "Status Updated", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
                loadManageTable();
                populateManageForm(itemId);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to update status in database.",
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleDeleteItem() {
        String idStr = txtManageId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please select an item from the table above to delete.",
                    "No Item Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int itemId = Integer.parseInt(idStr);
        String name = txtManageName.getText().trim();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to permanently delete Item #" + itemId + " (" + name + ")?\nThis action cannot be undone.",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = itemDAO.deleteItem(itemId);
            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Item #" + itemId + " deleted successfully.",
                        "Deleted", JOptionPane.INFORMATION_MESSAGE);
                clearManageForm();
                refreshAllData();
                loadManageTable();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to delete item from database.",
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearManageForm() {
        txtManageId.setText("");
        txtManageName.setText("");
        cmbManageCategory.setSelectedIndex(0);
        cmbManageType.setSelectedIndex(0);
        cmbManageStatus.setSelectedIndex(0);
        txtManageLocation.setText("");
        txtManageDate.setText("");
        txtManageReportedBy.setText("");
        txtManageDesc.setText("");
        manageTable.clearSelection();
    }

    // =========================================================================
    // GENERAL HELPERS
    // =========================================================================
    private void refreshAllData() {
        refreshDashboard();
        loadViewAllTable();
        executeSearch();
        loadManageTable();
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log out, " + currentUser.getName() + "?",
                "Confirm Logout", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginFrame login = new LoginFrame();
                login.setVisible(true);
            });
        }
    }

    private String getTodayDateString() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }
}

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Desktop Swing GUI for the Complaint Registration and Tracking System.
 * Integrates directly with the OOP domain classes (User, Customer, Admin,
 * Complaint, ComplaintService, Priority, Status, ComplaintNotFoundException).
 */
public class ComplaintGUI extends JFrame {

    private static final Color BG_LIGHT = new Color(244, 247, 252);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color PRIMARY = new Color(79, 70, 229);
    private static final Color PRIMARY_DARK = new Color(55, 48, 163);
    private static final Color ACCENT_GREEN = new Color(16, 185, 129);
    private static final Color ACCENT_AMBER = new Color(245, 158, 11);
    private static final Color ACCENT_RED = new Color(239, 68, 68);
    private static final Color ACCENT_CYAN = new Color(6, 182, 212);
    private static final Color BORDER_COLOR = new Color(226, 232, 240);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 13);

    private final ComplaintService service;
    private User currentUser;

    private final CardLayout rootLayout = new CardLayout();
    private final JPanel rootPanel = new JPanel(rootLayout);

    // Auth components
    private JTextField loginUserField;
    private JPasswordField loginPassField;
    private JTextField regUserField;
    private JPasswordField regPassField;

    // Customer components
    private JLabel customerWelcomeLabel;
    private JComboBox<String> categoryBox;
    private JComboBox<Priority> priorityBox;
    private JTextArea descriptionArea;
    private JTextField trackIdField;
    private JTextArea trackResultArea;
    private JLabel stepRegLabel;
    private JLabel stepProgLabel;
    private JLabel stepResLabel;
    private DefaultTableModel customerTableModel;
    private JTable customerTable;

    // Admin components
    private JLabel adminWelcomeLabel;
    private JLabel kpiTotalValue;
    private JLabel kpiRegValue;
    private JLabel kpiProgValue;
    private JLabel kpiResValue;
    private JTextField adminSearchField;
    private JComboBox<String> adminStatusFilter;
    private DefaultTableModel adminTableModel;
    private JTable adminTable;
    private JTextField adminUpdateIdField;
    private JComboBox<Status> adminUpdateStatusBox;
    private JTextArea adminRemarksArea;

    public ComplaintGUI() {
        this.service = new ComplaintService();
        seedDemoData();

        setTitle("ComplaintHub - Java OOP Complaint Registration & Tracking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 740);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);

        rootPanel.add(buildAuthPanel(), "AUTH");
        rootPanel.add(buildCustomerPanel(), "CUSTOMER");
        rootPanel.add(buildAdminPanel(), "ADMIN");

        setContentPane(rootPanel);
        rootLayout.show(rootPanel, "AUTH");
    }

    /**
     * Populates the exact 5 sample customers and complaints from the project report
     * so the GUI is immediately testable while allowing new registrations and edits.
     */
    private void seedDemoData() {
        service.registerCustomer("dinesh", "dinesh123");
        service.registerCustomer("ram", "ram123");
        service.registerCustomer("sita", "sita123");
        service.registerCustomer("priya", "priya123");
        service.registerCustomer("raj", "raj123");

        Complaint c1 = service.fileComplaint("dinesh", "Service",
                "Internet connection is down since two days", Priority.HIGH);
        Complaint c2 = service.fileComplaint("ram", "Billing",
                "Charged twice for monthly bill", Priority.MEDIUM);
        Complaint c3 = service.fileComplaint("sita", "Product",
                "Received a damaged product", Priority.LOW);
        service.fileComplaint("priya", "Service",
                "Mobile network signal is very weak", Priority.MEDIUM);
        service.fileComplaint("raj", "Other",
                "Unable to update address in profile", Priority.LOW);

        try {
            service.updateComplaint(c1.getId(), Status.IN_PROGRESS, "Technician assigned");
            service.updateComplaint(c2.getId(), Status.RESOLVED, "Refund processed");
            service.updateComplaint(c3.getId(), Status.IN_PROGRESS, "Replacement being arranged");
        } catch (ComplaintNotFoundException ignored) {
            // Seeded IDs are guaranteed to exist
        }
    }

    // =========================================================================
    // 1. AUTHENTICATION VIEW (LOGIN & CUSTOMER REGISTRATION)
    // =========================================================================

    private JPanel buildAuthPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_LIGHT);

        // Top Header Banner
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_DARK);
        header.setBorder(new EmptyBorder(24, 32, 24, 32));

        JLabel title = new JLabel("COMPLAINT REGISTRATION & TRACKING SYSTEM");
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Java OOP Desktop GUI  |  Encapsulation, Inheritance, Abstraction, Polymorphism & Collections");
        subtitle.setFont(FONT_BODY);
        subtitle.setForeground(new Color(199, 210, 254));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(subtitle);
        header.add(titleBox, BorderLayout.WEST);

        wrapper.add(header, BorderLayout.NORTH);

        // Center Content Card
        JPanel centerContainer = new JPanel(new GridBagLayout());
        centerContainer.setBackground(BG_LIGHT);

        JPanel mainCard = new JPanel(new BorderLayout(0, 16));
        mainCard.setBackground(CARD_BG);
        mainCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(24, 28, 24, 28)
        ));
        mainCard.setPreferredSize(new Dimension(520, 440));

        JTabbedPane authTabs = new JTabbedPane();
        authTabs.setFont(FONT_BOLD);
        authTabs.addTab("Login", buildLoginForm());
        authTabs.addTab("Register as Customer", buildRegisterForm());
        mainCard.add(authTabs, BorderLayout.CENTER);

        // Quick Demo Login Bar
        JPanel quickPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        quickPanel.setBackground(new Color(248, 250, 252));
        quickPanel.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                "Quick Demo Accounts (1-Click Login)"
        ));

        String[][] demos = {
                {"dinesh", "dinesh123", "Dinesh (Customer)"},
                {"ram", "ram123", "Ram (Customer)"},
                {"sita", "sita123", "Sita (Customer)"},
                {"admin", "admin123", "Admin"}
        };
        for (String[] demo : demos) {
            JButton btn = createStyledButton(demo[2],
                    "admin".equals(demo[0]) ? ACCENT_RED : PRIMARY);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
            btn.addActionListener(e -> performLogin(demo[0], demo[1]));
            quickPanel.add(btn);
        }
        mainCard.add(quickPanel, BorderLayout.SOUTH);

        centerContainer.add(mainCard);
        wrapper.add(centerContainer, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildLoginForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(16, 12, 12, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        loginUserField = new JTextField(20);
        loginPassField = new JPasswordField(20);
        styleField(loginUserField);
        styleField(loginPassField);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createFieldLabel("Username (e.g. dinesh or admin)"), gbc);
        gbc.gridy = 1;
        panel.add(loginUserField, gbc);

        gbc.gridy = 2;
        panel.add(createFieldLabel("Password"), gbc);
        gbc.gridy = 3;
        panel.add(loginPassField, gbc);

        JButton loginBtn = createStyledButton("Login to Portal", PRIMARY);
        loginBtn.setPreferredSize(new Dimension(200, 38));
        loginBtn.addActionListener(e -> performLogin(
                loginUserField.getText().trim(),
                new String(loginPassField.getPassword()).trim()
        ));
        loginPassField.addActionListener(e -> loginBtn.doClick());

        gbc.gridy = 4;
        gbc.insets = new Insets(16, 6, 6, 6);
        panel.add(loginBtn, gbc);

        return panel;
    }

    private JPanel buildRegisterForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(16, 12, 12, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        regUserField = new JTextField(20);
        regPassField = new JPasswordField(20);
        styleField(regUserField);
        styleField(regPassField);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createFieldLabel("Choose Customer Username"), gbc);
        gbc.gridy = 1;
        panel.add(regUserField, gbc);

        gbc.gridy = 2;
        panel.add(createFieldLabel("Create Password"), gbc);
        gbc.gridy = 3;
        panel.add(regPassField, gbc);

        JButton regBtn = createStyledButton("Register Customer Account", ACCENT_GREEN);
        regBtn.setPreferredSize(new Dimension(200, 38));
        regBtn.addActionListener(e -> handleCustomerRegistration());

        gbc.gridy = 4;
        gbc.insets = new Insets(16, 6, 6, 6);
        panel.add(regBtn, gbc);

        return panel;
    }

    private void handleCustomerRegistration() {
        String name = regUserField.getText().trim();
        String pass = new String(regPassField.getPassword()).trim();

        if (name.isEmpty() || pass.isEmpty()) {
            showError("Username and password cannot be empty.");
            return;
        }
        if ("admin".equalsIgnoreCase(name)) {
            showError("Username 'admin' is reserved.");
            return;
        }

        service.registerCustomer(name, pass);
        JOptionPane.showMessageDialog(this,
                "Registration successful for '" + name + "'. You can now log in.",
                "Customer Registered", JOptionPane.INFORMATION_MESSAGE);
        regUserField.setText("");
        regPassField.setText("");
        loginUserField.setText(name);
        loginPassField.setText("");
    }

    private void performLogin(String name, String pass) {
        if (name.isEmpty() || pass.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        User user = service.login(name, pass);
        if (user == null) {
            showError("Invalid credentials. Please check your username and password.");
            return;
        }

        currentUser = user;
        loginPassField.setText("");

        if (user instanceof Admin) {
            adminWelcomeLabel.setText("Welcome, " + user.getName() + " [" + user.getRole() + "]");
            refreshAdminView();
            rootLayout.show(rootPanel, "ADMIN");
        } else {
            customerWelcomeLabel.setText("Welcome, " + user.getName() + " [" + user.getRole() + "]");
            refreshCustomerTable();
            clearTrackingDisplay();
            rootLayout.show(rootPanel, "CUSTOMER");
        }
    }

    // =========================================================================
    // 2. CUSTOMER DASHBOARD (FILE, TRACK BY ID, VIEW MY COMPLAINTS)
    // =========================================================================

    private JPanel buildCustomerPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG_LIGHT);

        customerWelcomeLabel = new JLabel("Welcome, Customer [CUSTOMER]");
        panel.add(buildTopBar(customerWelcomeLabel, false), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(16, 16));
        content.setBackground(BG_LIGHT);
        content.setBorder(new EmptyBorder(0, 20, 20, 20));

        // Left Column: File a Complaint Form
        JPanel fileCard = createCardPanel("File a New Complaint");
        fileCard.setPreferredSize(new Dimension(350, 0));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        categoryBox = new JComboBox<>(new String[]{"Billing", "Service", "Product", "Other"});
        categoryBox.setFont(FONT_BODY);

        priorityBox = new JComboBox<>(Priority.values());
        priorityBox.setSelectedItem(Priority.MEDIUM);
        priorityBox.setFont(FONT_BODY);

        descriptionArea = new JTextArea(6, 20);
        descriptionArea.setFont(FONT_BODY);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(8, 8, 8, 8)
        ));

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(createFieldLabel("Category"), gbc);
        gbc.gridy = 1;
        form.add(categoryBox, gbc);

        gbc.gridy = 2;
        form.add(createFieldLabel("Priority (Enum: LOW / MEDIUM / HIGH)"), gbc);
        gbc.gridy = 3;
        form.add(priorityBox, gbc);

        gbc.gridy = 4;
        form.add(createFieldLabel("Complaint Description"), gbc);
        gbc.gridy = 5;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        form.add(new JScrollPane(descriptionArea), gbc);

        JButton submitBtn = createStyledButton("Submit Complaint", ACCENT_GREEN);
        submitBtn.setPreferredSize(new Dimension(200, 38));
        submitBtn.addActionListener(e -> handleFileComplaint());
        gbc.gridy = 6;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(14, 0, 0, 0);
        form.add(submitBtn, gbc);

        fileCard.add(form, BorderLayout.CENTER);
        content.add(fileCard, BorderLayout.WEST);

        // Right Column: Split between Track by ID & My Complaints Table
        JPanel rightColumn = new JPanel(new BorderLayout(0, 16));
        rightColumn.setBackground(BG_LIGHT);

        // Track by ID Card
        JPanel trackCard = createCardPanel("Track Complaint by ID (Tests ComplaintNotFoundException)");
        JPanel trackTop = new JPanel(new BorderLayout(10, 0));
        trackTop.setBackground(CARD_BG);

        trackIdField = new JTextField();
        styleField(trackIdField);
        trackIdField.setToolTipText("Enter Complaint ID (e.g. 1001, 1002, or 9999)");

        JButton trackBtn = createStyledButton("Track Ticket", PRIMARY);
        trackBtn.addActionListener(e -> handleTrackComplaint());
        trackIdField.addActionListener(e -> trackBtn.doClick());

        trackTop.add(trackIdField, BorderLayout.CENTER);
        trackTop.add(trackBtn, BorderLayout.EAST);

        // Visual 3-Step Status Stepper
        JPanel stepperPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        stepperPanel.setBackground(CARD_BG);
        stepperPanel.setBorder(new EmptyBorder(12, 0, 8, 0));
        stepRegLabel = createStepBadge("1. REGISTERED");
        stepProgLabel = createStepBadge("2. IN_PROGRESS");
        stepResLabel = createStepBadge("3. RESOLVED");
        stepperPanel.add(stepRegLabel);
        stepperPanel.add(stepProgLabel);
        stepperPanel.add(stepResLabel);

        trackResultArea = new JTextArea(7, 40);
        trackResultArea.setEditable(false);
        trackResultArea.setFont(FONT_MONO);
        trackResultArea.setBackground(new Color(15, 23, 42));
        trackResultArea.setForeground(new Color(226, 232, 240));
        trackResultArea.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel trackBody = new JPanel(new BorderLayout(0, 8));
        trackBody.setBackground(CARD_BG);
        trackBody.add(trackTop, BorderLayout.NORTH);
        trackBody.add(stepperPanel, BorderLayout.CENTER);
        trackBody.add(new JScrollPane(trackResultArea), BorderLayout.SOUTH);
        trackCard.add(trackBody, BorderLayout.CENTER);

        // My Complaints Table Card
        JPanel tableCard = createCardPanel("My Registered Complaints (Double-click row to track)");
        String[] cols = {"ID", "Category", "Description", "Priority", "Date Filed", "Status", "Remarks"};
        customerTableModel = createReadOnlyModel(cols);
        customerTable = createStyledTable(customerTableModel, 3, 5);
        customerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && customerTable.getSelectedRow() != -1) {
                int row = customerTable.getSelectedRow();
                String idVal = customerTableModel.getValueAt(row, 0).toString();
                trackIdField.setText(idVal);
                displayTrackedComplaint(Integer.parseInt(idVal));
            }
        });
        tableCard.add(new JScrollPane(customerTable), BorderLayout.CENTER);

        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, trackCard, tableCard);
        rightSplit.setResizeWeight(0.48);
        rightSplit.setDividerSize(8);
        rightSplit.setBorder(null);
        rightSplit.setBackground(BG_LIGHT);
        rightColumn.add(rightSplit, BorderLayout.CENTER);

        content.add(rightColumn, BorderLayout.CENTER);
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private void handleFileComplaint() {
        String category = (String) categoryBox.getSelectedItem();
        Priority priority = (Priority) priorityBox.getSelectedItem();
        String desc = descriptionArea.getText().trim();

        if (desc.isEmpty()) {
            showError("Please enter a complaint description.");
            return;
        }

        Complaint c = service.fileComplaint(currentUser.getName(), category, desc, priority);
        descriptionArea.setText("");
        refreshCustomerTable();
        trackIdField.setText(String.valueOf(c.getId()));
        displayTrackedComplaint(c.getId());

        JOptionPane.showMessageDialog(this,
                "Complaint registered successfully!\nYour Complaint ID is: " + c.getId(),
                "Complaint Registered", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleTrackComplaint() {
        String raw = trackIdField.getText().trim();
        try {
            int id = Integer.parseInt(raw);
            displayTrackedComplaint(id);
        } catch (NumberFormatException ex) {
            showError("Please enter a valid numeric Complaint ID.");
        }
    }

    private void displayTrackedComplaint(int id) {
        try {
            Complaint c = service.findById(id);
            trackResultArea.setForeground(new Color(167, 243, 208));
            trackResultArea.setText(c.toString());
            updateStepperBadges(c.getStatus());
        } catch (ComplaintNotFoundException ex) {
            trackResultArea.setForeground(new Color(252, 165, 165));
            trackResultArea.setText("ERROR: " + ex.getMessage());
            resetStepperBadges();
            showError(ex.getMessage());
        }
    }

    private void clearTrackingDisplay() {
        trackIdField.setText("");
        trackResultArea.setForeground(new Color(148, 163, 184));
        trackResultArea.setText("Enter a Complaint ID above or select a row from 'My Registered Complaints' to track status.");
        resetStepperBadges();
    }

    private void refreshCustomerTable() {
        customerTableModel.setRowCount(0);
        if (currentUser == null) return;
        List<Complaint> list = service.getByCustomer(currentUser.getName());
        for (Complaint c : list) {
            customerTableModel.addRow(new Object[]{
                    c.getId(),
                    c.getCategory(),
                    c.getDescription(),
                    c.getPriority(),
                    c.getDateFiled(),
                    c.getStatus(),
                    c.getRemarks()
            });
        }
    }

    // =========================================================================
    // 3. ADMIN DASHBOARD (VIEW ALL, FILTER, UPDATE STATUS & REMARKS, SUMMARY)
    // =========================================================================

    private JPanel buildAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(BG_LIGHT);

        adminWelcomeLabel = new JLabel("Welcome, admin [ADMIN]");
        panel.add(buildTopBar(adminWelcomeLabel, true), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(16, 16));
        body.setBackground(BG_LIGHT);
        body.setBorder(new EmptyBorder(0, 20, 20, 20));

        // Top KPI Cards
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setBackground(BG_LIGHT);
        kpiTotalValue = new JLabel("0");
        kpiRegValue = new JLabel("0");
        kpiProgValue = new JLabel("0");
        kpiResValue = new JLabel("0");

        kpiRow.add(createKpiCard("TOTAL COMPLAINTS", kpiTotalValue, PRIMARY));
        kpiRow.add(createKpiCard("REGISTERED", kpiRegValue, ACCENT_CYAN));
        kpiRow.add(createKpiCard("IN_PROGRESS", kpiProgValue, ACCENT_AMBER));
        kpiRow.add(createKpiCard("RESOLVED", kpiResValue, ACCENT_GREEN));
        body.add(kpiRow, BorderLayout.NORTH);

        // Center: Master Table + Filter Bar
        JPanel tableCard = createCardPanel("All Registered Complaints (LinkedHashMap Repository)");
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterBar.setBackground(CARD_BG);

        adminSearchField = new JTextField(18);
        styleField(adminSearchField);
        adminSearchField.setToolTipText("Search by ID, Customer, Category, or Description");
        adminSearchField.addActionListener(e -> refreshAdminTable());

        adminStatusFilter = new JComboBox<>(new String[]{"ALL", "REGISTERED", "IN_PROGRESS", "RESOLVED"});
        adminStatusFilter.setFont(FONT_BODY);
        adminStatusFilter.addActionListener(e -> refreshAdminTable());

        JButton filterBtn = createStyledButton("Filter / Search", PRIMARY);
        filterBtn.addActionListener(e -> refreshAdminTable());

        filterBar.add(new JLabel("Search:"));
        filterBar.add(adminSearchField);
        filterBar.add(new JLabel("Status:"));
        filterBar.add(adminStatusFilter);
        filterBar.add(filterBtn);

        String[] cols = {"ID", "Customer", "Category", "Description", "Priority", "Date Filed", "Status", "Remarks"};
        adminTableModel = createReadOnlyModel(cols);
        adminTable = createStyledTable(adminTableModel, 4, 6);
        adminTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && adminTable.getSelectedRow() != -1) {
                int row = adminTable.getSelectedRow();
                adminUpdateIdField.setText(adminTableModel.getValueAt(row, 0).toString());
                adminUpdateStatusBox.setSelectedItem(adminTableModel.getValueAt(row, 6));
                adminRemarksArea.setText(String.valueOf(adminTableModel.getValueAt(row, 7)));
            }
        });

        JPanel tableWrapper = new JPanel(new BorderLayout(0, 8));
        tableWrapper.setBackground(CARD_BG);
        tableWrapper.add(filterBar, BorderLayout.NORTH);
        tableWrapper.add(new JScrollPane(adminTable), BorderLayout.CENTER);
        tableCard.add(tableWrapper, BorderLayout.CENTER);

        // Right Column: Update Complaint Status Panel
        JPanel updateCard = createCardPanel("Update Complaint Status");
        updateCard.setPreferredSize(new Dimension(320, 0));

        JPanel updateForm = new JPanel(new GridBagLayout());
        updateForm.setBackground(CARD_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        adminUpdateIdField = new JTextField();
        styleField(adminUpdateIdField);

        adminUpdateStatusBox = new JComboBox<>(Status.values());
        adminUpdateStatusBox.setFont(FONT_BODY);

        adminRemarksArea = new JTextArea(5, 20);
        adminRemarksArea.setFont(FONT_BODY);
        adminRemarksArea.setLineWrap(true);
        adminRemarksArea.setWrapStyleWord(true);
        adminRemarksArea.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(8, 8, 8, 8)
        ));

        gbc.gridx = 0; gbc.gridy = 0;
        updateForm.add(createFieldLabel("Complaint ID (select row or type ID)"), gbc);
        gbc.gridy = 1;
        updateForm.add(adminUpdateIdField, gbc);

        gbc.gridy = 2;
        updateForm.add(createFieldLabel("New Status (Status Enum)"), gbc);
        gbc.gridy = 3;
        updateForm.add(adminUpdateStatusBox, gbc);

        gbc.gridy = 4;
        updateForm.add(createFieldLabel("Admin Remarks"), gbc);
        gbc.gridy = 5;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        updateForm.add(new JScrollPane(adminRemarksArea), gbc);

        JButton updateBtn = createStyledButton("Update Status & Remarks", PRIMARY);
        updateBtn.setPreferredSize(new Dimension(200, 38));
        updateBtn.addActionListener(e -> handleAdminUpdate());
        gbc.gridy = 6;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(12, 0, 0, 0);
        updateForm.add(updateBtn, gbc);

        updateCard.add(updateForm, BorderLayout.CENTER);

        body.add(tableCard, BorderLayout.CENTER);
        body.add(updateCard, BorderLayout.EAST);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private void handleAdminUpdate() {
        String rawId = adminUpdateIdField.getText().trim();
        int id;
        try {
            id = Integer.parseInt(rawId);
        } catch (NumberFormatException ex) {
            showError("Please enter a valid numeric Complaint ID.");
            return;
        }

        Status newStatus = (Status) adminUpdateStatusBox.getSelectedItem();
        String remarks = adminRemarksArea.getText().trim();
        if (remarks.isEmpty()) {
            remarks = "Updated by admin";
        }

        try {
            service.updateComplaint(id, newStatus, remarks);
            refreshAdminView();
            JOptionPane.showMessageDialog(this,
                    "Complaint #" + id + " updated successfully to " + newStatus + ".",
                    "Update Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (ComplaintNotFoundException ex) {
            showError(ex.getMessage());
        }
    }

    private void showSummaryReportDialog() {
        StringBuilder sb = new StringBuilder();
        sb.append("====== SUMMARY REPORT ======\n");
        sb.append(String.format("Total Complaints : %d%n", service.getAll().size()));
        sb.append("----------------------------\n");
        for (Status s : Status.values()) {
            sb.append(String.format("%-15s  : %d%n", s.name(), service.countByStatus(s)));
        }
        sb.append("============================");

        JTextArea area = new JTextArea(sb.toString());
        area.setFont(FONT_MONO);
        area.setEditable(false);
        area.setBackground(new Color(15, 23, 42));
        area.setForeground(new Color(103, 232, 249));
        area.setBorder(new EmptyBorder(14, 16, 14, 16));

        JOptionPane.showMessageDialog(this, area, "Admin Summary Report", JOptionPane.PLAIN_MESSAGE);
    }

    private void refreshAdminView() {
        kpiTotalValue.setText(String.valueOf(service.getAll().size()));
        kpiRegValue.setText(String.valueOf(service.countByStatus(Status.REGISTERED)));
        kpiProgValue.setText(String.valueOf(service.countByStatus(Status.IN_PROGRESS)));
        kpiResValue.setText(String.valueOf(service.countByStatus(Status.RESOLVED)));
        refreshAdminTable();
    }

    private void refreshAdminTable() {
        adminTableModel.setRowCount(0);
        String query = adminSearchField.getText().trim().toLowerCase();
        String statusFilter = (String) adminStatusFilter.getSelectedItem();

        for (Complaint c : service.getAll()) {
            if (!"ALL".equals(statusFilter) && !c.getStatus().name().equals(statusFilter)) {
                continue;
            }
            if (!query.isEmpty()) {
                boolean matches = String.valueOf(c.getId()).contains(query)
                        || c.getCustomerName().toLowerCase().contains(query)
                        || c.getCategory().toLowerCase().contains(query)
                        || c.getDescription().toLowerCase().contains(query);
                if (!matches) continue;
            }
            adminTableModel.addRow(new Object[]{
                    c.getId(),
                    c.getCustomerName(),
                    c.getCategory(),
                    c.getDescription(),
                    c.getPriority(),
                    c.getDateFiled(),
                    c.getStatus(),
                    c.getRemarks()
            });
        }
    }

    // =========================================================================
    // 4. SHARED UI HELPERS & RENDERERS
    // =========================================================================

    private JPanel buildTopBar(JLabel welcomeLabel, boolean isAdmin) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(PRIMARY_DARK);
        bar.setBorder(new EmptyBorder(14, 24, 14, 24));

        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        welcomeLabel.setForeground(Color.WHITE);
        bar.add(welcomeLabel, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        if (isAdmin) {
            JButton summaryBtn = createStyledButton("Summary Report", ACCENT_CYAN);
            summaryBtn.addActionListener(e -> showSummaryReportDialog());
            actions.add(summaryBtn);
        }

        JButton logoutBtn = createStyledButton("Logout", ACCENT_RED);
        logoutBtn.addActionListener(e -> {
            currentUser = null;
            rootLayout.show(rootPanel, "AUTH");
        });
        actions.add(logoutBtn);

        bar.add(actions, BorderLayout.EAST);
        return bar;
    }

    private JPanel createCardPanel(String title) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(16, 16, 16, 16)
        ));

        JLabel header = new JLabel(title);
        header.setFont(FONT_HEADING);
        header.setForeground(TEXT_DARK);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(0, 0, 8, 0)
        ));
        card.add(header, BorderLayout.NORTH);
        return card;
    }

    private JPanel createKpiCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER_COLOR, 1),
                        new EmptyBorder(12, 16, 12, 16)
                )
        ));

        JLabel title = new JLabel(label);
        title.setFont(new Font("Segoe UI", Font.BOLD, 11));
        title.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(TEXT_DARK);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JLabel createStepBadge(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setBackground(new Color(241, 245, 249));
        label.setForeground(TEXT_MUTED);
        label.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(6, 8, 6, 8)
        ));
        return label;
    }

    private void resetStepperBadges() {
        JLabel[] steps = {stepRegLabel, stepProgLabel, stepResLabel};
        for (JLabel s : steps) {
            s.setBackground(new Color(241, 245, 249));
            s.setForeground(TEXT_MUTED);
        }
    }

    private void updateStepperBadges(Status status) {
        resetStepperBadges();
        if (status == Status.REGISTERED) {
            highlightBadge(stepRegLabel, ACCENT_CYAN);
        } else if (status == Status.IN_PROGRESS) {
            highlightBadge(stepRegLabel, ACCENT_GREEN);
            highlightBadge(stepProgLabel, ACCENT_AMBER);
        } else if (status == Status.RESOLVED) {
            highlightBadge(stepRegLabel, ACCENT_GREEN);
            highlightBadge(stepProgLabel, ACCENT_GREEN);
            highlightBadge(stepResLabel, ACCENT_GREEN);
        }
    }

    private void highlightBadge(JLabel badge, Color bg) {
        badge.setBackground(bg);
        badge.setForeground(Color.WHITE);
    }

    private DefaultTableModel createReadOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createStyledTable(DefaultTableModel model, int priorityCol, int statusCol) {
        JTable table = new JTable(model);
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.getTableHeader().setForeground(TEXT_DARK);
        table.setGridColor(BORDER_COLOR);

        table.getColumnModel().getColumn(0).setMaxWidth(65);
        table.getColumnModel().getColumn(priorityCol).setCellRenderer(new BadgeRenderer());
        table.getColumnModel().getColumn(statusCol).setCellRenderer(new BadgeRenderer());
        return table;
    }

    private static class BadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 11));

            if (!isSelected && value != null) {
                String val = value.toString();
                if ("HIGH".equals(val)) {
                    c.setBackground(new Color(254, 226, 226));
                    c.setForeground(new Color(185, 28, 28));
                } else if ("MEDIUM".equals(val) || "IN_PROGRESS".equals(val)) {
                    c.setBackground(new Color(254, 243, 199));
                    c.setForeground(new Color(180, 83, 9));
                } else if ("LOW".equals(val) || "RESOLVED".equals(val)) {
                    c.setBackground(new Color(209, 250, 229));
                    c.setForeground(new Color(4, 120, 87));
                } else if ("REGISTERED".equals(val)) {
                    c.setBackground(new Color(207, 250, 254));
                    c.setForeground(new Color(14, 116, 144));
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(TEXT_DARK);
                }
            }
            return c;
        }
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? bg.darker() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        return btn;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BOLD);
        label.setForeground(TEXT_DARK);
        return label;
    }

    private void styleField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel
        }
        SwingUtilities.invokeLater(() -> {
            ComplaintGUI gui = new ComplaintGUI();
            gui.setVisible(true);
        });
    }
}

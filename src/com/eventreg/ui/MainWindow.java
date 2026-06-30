package com.eventreg.ui;

import com.eventreg.db.DatabaseManager;
import com.eventreg.exception.EventRegistrationException;
import com.eventreg.model.Event;
import com.eventreg.model.Participant;
import com.eventreg.model.Registration;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Main application window for the Event Registration System.
 * Inherits from JFrame (OOP Inheritance).
 */
public class MainWindow extends JFrame {
    private DatabaseManager dbManager;

    // Styling Constants
    private final Color PRIMARY_COLOR = new Color(44, 62, 80);    // Slate Blue
    private final Color ACCENT_COLOR = new Color(52, 152, 219);    // Bright Blue
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);    // Emerald Green
    private final Color BG_COLOR = new Color(245, 246, 250);       // Light Gray background
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    private final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 12);

    // Tab 1: Participant Registration Components
    private JTextField txtPartName;
    private JTextField txtPartEmail;
    private JTextField txtPartPhone;
    private JSpinner spinPartAge;
    private JTable tblParticipants;
    private DefaultTableModel modelParticipants;

    // Tab 2: Event Booking Components
    private JComboBox<ParticipantComboItem> comboBookParticipants;
    private JComboBox<EventComboItem> comboBookEvents;
    private JTextArea txtBookEventDetails;
    private JLabel lblBookingReceipt;

    // Tab 3: Participant Details & Registrations
    private JComboBox<ParticipantComboItem> comboSearchParticipant;
    private JLabel lblSearchPartName;
    private JLabel lblSearchPartEmail;
    private JLabel lblSearchPartPhone;
    private JLabel lblSearchPartAge;
    private JTable tblPartEvents;
    private DefaultTableModel modelPartEvents;
    private JTable tblAllRegistrations;
    private DefaultTableModel modelAllRegistrations;

    // Tab 4: Event Management Components
    private JTextField txtEvName;
    private JTextArea txtEvDesc;
    private JTextField txtEvDate;
    private JSpinner spinEvCapacity;
    private JTextField txtEvFee;
    private JTable tblEvents;
    private DefaultTableModel modelEvents;

    public MainWindow() {
        try {
            dbManager = DatabaseManager.getInstance();
        } catch (EventRegistrationException e) {
            JOptionPane.showMessageDialog(null, 
                    "Failed to initialize SQLite Database:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        initializeUI();
        refreshAllData();
    }

    private void initializeUI() {
        setTitle("Event Registration System");
        setSize(950, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);

        // Main Layout
        setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 15));
        JLabel titleLabel = new JLabel("EVENT REGISTRATION SYSTEM");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(HEADER_FONT);
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Tabbed Pane Setup
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(TITLE_FONT);
        tabbedPane.setBackground(Color.WHITE);

        // Add Tabs
        tabbedPane.addTab("Register Participant", createParticipantTab());
        tabbedPane.addTab("Book Event", createBookingTab());
        tabbedPane.addTab("View Participant Details", createParticipantDetailsTab());
        tabbedPane.addTab("Manage Events", createEventsTab());

        add(tabbedPane, BorderLayout.CENTER);

        // Footer status bar
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        statusPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        statusPanel.setBackground(Color.WHITE);
        JLabel statusLabel = new JLabel("Connected to local SQLite Database: event_registration.db");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        statusPanel.add(statusLabel);
        add(statusPanel, BorderLayout.SOUTH);
    }

    // --- Tab 1 Creation ---
    private JPanel createParticipantTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Form Panel (Left)
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY), 
                "New Participant Form", TitledBorder.LEFT, TitledBorder.TOP, TITLE_FONT, PRIMARY_COLOR));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Name
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblName = new JLabel("Full Name (Letters & Spaces):");
        lblName.setFont(LABEL_FONT);
        formPanel.add(lblName, gbc);

        gbc.gridx = 1;
        txtPartName = new JTextField(15);
        txtPartName.setForeground(new Color(33, 33, 33));
        formPanel.add(txtPartName, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblEmail = new JLabel("Email (name@email.com):");
        lblEmail.setFont(LABEL_FONT);
        formPanel.add(lblEmail, gbc);

        gbc.gridx = 1;
        txtPartEmail = new JTextField(15);
        txtPartEmail.setForeground(new Color(33, 33, 33));
        formPanel.add(txtPartEmail, gbc);

        // Phone
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblPhone = new JLabel("Phone Number (10 Digits):");
        lblPhone.setFont(LABEL_FONT);
        formPanel.add(lblPhone, gbc);

        gbc.gridx = 1;
        txtPartPhone = new JTextField(15);
        txtPartPhone.setForeground(new Color(33, 33, 33));
        formPanel.add(txtPartPhone, gbc);

        // Age
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblAge = new JLabel("Age:");
        lblAge.setFont(LABEL_FONT);
        formPanel.add(lblAge, gbc);

        gbc.gridx = 1;
        spinPartAge = new JSpinner(new SpinnerNumberModel(18, 1, 120, 1));
        formPanel.add(spinPartAge, gbc);

        // Submit Button
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        JButton btnRegister = new JButton("Register Participant");
        styleButton(btnRegister, SUCCESS_COLOR);
        btnRegister.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleParticipantRegistration();
            }
        });
        formPanel.add(btnRegister, gbc);

        // Table Panel (Right)
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "Registered Participants List", TitledBorder.LEFT, TitledBorder.TOP, TITLE_FONT, PRIMARY_COLOR));

        String[] columns = {"ID", "Name", "Email", "Phone", "Age"};
        modelParticipants = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblParticipants = new JTable(modelParticipants);
        styleTable(tblParticipants);
        
        JScrollPane scrollPane = new JScrollPane(tblParticipants);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        panel.add(formPanel, BorderLayout.WEST);
        panel.add(tablePanel, BorderLayout.CENTER);
        return panel;
    }

    // --- Tab 2 Creation ---
    private JPanel createBookingTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Form Box Panel (Top/Center Left)
        JPanel bookingPanel = new JPanel(new GridBagLayout());
        bookingPanel.setBackground(Color.WHITE);
        bookingPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "Event Booking Details", TitledBorder.LEFT, TitledBorder.TOP, TITLE_FONT, PRIMARY_COLOR));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Select Participant
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblSelectPart = new JLabel("Select Participant:");
        lblSelectPart.setFont(LABEL_FONT);
        bookingPanel.add(lblSelectPart, gbc);

        gbc.gridx = 1;
        comboBookParticipants = new JComboBox<>();
        comboBookParticipants.setFont(LABEL_FONT);
        bookingPanel.add(comboBookParticipants, gbc);

        // Select Event
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblSelectEv = new JLabel("Select Event:");
        lblSelectEv.setFont(LABEL_FONT);
        bookingPanel.add(lblSelectEv, gbc);

        gbc.gridx = 1;
        comboBookEvents = new JComboBox<>();
        comboBookEvents.setFont(LABEL_FONT);
        comboBookEvents.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateBookingEventDetails();
            }
        });
        bookingPanel.add(comboBookEvents, gbc);

        // Event Description / Price Display Area
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblDetails = new JLabel("Event Details:");
        lblDetails.setFont(LABEL_FONT);
        bookingPanel.add(lblDetails, gbc);

        gbc.gridx = 1;
        txtBookEventDetails = new JTextArea(4, 25);
        txtBookEventDetails.setForeground(new Color(33, 33, 33));
        txtBookEventDetails.setEditable(false);
        txtBookEventDetails.setLineWrap(true);
        txtBookEventDetails.setWrapStyleWord(true);
        txtBookEventDetails.setBackground(new Color(240, 244, 248));
        txtBookEventDetails.setFont(LABEL_FONT);
        txtBookEventDetails.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        bookingPanel.add(new JScrollPane(txtBookEventDetails), gbc);

        // Submit Button
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        JButton btnBook = new JButton("Confirm Registration & Generate ID");
        styleButton(btnBook, ACCENT_COLOR);
        btnBook.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleEventBooking();
            }
        });
        bookingPanel.add(btnBook, gbc);

        // Registration Receipt display panel (Right)
        JPanel receiptPanel = new JPanel(new BorderLayout());
        receiptPanel.setBackground(Color.WHITE);
        receiptPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "Latest Booking Receipt", TitledBorder.LEFT, TitledBorder.TOP, TITLE_FONT, PRIMARY_COLOR));

        lblBookingReceipt = new JLabel("<html><body style='text-align: center; margin: 30px; font-family: Segoe UI;'>" +
                "<h3 style='color:#7f8c8d;'>NO ACTIVE BOOKING</h3>" +
                "<p style='color:#95a5a6;'>Select a participant and an event above to complete registration.</p>" +
                "</body></html>", SwingConstants.CENTER);
        lblBookingReceipt.setBorder(BorderFactory.createDashedBorder(Color.LIGHT_GRAY, 2, 4, 2, false));
        receiptPanel.add(lblBookingReceipt, BorderLayout.CENTER);

        panel.add(bookingPanel, BorderLayout.WEST);
        panel.add(receiptPanel, BorderLayout.CENTER);
        return panel;
    }

    // --- Tab 3 Creation ---
    private JPanel createParticipantDetailsTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Top Search Pane
        JPanel topSearchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topSearchPanel.setBackground(Color.WHITE);
        topSearchPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        JLabel lblSearch = new JLabel("Select Participant to View Details:");
        lblSearch.setFont(TITLE_FONT);
        topSearchPanel.add(lblSearch);

        comboSearchParticipant = new JComboBox<>();
        comboSearchParticipant.setFont(LABEL_FONT);
        comboSearchParticipant.setPreferredSize(new Dimension(300, 25));
        comboSearchParticipant.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadParticipantDetails();
            }
        });
        topSearchPanel.add(comboSearchParticipant);
        panel.add(topSearchPanel, BorderLayout.NORTH);

        // Center Panel: Details on left, Registrations list on right
        JPanel mainCenterPanel = new JPanel(new GridLayout(1, 2, 15, 15));
        mainCenterPanel.setBackground(BG_COLOR);

        // Left Panel: Participant Profile Details
        JPanel profilePanel = new JPanel(new GridBagLayout());
        profilePanel.setBackground(Color.WHITE);
        profilePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "Participant Profile Summary", TitledBorder.LEFT, TitledBorder.TOP, TITLE_FONT, PRIMARY_COLOR));
        GridBagConstraints pGbc = new GridBagConstraints();
        pGbc.anchor = GridBagConstraints.WEST;
        pGbc.insets = new Insets(12, 15, 12, 15);

        // Fields
        pGbc.gridx = 0; pGbc.gridy = 0;
        profilePanel.add(new JLabel("<html><b>Name:</b></html>"), pGbc);
        pGbc.gridx = 1;
        lblSearchPartName = new JLabel("N/A");
        profilePanel.add(lblSearchPartName, pGbc);

        pGbc.gridx = 0; pGbc.gridy = 1;
        profilePanel.add(new JLabel("<html><b>Email:</b></html>"), pGbc);
        pGbc.gridx = 1;
        lblSearchPartEmail = new JLabel("N/A");
        profilePanel.add(lblSearchPartEmail, pGbc);

        pGbc.gridx = 0; pGbc.gridy = 2;
        profilePanel.add(new JLabel("<html><b>Phone:</b></html>"), pGbc);
        pGbc.gridx = 1;
        lblSearchPartPhone = new JLabel("N/A");
        profilePanel.add(lblSearchPartPhone, pGbc);

        pGbc.gridx = 0; pGbc.gridy = 3;
        profilePanel.add(new JLabel("<html><b>Age:</b></html>"), pGbc);
        pGbc.gridx = 1;
        lblSearchPartAge = new JLabel("N/A");
        profilePanel.add(lblSearchPartAge, pGbc);

        mainCenterPanel.add(profilePanel);

        // Right Panel: Registrations for selected participant
        JPanel partEventsPanel = new JPanel(new BorderLayout());
        partEventsPanel.setBackground(Color.WHITE);
        partEventsPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "Registered Events & IDs", TitledBorder.LEFT, TitledBorder.TOP, TITLE_FONT, PRIMARY_COLOR));

        String[] colsPartEvents = {"Reg ID", "Event Name", "Event Date", "Fee Charged"};
        modelPartEvents = new DefaultTableModel(colsPartEvents, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblPartEvents = new JTable(modelPartEvents);
        styleTable(tblPartEvents);
        partEventsPanel.add(new JScrollPane(tblPartEvents), BorderLayout.CENTER);

        mainCenterPanel.add(partEventsPanel);
        panel.add(mainCenterPanel, BorderLayout.CENTER);

        // Bottom Panel: All Registrations across system (Audit list)
        JPanel allRegPanel = new JPanel(new BorderLayout());
        allRegPanel.setBackground(Color.WHITE);
        allRegPanel.setPreferredSize(new Dimension(0, 200));
        allRegPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "All Registrations System Log", TitledBorder.LEFT, TitledBorder.TOP, TITLE_FONT, PRIMARY_COLOR));

        String[] colsAllReg = {"Reg ID", "Participant Name", "Event Name", "Date Booked", "Fee"};
        modelAllRegistrations = new DefaultTableModel(colsAllReg, 0) {
            @Override
            public boolean isCellEditable(int idx, int col) { return false; }
        };
        tblAllRegistrations = new JTable(modelAllRegistrations);
        styleTable(tblAllRegistrations);
        allRegPanel.add(new JScrollPane(tblAllRegistrations), BorderLayout.CENTER);

        panel.add(allRegPanel, BorderLayout.SOUTH);
        return panel;
    }

    // --- Tab 4 Creation ---
    private JPanel createEventsTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "New Event Form", TitledBorder.LEFT, TitledBorder.TOP, TITLE_FONT, PRIMARY_COLOR));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Name
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblEvName = new JLabel("Event Name:");
        lblEvName.setFont(LABEL_FONT);
        formPanel.add(lblEvName, gbc);

        gbc.gridx = 1;
        txtEvName = new JTextField(15);
        txtEvName.setForeground(new Color(33, 33, 33));
        formPanel.add(txtEvName, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblEvDesc = new JLabel("Description:");
        lblEvDesc.setFont(LABEL_FONT);
        formPanel.add(lblEvDesc, gbc);

        gbc.gridx = 1;
        txtEvDesc = new JTextArea(3, 15);
        txtEvDesc.setForeground(new Color(33, 33, 33));
        txtEvDesc.setFont(LABEL_FONT);
        txtEvDesc.setLineWrap(true);
        txtEvDesc.setWrapStyleWord(true);
        txtEvDesc.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        formPanel.add(new JScrollPane(txtEvDesc), gbc);

        // Date
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblEvDate = new JLabel("Date (YYYY-MM-DD):");
        lblEvDate.setFont(LABEL_FONT);
        formPanel.add(lblEvDate, gbc);

        gbc.gridx = 1;
        txtEvDate = new JTextField("2026-12-31", 15);
        txtEvDate.setForeground(new Color(33, 33, 33));
        formPanel.add(txtEvDate, gbc);

        // Capacity
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblEvCap = new JLabel("Max Capacity:");
        lblEvCap.setFont(LABEL_FONT);
        formPanel.add(lblEvCap, gbc);

        gbc.gridx = 1;
        spinEvCapacity = new JSpinner(new SpinnerNumberModel(50, 1, 1000, 5));
        formPanel.add(spinEvCapacity, gbc);

        // Fee
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lblEvFee = new JLabel("Registration Fee ($):");
        lblEvFee.setFont(LABEL_FONT);
        formPanel.add(lblEvFee, gbc);

        gbc.gridx = 1;
        txtEvFee = new JTextField("0.00", 15);
        txtEvFee.setForeground(new Color(33, 33, 33));
        formPanel.add(txtEvFee, gbc);

        // Create Button
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        JButton btnCreateEvent = new JButton("Create Event");
        styleButton(btnCreateEvent, PRIMARY_COLOR);
        btnCreateEvent.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleEventCreation();
            }
        });
        formPanel.add(btnCreateEvent, gbc);

        // Table Panel (Right)
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "Existing Events List", TitledBorder.LEFT, TitledBorder.TOP, TITLE_FONT, PRIMARY_COLOR));

        String[] columns = {"ID", "Event Name", "Date", "Booked / Capacity", "Fee"};
        modelEvents = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblEvents = new JTable(modelEvents);
        styleTable(tblEvents);

        tablePanel.add(new JScrollPane(tblEvents), BorderLayout.CENTER);

        panel.add(formPanel, BorderLayout.WEST);
        panel.add(tablePanel, BorderLayout.CENTER);
        return panel;
    }

    // --- Styling Helpers ---
    private void styleButton(JButton btn, Color bgColor) {
        btn.setBackground(bgColor);
        btn.setForeground(new Color(33, 33, 33)); // Dark text
        btn.setFont(BUTTON_FONT);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker()),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
    }

    private void styleTable(JTable table) {
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(225, 232, 240)); // light gray-blue background
        table.getTableHeader().setForeground(new Color(33, 33, 33));    // dark column names
        table.setFont(LABEL_FONT);
        table.setGridColor(Color.LIGHT_GRAY);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFoc, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSel, hasFoc, row, col);
                c.setForeground(new Color(33, 33, 33)); // Dark cell text
                if (isSel) {
                    c.setBackground(new Color(174, 213, 129, 100)); // light selected color
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 247, 250));
                }
                return c;
            }
        });
    }

    // --- Data Refresh Helpers ---
    private void refreshAllData() {
        try {
            refreshParticipantList();
            refreshEventList();
            refreshAllRegistrationsList();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                    "Error loading database records:\n" + e.getMessage(), 
                    "Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshParticipantList() throws EventRegistrationException {
        List<Participant> participants = dbManager.getAllParticipants();

        // 1. Participant Table Update
        modelParticipants.setRowCount(0);
        for (Participant p : participants) {
            modelParticipants.addRow(new Object[]{p.getId(), p.getName(), p.getEmail(), p.getPhone(), p.getAge()});
        }

        // 2. Booking Combobox Update
        ParticipantComboItem selectedBookItem = (ParticipantComboItem) comboBookParticipants.getSelectedItem();
        comboBookParticipants.removeAllItems();
        
        // 3. Search Combobox Update
        ParticipantComboItem selectedSearchItem = (ParticipantComboItem) comboSearchParticipant.getSelectedItem();
        comboSearchParticipant.removeAllItems();

        for (Participant p : participants) {
            ParticipantComboItem item = new ParticipantComboItem(p);
            comboBookParticipants.addItem(item);
            comboSearchParticipant.addItem(item);
        }

        // Maintain selection if possible
        if (selectedBookItem != null) {
            comboBookParticipants.setSelectedItem(selectedBookItem);
        }
        if (selectedSearchItem != null) {
            comboSearchParticipant.setSelectedItem(selectedSearchItem);
        }
    }

    private void refreshEventList() throws EventRegistrationException {
        List<Event> events = dbManager.getAllEvents();

        // 1. Event Table Update
        modelEvents.setRowCount(0);
        for (Event ev : events) {
            int booked = dbManager.getRegistrationCountForEvent(ev.getId());
            String bookedString = booked + " / " + ev.getCapacity();
            String feeString = String.format("$%.2f", ev.getFee());
            modelEvents.addRow(new Object[]{ev.getId(), ev.getName(), ev.getDate(), bookedString, feeString});
        }

        // 2. Booking Combobox Update
        EventComboItem selectedBookEvent = (EventComboItem) comboBookEvents.getSelectedItem();
        comboBookEvents.removeAllItems();
        for (Event ev : events) {
            int booked = dbManager.getRegistrationCountForEvent(ev.getId());
            comboBookEvents.addItem(new EventComboItem(ev, booked));
        }

        if (selectedBookEvent != null) {
            comboBookEvents.setSelectedItem(selectedBookEvent);
        }
    }

    private void refreshAllRegistrationsList() throws EventRegistrationException {
        List<Registration> regs = dbManager.getAllRegistrations();
        modelAllRegistrations.setRowCount(0);
        for (Registration r : regs) {
            modelAllRegistrations.addRow(new Object[]{
                    r.getRegistrationId(),
                    r.getParticipant().getName(),
                    r.getEvent().getName(),
                    r.getRegistrationDate(),
                    String.format("$%.2f", r.getEvent().getFee())
            });
        }
    }

    private void updateBookingEventDetails() {
        EventComboItem item = (EventComboItem) comboBookEvents.getSelectedItem();
        if (item == null) {
            txtBookEventDetails.setText("No event selected.");
            return;
        }

        Event ev = item.getEvent();
        int remaining = ev.getCapacity() - item.getBookedCount();
        txtBookEventDetails.setText(
                "Event: " + ev.getName() + "\n" +
                "Date: " + ev.getDate() + "\n" +
                "Price: $" + String.format("%.2f", ev.getFee()) + "\n" +
                "Slots Remaining: " + remaining + " of " + ev.getCapacity() + "\n\n" +
                "Description: " + ev.getDescription()
        );
    }

    private void loadParticipantDetails() {
        ParticipantComboItem item = (ParticipantComboItem) comboSearchParticipant.getSelectedItem();
        if (item == null) {
            lblSearchPartName.setText("N/A");
            lblSearchPartEmail.setText("N/A");
            lblSearchPartPhone.setText("N/A");
            lblSearchPartAge.setText("N/A");
            modelPartEvents.setRowCount(0);
            return;
        }

        Participant p = item.getParticipant();
        lblSearchPartName.setText(p.getName());
        lblSearchPartEmail.setText(p.getEmail());
        lblSearchPartPhone.setText(p.getPhone());
        lblSearchPartAge.setText(String.valueOf(p.getAge()));

        // Load specific participant's events
        try {
            List<Registration> list = dbManager.getRegistrationsByParticipant(p.getId());
            modelPartEvents.setRowCount(0);
            for (Registration r : list) {
                modelPartEvents.addRow(new Object[]{
                        r.getRegistrationId(),
                        r.getEvent().getName(),
                        r.getEvent().getDate(),
                        String.format("$%.2f", r.getEvent().getFee())
                });
            }
        } catch (EventRegistrationException ex) {
            JOptionPane.showMessageDialog(this, 
                    "Error loading bookings: " + ex.getMessage(), 
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Action Handlers ---

    private void handleParticipantRegistration() {
        String name = txtPartName.getText().trim();
        String email = txtPartEmail.getText().trim();
        String phone = txtPartPhone.getText().trim();
        int age = (Integer) spinPartAge.getValue();

        try {
            // Exception handling for basic formats before sending to SQL manager
            if (name.isEmpty()) throw new IllegalArgumentException("Name field cannot be blank.");
            if (!name.matches("^[a-zA-Z\\s]+$")) {
                throw new IllegalArgumentException("Name must contain only alphabetic characters and spaces.");
            }
            if (email.isEmpty()) throw new IllegalArgumentException("Email field cannot be blank.");
            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new IllegalArgumentException("Invalid email format (e.g., name@email.com).");
            }
            if (phone.isEmpty()) throw new IllegalArgumentException("Phone field cannot be blank.");
            if (!phone.matches("^\\d{10}$")) {
                throw new IllegalArgumentException("Phone number must be a 10-digit number (e.g., 9876543210).");
            }

            // Perform DB action
            dbManager.registerParticipant(name, email, phone, age);

            JOptionPane.showMessageDialog(this, 
                    "Participant registered successfully!", 
                    "Registration Success", JOptionPane.INFORMATION_MESSAGE);

            // Clear inputs
            txtPartName.setText("");
            txtPartEmail.setText("");
            txtPartPhone.setText("");
            spinPartAge.setValue(18);

            // Update interface
            refreshParticipantList();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, 
                    "Input Error:\n" + ex.getMessage(), 
                    "Invalid Fields", JOptionPane.WARNING_MESSAGE);
        } catch (EventRegistrationException ex) {
            JOptionPane.showMessageDialog(this, 
                    "Error registering participant:\n" + ex.getMessage(), 
                    "Registration Refused", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleEventCreation() {
        String name = txtEvName.getText().trim();
        String desc = txtEvDesc.getText().trim();
        String date = txtEvDate.getText().trim();
        int capacity = (Integer) spinEvCapacity.getValue();
        String feeStr = txtEvFee.getText().trim();

        try {
            if (name.isEmpty()) throw new IllegalArgumentException("Event Name cannot be blank.");
            if (date.isEmpty()) throw new IllegalArgumentException("Date cannot be blank.");
            
            // Format check for date (basic check)
            if (!date.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
                throw new IllegalArgumentException("Date must be formatted as YYYY-MM-DD.");
            }

            double fee;
            try {
                fee = Double.parseDouble(feeStr);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Fee must be a valid decimal number (e.g. 19.99).");
            }

            // Perform DB action
            dbManager.addEvent(name, desc, date, capacity, fee);

            JOptionPane.showMessageDialog(this,
                    "Event created successfully!",
                    "Event Created", JOptionPane.INFORMATION_MESSAGE);

            // Clear inputs
            txtEvName.setText("");
            txtEvDesc.setText("");
            txtEvDate.setText("2026-12-31");
            spinEvCapacity.setValue(50);
            txtEvFee.setText("0.00");

            // Update UI
            refreshEventList();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Input Error:\n" + ex.getMessage(),
                    "Invalid Fields", JOptionPane.WARNING_MESSAGE);
        } catch (EventRegistrationException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error creating event:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleEventBooking() {
        ParticipantComboItem partItem = (ParticipantComboItem) comboBookParticipants.getSelectedItem();
        EventComboItem evItem = (EventComboItem) comboBookEvents.getSelectedItem();

        if (partItem == null) {
            JOptionPane.showMessageDialog(this, "Please register a participant first.", "Missing Participant", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (evItem == null) {
            JOptionPane.showMessageDialog(this, "Please create an event first.", "Missing Event", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Participant p = partItem.getParticipant();
        Event ev = evItem.getEvent();

        try {
            // Book event
            String regId = dbManager.registerParticipantForEvent(p.getId(), ev.getId());

            // Build visual receipt in HTML
            String receiptHtml = "<html><body style='font-family: Segoe UI; margin: 15px;'>" +
                    "<div style='text-align: center; border-bottom: 2px solid #2c3e50; padding-bottom: 5px;'>" +
                    "  <h2 style='color: #2c3e50; margin: 0;'>REGISTRATION CONFIRMED</h2>" +
                    "</div>" +
                    "<table style='margin-top: 15px; width: 100%; border-collapse: collapse;'>" +
                    "  <tr><td><b>Registration ID:</b></td><td style='color: #27ae60; font-size: 14px;'><b>" + regId + "</b></td></tr>" +
                    "  <tr><td><b>Participant:</b></td><td>" + p.getName() + "</td></tr>" +
                    "  <tr><td><b>Email:</b></td><td>" + p.getEmail() + "</td></tr>" +
                    "  <tr><td><b>Event Booked:</b></td><td>" + ev.getName() + "</td></tr>" +
                    "  <tr><td><b>Date of Event:</b></td><td>" + ev.getDate() + "</td></tr>" +
                    "  <tr><td><b>Price Charged:</b></td><td><b>$" + String.format("%.2f", ev.getFee()) + "</b></td></tr>" +
                    "</table>" +
                    "<div style='margin-top: 20px; text-align: center; font-size: 9px; color: #7f8c8d; border-top: 1px dashed #bdc3c7; padding-top: 5px;'>" +
                    "  Thank you for registering. Present this ID at the venue." +
                    "</div>" +
                    "</body></html>";

            lblBookingReceipt.setText(receiptHtml);

            JOptionPane.showMessageDialog(this,
                    "Booking Complete!\nGenerated Registration ID: " + regId,
                    "Booking Success", JOptionPane.INFORMATION_MESSAGE);

            // Refresh tables & dropdowns (since capacity/registrations changed)
            refreshEventList();
            refreshAllRegistrationsList();
            loadParticipantDetails(); // update details tab if this participant was selected

        } catch (EventRegistrationException ex) {
            JOptionPane.showMessageDialog(this,
                    "Booking Failed:\n" + ex.getMessage(),
                    "Booking Rejected", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Inner Helper Classes for JComboBox Binding ---

    private static class ParticipantComboItem {
        private final Participant participant;

        public ParticipantComboItem(Participant p) {
            this.participant = p;
        }

        public Participant getParticipant() {
            return participant;
        }

        @Override
        public String toString() {
            return participant.getName() + " (" + participant.getEmail() + ")";
        }

        @Override
        public boolean equals(Object obj) {
            if (obj instanceof ParticipantComboItem) {
                return ((ParticipantComboItem) obj).participant.getId() == this.participant.getId();
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            return participant.getId();
        }
    }

    private static class EventComboItem {
        private final Event event;
        private final int bookedCount;

        public EventComboItem(Event ev, int bookedCount) {
            this.event = ev;
            this.bookedCount = bookedCount;
        }

        public Event getEvent() {
            return event;
        }

        public int getBookedCount() {
            return bookedCount;
        }

        @Override
        public String toString() {
            int remaining = event.getCapacity() - bookedCount;
            String feeString = event.getFee() == 0.0 ? "FREE" : String.format("$%.2f", event.getFee());
            return event.getName() + " [" + remaining + " slots left, " + feeString + "]";
        }

        @Override
        public boolean equals(Object obj) {
            if (obj instanceof EventComboItem) {
                return ((EventComboItem) obj).event.getId() == this.event.getId();
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            return event.getId();
        }
    }
}

package View;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;
import Model.ClientNotification;
import Model.ClientNotificationDAO;
import Controller.ScheduleDeliveriesController;
import Model.Delivery;

public class clientView extends javax.swing.JPanel {

    // ── Colors & Fonts ────────────────────────────────────────────────────────
    private static final Color GREEN_DARK   = new Color(27, 94, 32);
    private static final Color GREEN_MID    = new Color(56, 142, 60);
    private static final Color GREEN_LIGHT  = new Color(232, 245, 233);
    private static final Color GREEN_ACCENT = new Color(165, 214, 167);
    private static final Color WHITE        = Color.WHITE;
    private static final Font  FONT_BOLD    = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font  FONT_PLAIN   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font  FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 16);

    // ── Declared fields (must match .form variable names) ────────────────────
    private javax.swing.JTabbedPane backpanel;
    private ImagePanel newOrderTab;
    private ImagePanel trackOrderTab;
    private ImagePanel notificationsTab;

    private javax.swing.JLabel lblwelcome;
    private javax.swing.JLabel lblusername;
    private javax.swing.JLabel lblproductname;
    private javax.swing.JLabel lblquantity;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lbltimeslot;
    private javax.swing.JLabel lblAgent;
    private javax.swing.JLabel lblAvailableAgents;
    private javax.swing.JLabel lblTrack;
    private javax.swing.JLabel lblNotif;

    private javax.swing.JTextField txtproductname;
    private javax.swing.JSpinner  spnquantity;
    private javax.swing.JSpinner  spinnerday;
    private javax.swing.JComboBox<String> comboBoxmonth;
    private javax.swing.JComboBox<String> comboBoxyear;
    private javax.swing.JComboBox<String> comboBoxtimeslot;
    private javax.swing.JComboBox<String> availableAgentsDropdown;

    private javax.swing.JButton btnplaceorder;
    private javax.swing.JButton btnclearfields;
    private javax.swing.JButton refreshButton;
    private javax.swing.JButton refreshButton1;
    private javax.swing.JButton refreshButton2;
    private javax.swing.JButton btndeletenotification;
    private javax.swing.JButton btnclearallnotifications;

    private javax.swing.JTable availableAgentsTable;
    private javax.swing.JTable trackordersdata;
    private javax.swing.JTable notificationsdata;

    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;

    // ── Business logic fields ─────────────────────────────────────────────────
    private int clientId = -1;
    private String username = "";
    private ScheduleDeliveriesController scheduleDeliveriesController;

    // ── Constructor ───────────────────────────────────────────────────────────
    public clientView(int clientId, String username) {
        initComponents();
        this.clientId = clientId;
        this.username = username;
        scheduleDeliveriesController = new ScheduleDeliveriesController();

        lblusername.setText(username);

        // Populate year combo
        int cy = java.time.Year.now().getValue();
        for (int y = cy; y <= cy + 3; y++) comboBoxyear.addItem(String.valueOf(y));

        loadClientNotifications(clientId);
        loadAvailableAgents();
        loadDeliveryStatusTable(clientId);

        backpanel.addChangeListener(e -> {
            int i = backpanel.getSelectedIndex();
            if (i < 0) return;
            Component c = backpanel.getComponentAt(i);
            if (c == notificationsTab)   loadClientNotifications(clientId);
            else if (c == trackOrderTab) loadDeliveryStatusTable(clientId);
        });

        // Button listeners
        btndeletenotification.addActionListener(e    -> deleteSelectedNotification(clientId));
        btnclearallnotifications.addActionListener(e -> clearAllNotifications(clientId));
        refreshButton.addActionListener(e  -> loadAvailableAgents());
        refreshButton1.addActionListener(e -> loadDeliveryStatusTable(clientId));
        refreshButton2.addActionListener(e -> loadClientNotifications(clientId));

        btnclearfields.addActionListener(e -> {
            txtproductname.setText("");
            spnquantity.setValue(1);
            comboBoxyear.setSelectedIndex(0);
            comboBoxmonth.setSelectedIndex(0);
            spinnerday.setValue(1);
            comboBoxtimeslot.setSelectedIndex(0);
            if (availableAgentsDropdown.getItemCount() > 0) availableAgentsDropdown.setSelectedIndex(0);
            JOptionPane.showMessageDialog(null, "All fields have been cleared.");
        });

        btnplaceorder.addActionListener(e -> {
            try {
                String orderNotes = txtproductname.getText();
                Integer agentID   = null;
                if (availableAgentsDropdown.getSelectedItem() != null) {
                    String selected = availableAgentsDropdown.getSelectedItem().toString();
                    Model.DeliveryAgentDAO dao = new Model.DeliveryAgentDAO();
                    for (Model.DeliveryAgent a : dao.getAllAgents())
                        if (selected.equals(a.getAgentName())) { agentID = a.getAgentID(); break; }
                }
                int year     = Integer.parseInt(comboBoxyear.getSelectedItem().toString());
                String mName = comboBoxmonth.getSelectedItem().toString();
                int month    = java.time.Month.valueOf(mName.toUpperCase()).getValue();
                int day      = (int) spinnerday.getValue();
                String tSlot = comboBoxtimeslot.getSelectedItem() != null
                               ? comboBoxtimeslot.getSelectedItem().toString() : "12PM - 2PM";
                String sDate = String.format("%04d-%02d-%02d", year, month, day);

                if (orderNotes.isEmpty() || agentID == null) {
                    JOptionPane.showMessageDialog(null, "Please fill all fields and select an agent!",
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                Controller.OrdersController oc = new Controller.OrdersController();
                oc.addOrder(clientId, "Pending", orderNotes);
                java.util.List<Model.Orders> all = oc.getAllOrders();
                int newOrderID = -1;
                for (int i = all.size() - 1; i >= 0; i--)
                    if (all.get(i).getClientID() == clientId) { newOrderID = all.get(i).getOrderID(); break; }
                if (newOrderID != -1) {
                    new Model.DeliveryDAO().addDelivery(
                        new Model.Delivery(0, newOrderID, agentID, sDate, tSlot, "Scheduled", null));
                    new Model.AgentNotificationDAO().addNotification(agentID, 0,
                        "New delivery assigned: Order #" + newOrderID + " on " + sDate + " (" + tSlot + ").");
                }
                JOptionPane.showMessageDialog(null, "Order placed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                txtproductname.setText("");
                loadAvailableAgents();
                loadDeliveryStatusTable(clientId);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    // ── initComponents — NetBeans Form Builder compatible ────────────────────
    @SuppressWarnings("unchecked")
    private void initComponents() {

        backpanel      = new javax.swing.JTabbedPane();
        newOrderTab    = new ImagePanel();
        trackOrderTab  = new ImagePanel();
        notificationsTab = new ImagePanel();

        // --- Labels ---
        lblwelcome       = new javax.swing.JLabel();
        lblusername      = new javax.swing.JLabel();
        lblproductname   = new javax.swing.JLabel();
        lblquantity      = new javax.swing.JLabel();
        lblDate          = new javax.swing.JLabel();
        lbltimeslot      = new javax.swing.JLabel();
        lblAgent         = new javax.swing.JLabel();
        lblAvailableAgents = new javax.swing.JLabel();
        lblTrack         = new javax.swing.JLabel();
        lblNotif         = new javax.swing.JLabel();

        // --- Inputs ---
        txtproductname        = new javax.swing.JTextField();
        spnquantity           = new javax.swing.JSpinner(new SpinnerNumberModel(1,1,100,1));
        spinnerday            = new javax.swing.JSpinner(new SpinnerNumberModel(1,1,31,1));
        comboBoxmonth         = new javax.swing.JComboBox<>(new String[]{
            "January","February","March","April","May","June",
            "July","August","September","October","November","December"});
        comboBoxyear          = new javax.swing.JComboBox<>();
        comboBoxtimeslot      = new javax.swing.JComboBox<>(new String[]{
            "8AM - 10AM","10AM - 12PM","12PM - 2PM","2PM - 4PM","4PM - 6PM"});
        availableAgentsDropdown = new javax.swing.JComboBox<>();

        // --- Buttons ---
        btnplaceorder           = new javax.swing.JButton();
        btnclearfields          = new javax.swing.JButton();
        refreshButton           = new javax.swing.JButton();
        refreshButton1          = new javax.swing.JButton();
        refreshButton2          = new javax.swing.JButton();
        btndeletenotification   = new javax.swing.JButton();
        btnclearallnotifications = new javax.swing.JButton();

        // --- Tables ---
        availableAgentsTable = new javax.swing.JTable();
        trackordersdata      = new javax.swing.JTable();
        notificationsdata    = new javax.swing.JTable();

        // --- ScrollPanes ---
        jScrollPane1 = new javax.swing.JScrollPane(trackordersdata);
        jScrollPane2 = new javax.swing.JScrollPane(notificationsdata);
        jScrollPane3 = new javax.swing.JScrollPane(availableAgentsTable);

        // ── Style: TabbedPane ─────────────────────────────────────────────
        backpanel.setFont(FONT_BOLD);
        backpanel.setBackground(GREEN_LIGHT);

        // ── Style: Labels ─────────────────────────────────────────────────
        lblwelcome.setFont(FONT_PLAIN);
        lblwelcome.setForeground(WHITE);
        lblwelcome.setText("Welcome,");

        lblusername.setFont(FONT_TITLE);
        lblusername.setForeground(new Color(165,214,167));
        lblusername.setText("");

        styleLabel(lblproductname,   "Order Notes:");
        styleLabel(lblquantity,      "Quantity:");
        styleLabel(lblDate,          "Scheduled Date:");
        styleLabel(lbltimeslot,      "Time Slot:");
        styleLabel(lblAgent,         "Select Agent:");
        styleLabel(lblAvailableAgents,"Available Agents:");
        lblTrack.setFont(FONT_TITLE); lblTrack.setForeground(GREEN_DARK); lblTrack.setText("Track My Orders");
        lblNotif.setFont(FONT_TITLE); lblNotif.setForeground(GREEN_DARK); lblNotif.setText("My Notifications");

        // ── Style: Inputs ─────────────────────────────────────────────────
        txtproductname.setFont(FONT_PLAIN);
        txtproductname.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(GREEN_MID,1,true), new EmptyBorder(5,8,5,8)));
        spnquantity.setFont(FONT_PLAIN);
        spinnerday.setFont(FONT_PLAIN);
        comboBoxmonth.setFont(FONT_PLAIN);
        comboBoxyear.setFont(FONT_PLAIN);
        comboBoxtimeslot.setFont(FONT_PLAIN);
        availableAgentsDropdown.setFont(FONT_PLAIN);

        // ── Style: Buttons ────────────────────────────────────────────────
        styleButton(btnplaceorder,           "✔ Place Order",       GREEN_DARK);
        styleButton(btnclearfields,          "✕ Clear Fields",      new Color(117,117,117));
        styleButton(refreshButton,           "↻ Refresh Agents",    GREEN_MID);
        styleButton(refreshButton1,          "↻ Refresh",           GREEN_MID);
        styleButton(refreshButton2,          "↻ Refresh",           GREEN_MID);
        styleButton(btndeletenotification,   "🗑 Delete Selected",  new Color(198,40,40));
        styleButton(btnclearallnotifications,"✕ Clear All",         new Color(117,117,117));

        // ── Style: Tables ─────────────────────────────────────────────────
        styleTable(availableAgentsTable);
        styleTable(trackordersdata);
        styleTable(notificationsdata);

        // ── Style: ScrollPanes ────────────────────────────────────────────
        jScrollPane1.setBorder(BorderFactory.createLineBorder(GREEN_MID,1,true));
        jScrollPane1.setOpaque(false);
        jScrollPane1.getViewport().setOpaque(false);
        trackordersdata.setOpaque(false);
        trackordersdata.setBackground(new Color(255,255,255,180));

        jScrollPane2.setBorder(BorderFactory.createLineBorder(GREEN_MID,1,true));
        jScrollPane2.setOpaque(false);
        jScrollPane2.getViewport().setOpaque(false);
        notificationsdata.setOpaque(false);
        notificationsdata.setBackground(new Color(255,255,255,180));
        jScrollPane3.setBorder(BorderFactory.createLineBorder(GREEN_MID,1,true));

        // ══════════════════ NEW ORDER TAB LAYOUT ══════════════════
        newOrderTab.setOpaque(false);
        newOrderTab.setBorder(new EmptyBorder(15,20,15,20));

        // Header bar
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT,5,5));
        header.setBackground(GREEN_DARK);
        header.setBorder(new EmptyBorder(10,15,10,15));
        header.add(lblwelcome);
        header.add(lblusername);

        // Form inner panel — semi-transparent so background image shows through
        JPanel form = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g2) {
                Graphics2D g2d = (Graphics2D) g2.create();
                g2d.setColor(new Color(255, 255, 255, 200));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2d.dispose();
                super.paintComponent(g2);
            }
        };
        form.setOpaque(false);
        form.setBorder(BorderFactory.createCompoundBorder(
            new TitledBorder(BorderFactory.createLineBorder(GREEN_MID,1,true),
                " Place New Order ", TitledBorder.LEFT, TitledBorder.TOP, FONT_BOLD, GREEN_DARK),
            new EmptyBorder(10,15,10,15)));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7,8,7,8);
        g.fill   = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        addRow(form, g, 0, lblproductname, txtproductname);

        g.gridx=0; g.gridy=1; g.weightx=0; form.add(lblquantity, g);
        g.gridx=1; g.weightx=0; spnquantity.setPreferredSize(new Dimension(80,30)); form.add(spnquantity, g);

        g.gridx=0; g.gridy=2; g.weightx=0; form.add(lblDate, g);
        g.gridx=1;
        JPanel dateRow = new JPanel(new FlowLayout(FlowLayout.LEFT,5,0));
        dateRow.setBackground(WHITE);
        spinnerday.setPreferredSize(new Dimension(60,30));
        comboBoxmonth.setPreferredSize(new Dimension(130,30));
        comboBoxyear.setPreferredSize(new Dimension(80,30));
        dateRow.add(new JLabel("Day:")); dateRow.add(spinnerday);
        dateRow.add(new JLabel("  Month:")); dateRow.add(comboBoxmonth);
        dateRow.add(new JLabel("  Year:")); dateRow.add(comboBoxyear);
        form.add(dateRow, g);

        addRow(form, g, 3, lbltimeslot, comboBoxtimeslot);

        g.gridx=0; g.gridy=4; g.weightx=0; form.add(lblAgent, g);
        g.gridx=1;
        JPanel agentRow = new JPanel(new FlowLayout(FlowLayout.LEFT,5,0));
        agentRow.setBackground(WHITE);
        availableAgentsDropdown.setPreferredSize(new Dimension(200,30));
        agentRow.add(availableAgentsDropdown); agentRow.add(refreshButton);
        form.add(agentRow, g);

        g.gridx=0; g.gridy=5; g.gridwidth=2;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        btnRow.setBackground(WHITE);
        btnRow.add(btnplaceorder); btnRow.add(btnclearfields);
        form.add(btnRow, g);

        g.gridy=6; g.weightx=1;
        form.add(lblAvailableAgents, g);

        g.gridy=7; g.weighty=1; g.fill=GridBagConstraints.BOTH;
        form.add(jScrollPane3, g);

        newOrderTab.setLayout(new BorderLayout());
        newOrderTab.add(header, BorderLayout.NORTH);
        newOrderTab.add(form,   BorderLayout.CENTER);

        // ══════════════════ TRACK ORDERS TAB LAYOUT ══════════════════
        trackOrderTab.setOpaque(false);
        trackOrderTab.setBorder(new EmptyBorder(15,20,15,20));
        JPanel topTrack = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        topTrack.setOpaque(false);
        topTrack.add(lblTrack); topTrack.add(refreshButton1);
        JPanel trackContent = new JPanel(new BorderLayout(0,10)) {
            @Override protected void paintComponent(Graphics g2) {
                Graphics2D g2d = (Graphics2D) g2.create();
                g2d.setColor(new Color(255,255,255,200));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2d.dispose();
                super.paintComponent(g2);
            }
        };
        trackContent.setOpaque(false);
        trackContent.setBorder(new EmptyBorder(10,10,10,10));
        trackContent.add(topTrack,    BorderLayout.NORTH);
        trackContent.add(jScrollPane1, BorderLayout.CENTER);
        trackOrderTab.setLayout(new BorderLayout());
        trackOrderTab.add(trackContent, BorderLayout.CENTER);

        // ══════════════════ NOTIFICATIONS TAB LAYOUT ══════════════════
        notificationsTab.setOpaque(false);
        notificationsTab.setBorder(new EmptyBorder(15,20,15,20));
        JPanel topNotif = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        topNotif.setOpaque(false);
        topNotif.add(lblNotif); topNotif.add(refreshButton2);
        JPanel botNotif = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        botNotif.setOpaque(false);
        botNotif.add(btndeletenotification); botNotif.add(btnclearallnotifications);
        JPanel notifContent = new JPanel(new BorderLayout(0,10)) {
            @Override protected void paintComponent(Graphics g2) {
                Graphics2D g2d = (Graphics2D) g2.create();
                g2d.setColor(new Color(255,255,255,200));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2d.dispose();
                super.paintComponent(g2);
            }
        };
        notifContent.setOpaque(false);
        notifContent.setBorder(new EmptyBorder(10,10,10,10));
        notifContent.add(topNotif,    BorderLayout.NORTH);
        notifContent.add(jScrollPane2, BorderLayout.CENTER);
        notifContent.add(botNotif,    BorderLayout.SOUTH);
        notificationsTab.setLayout(new BorderLayout());
        notificationsTab.add(notifContent, BorderLayout.CENTER);

        // ══════════════════ ASSEMBLE TABS ══════════════════
        backpanel.addTab("  New Order  ",      newOrderTab);
        backpanel.addTab("  Track Orders  ",   trackOrderTab);
        backpanel.addTab("  Notifications  ",  notificationsTab);

        setPreferredSize(new Dimension(900, 580));
        setLayout(new BorderLayout());
        add(backpanel, BorderLayout.CENTER);
    }

    // ── Style helpers ─────────────────────────────────────────────────────────
    private void styleLabel(JLabel l, String text) {
        l.setFont(FONT_BOLD); l.setForeground(GREEN_DARK); l.setText(text);
    }
    private void styleButton(JButton b, String text, Color bg) {
        b.setText(text); b.setFont(FONT_BOLD);
        b.setBackground(bg); b.setForeground(WHITE);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8,18,8,18));
    }
    private void styleTable(JTable t) {
        t.setFont(FONT_PLAIN); t.setRowHeight(26);
        t.getTableHeader().setFont(FONT_BOLD);
        t.getTableHeader().setBackground(GREEN_MID);
        t.getTableHeader().setForeground(WHITE);
        t.setGridColor(GREEN_ACCENT);
        t.setSelectionBackground(GREEN_ACCENT);
        t.setSelectionForeground(GREEN_DARK);
    }
    private void addRow(JPanel p, GridBagConstraints g, int row, JLabel lbl, JComponent comp) {
        g.gridx=0; g.gridy=row; g.weightx=0; g.gridwidth=1; p.add(lbl,  g);
        g.gridx=1; g.weightx=1;                              p.add(comp, g);
    }

    // ── Public methods ────────────────────────────────────────────────────────
    public void loadClientNotifications(int clientId) {
        List<ClientNotification> list = new ClientNotificationDAO().getNotificationsByClientID(clientId);
        DefaultTableModel m = new DefaultTableModel(new String[]{"Message","Sent On"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (ClientNotification n : list) m.addRow(new Object[]{n.getMessage(), n.getSentOn()});
        if (notificationsdata != null) notificationsdata.setModel(m);
    }

    public void deleteSelectedNotification(int clientId) {
        int row = notificationsdata.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(null, "Please select a notification."); return; }
        String msg  = (String) notificationsdata.getValueAt(row, 0);
        String sent = (String) notificationsdata.getValueAt(row, 1);
        ClientNotificationDAO dao = new ClientNotificationDAO();
        int id = dao.getNotificationIdByMessageAndTimestamp(msg, sent, clientId);
        if (id != -1) {
            dao.deleteNotification(id);
            ((DefaultTableModel) notificationsdata.getModel()).removeRow(row);
            JOptionPane.showMessageDialog(null, "Notification deleted.");
        }
    }

    public void clearAllNotifications(int clientId) {
        if (JOptionPane.showConfirmDialog(null, "Clear all notifications?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            new ClientNotificationDAO().clearAllNotificationsForClient(clientId);
            ((DefaultTableModel) notificationsdata.getModel()).setRowCount(0);
            JOptionPane.showMessageDialog(null, "All notifications cleared.");
        }
    }

    private void loadAvailableAgents() {
        java.util.List<Model.DeliveryAgent> all   = new Model.DeliveryAgentDAO().getAllAgents();
        java.util.List<Model.DeliveryAgent> avail = new java.util.ArrayList<>();
        for (Model.DeliveryAgent a : all)
            if ("Available".equalsIgnoreCase(a.getAvailability())) avail.add(a);
        availableAgentsDropdown.removeAllItems();
        for (Model.DeliveryAgent a : avail) availableAgentsDropdown.addItem(a.getAgentName());
        String[] cols = {"ID","Name","Contact","Vehicle Type","Vehicle No","Availability"};
        String[][] data = new String[avail.size()][cols.length];
        for (int i = 0; i < avail.size(); i++) {
            Model.DeliveryAgent a = avail.get(i);
            data[i] = new String[]{String.valueOf(a.getAgentID()), a.getAgentName(),
                a.getAgentContact(), a.getVehicleType(), a.getVehicleNumber(), a.getAvailability()};
        }
        availableAgentsTable.setModel(new DefaultTableModel(data, cols));
    }

    public void loadDeliveryStatusTable(int clientId) {
        DefaultTableModel m = new DefaultTableModel(
            new String[]{"Delivery ID","Order ID","Agent ID","Scheduled Date","Time Slot","Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Delivery d : scheduleDeliveriesController.getDeliveriesForClient(clientId))
            m.addRow(new Object[]{d.getDeliveryID(), d.getOrderID(), d.getAgentID(),
                d.getScheduledDate(), d.getTimeSlot(), d.getDeliveryStatus()});
        if (trackordersdata != null) trackordersdata.setModel(m);
    }

    public JTabbedPane getMainPanel() { return backpanel; }

    // ── Background Image Panel ──────────────────────────────────────────────
    private static class ImagePanel extends javax.swing.JPanel {
        private Image bgImage;

        public ImagePanel() {
            try {
                java.net.URL imgURL = getClass().getClassLoader().getResource("View/photos/client.png");
                if (imgURL != null) {
                    bgImage = new javax.swing.ImageIcon(imgURL).getImage();
                }
                if (bgImage == null) {
                    String base = System.getProperty("user.dir");
                    String[] paths = {
                        base + "/src/main/resources/View/photos/client.png",
                        base + "\\src\\main\\resources\\View\\photos\\client.png",
                        base + "/src/main/java/View/photos/client.png",
                        base + "\\src\\main\\java\\View\\photos\\client.png",
                        base + "/src/View/photos/client.png",
                        base + "\\src\\View\\photos\\client.png"
                    };
                    for (String path : paths) {
                        java.io.File f = new java.io.File(path);
                        if (f.exists()) {
                            bgImage = new javax.swing.ImageIcon(f.getAbsolutePath()).getImage();
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                bgImage = null;
            }
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (bgImage != null) {
                g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    public static void main(String[] args) {
        int cid = -1; String uname = null;
        if (args.length >= 2) {
            try { cid = Integer.parseInt(args[0]); uname = args[1]; } catch (Exception ignored) {}
        }
        if (cid == -1 || uname == null) {
            JOptionPane.showMessageDialog(null, "Please login first.", "Error", JOptionPane.ERROR_MESSAGE);
            loginView.main(new String[]{});
            return;
        }
        final int fid = cid; final String fu = uname;
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("GreenLoop — Client");
            clientView v = new clientView(fid, fu);
            f.setContentPane(v);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}

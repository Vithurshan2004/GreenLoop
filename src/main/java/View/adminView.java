package View;

import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import Model.DeliveryDAO;
import Model.Delivery;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class adminView extends javax.swing.JPanel {

    // ── Colors & Fonts ────────────────────────────────────────────────────────
    private static final Color GREEN_DARK   = new Color(27, 94, 32);
    private static final Color GREEN_MID    = new Color(56, 142, 60);
    private static final Color GREEN_LIGHT  = new Color(232, 245, 233);
    private static final Color GREEN_ACCENT = new Color(165, 214, 167);
    private static final Color WHITE        = Color.WHITE;
    private static final Font  FONT_BOLD    = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font  FONT_PLAIN   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font  FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 16);

    // ── Declared fields (match .form variable names) ──────────────────────────
    private javax.swing.JTabbedPane tabbedPane1;

    // Track Deliveries tab
    private javax.swing.JPanel      orderbackpanel;
    private javax.swing.JLabel      lbldeliveryid, lblorderid, lblassignedagentid;
    private javax.swing.JTextField  txtdeliveryid, txtorderid, txtassignedagentid;
    private javax.swing.JComboBox<String> comboBox1;
    private javax.swing.JSpinner    spinnerday;
    private javax.swing.JComboBox   comboBoxmonth, comboBoxyear, comboBoxtimeslot;
    private javax.swing.JButton     btnupdateorder, btnrefreshtrack;
    private javax.swing.JTable      ordertable;
    private javax.swing.JScrollPane jScrollPane1;

    // Manage Agents tab
    private javax.swing.JPanel      AgentManagerPanel;
    private javax.swing.JLabel      IDlbl, Namelbl, contactlbl, vehicletypelbl, vehiclenumberlbl, availabilitylbl, allAgentslbl;
    private javax.swing.JTextField  txtID, txtContact, txtVehicleNumber;
    private javax.swing.JTextArea   txtAreaHistory;
    private javax.swing.JComboBox   comboBoxVehicleType;
    private javax.swing.JComboBox<String> comboboxavailability;
    private javax.swing.JComboBox<String> comboUserAgents;
    private javax.swing.JButton     addAgentButton, updateAgentButton, deleteAgentButton, clearbtn, btnrefreshagents;
    private javax.swing.JTable      AllAgentsView;
    private javax.swing.JScrollPane jScrollPane2, jScrollPaneHistory;

    // Manage Orders tab
    private javax.swing.JLabel      lblordersorderid, lblclientidlabel, lblordernotes, lblorderstatus;
    private javax.swing.JTextField  txtorderorderid, txtorderClientId, txtordernotes;
    private javax.swing.JComboBox<String> comboBox2;
    private javax.swing.JButton     btnaddorder, btnupdateorderbtn, btndeleteorder, btnclearfields, btnrefreshorders;
    private javax.swing.JTable      orderdatatable;
    private javax.swing.JScrollPane jScrollPane3;

    // Manage Users tab
    private javax.swing.JLabel      lblemail, lblusername, lblpassword, lblrole;
    private javax.swing.JTextField  txtemail, txtusername, txtpassword;
    private javax.swing.JComboBox<String> comboboxrole;
    private javax.swing.JButton     btnadduser, btnupdateuser, btndeleteuser, btnclearuserfields, btnrefreshusers;
    private javax.swing.JTable      userdata;
    private javax.swing.JScrollPane jScrollPane4;

    // Reports tab
    private javax.swing.JPanel      reportsbackpanel;
    private javax.swing.JLabel      lblgeneratemonthlyreports, lblyear, lblmonth;
    private javax.swing.JLabel      lbltotalorders, lbltotaldeliveries, lblfaileddeliveries;
    private javax.swing.JComboBox<String> comboBoxYear, comboBoxMonth;
    public  javax.swing.JButton     btnGenerate;
    public  javax.swing.JLabel      lblTotalOrdersNumber, lblTotalRevenueNumber;
    public  javax.swing.JLabel      lblTotalDeliveriesNumber, lblFailedDeliveriesNumber, lblLowStockItemsNumber;

    // Background image
    private java.awt.image.BufferedImage bgImage;
    private java.awt.image.BufferedImage blurredBgImage;

    // ── BgPanel: each tab paints blurred bg ───────────────────────────────────
    private class BgPanel extends JPanel {
        BgPanel(LayoutManager lm) { super(lm); setOpaque(false); }
        @Override
        protected void paintComponent(Graphics g) {
            if (blurredBgImage != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(blurredBgImage, 0, 0, getWidth(), getHeight(), null);
                g2.dispose();
            } else { super.paintComponent(g); }
        }
    }

    // ── GlassPanel: semi-transparent overlay ─────────────────────────────────
    private static class GlassPanel extends JPanel {
        private final Color fill;
        GlassPanel(LayoutManager lm, Color fill) { super(lm); this.fill = fill; setOpaque(false); }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.dispose();
        }
    }

    // ── Blur helper ───────────────────────────────────────────────────────────
    private static java.awt.image.BufferedImage blurImage(java.awt.image.BufferedImage src, int radius) {
        int size = radius * 2 + 1;
        float[] k = new float[size * size];
        java.util.Arrays.fill(k, 1f / (size * size));
        java.awt.image.BufferedImage result = src;
        for (int pass = 0; pass < 3; pass++)
            result = new java.awt.image.ConvolveOp(
                new java.awt.image.Kernel(size, size, k),
                java.awt.image.ConvolveOp.EDGE_NO_OP, null).filter(result, null);
        return result;
    }

    // Business logic
    private Integer loggedInUserId;
    private java.util.Map<String, Integer> agentMap = new java.util.HashMap<>();

    // ── Constructor ───────────────────────────────────────────────────────────
    public adminView(String loggedInUserEmail) {
        // setOpaque(true) is default — adminView paints its own background image
        try {
            // Try 1: classpath /View/photos/admin.png
            java.net.URL imgUrl = getClass().getResource("/View/photos/admin.png");
            System.out.println("[BG] /View/photos/admin.png -> " + imgUrl);
            // Try 2: same package relative
            if (imgUrl == null) {
                imgUrl = getClass().getResource("photos/admin.png");
                System.out.println("[BG] photos/admin.png (relative) -> " + imgUrl);
            }
            // Try 3: absolute src path
            if (imgUrl == null) {
                java.io.File f = new java.io.File(
                    System.getProperty("user.dir") + "/src/main/java/View/photos/admin.png");
                System.out.println("[BG] absolute -> " + f.getAbsolutePath() + " exists=" + f.exists());
                if (f.exists()) imgUrl = f.toURI().toURL();
            }
            if (imgUrl != null) {
                bgImage = javax.imageio.ImageIO.read(imgUrl);
                blurredBgImage = blurImage(bgImage, 6);
                System.out.println("[BG] Loaded OK: " + bgImage.getWidth() + "x" + bgImage.getHeight());
            } else {
                System.out.println("[BG] NOT found - all paths failed!");
            }
        } catch (java.io.IOException ex) { ex.printStackTrace(); }

        initComponents();

        Model.UsersDAO usersDAO = new Model.UsersDAO();
        this.loggedInUserId = usersDAO.getUserIdByEmail(loggedInUserEmail);

        loadAgentUsers();

        txtID.setEditable(false);
        txtorderid.setEditable(false);
        txtdeliveryid.setEditable(false);

        txtContact.setDocument(new javax.swing.text.PlainDocument() {
            @Override
            public void insertString(int offs, String str, javax.swing.text.AttributeSet a)
                    throws javax.swing.text.BadLocationException {
                if (str == null) return;
                String current = getText(0, getLength());
                if ((current + str).matches("\\d{0,10}") && str.matches("\\d+"))
                    super.insertString(offs, str, a);
            }
        });

        loadDeliveryTable();
        loadAgentTable();
        loadUserTable();
        loadOrderTable();
        setNextAgentID();
        setNextOrderID();
        setNextDeliveryID();
        clearAgentFields();
        clearUserFields();

        // ── Button listeners ──────────────────────────────────────────────────
        clearbtn.addActionListener(e -> clearAgentFields());
        btnrefreshtrack.addActionListener(e -> loadDeliveryTable());
        btnrefreshusers.addActionListener(e -> loadUserTable());
        btnrefreshagents.addActionListener(e -> {
            loadAgentTable();
            JOptionPane.showMessageDialog(null, "Agent list refreshed.");
        });
        btnrefreshorders.addActionListener(e -> {
            loadOrderTable();
            JOptionPane.showMessageDialog(null, "Order table refreshed.");
        });

        btnupdateorder.addActionListener(e -> {
            if (txtdeliveryid.getText().isEmpty() || txtorderid.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String deliveryID    = txtdeliveryid.getText();
            String orderID       = txtorderid.getText();
            String agentID       = txtassignedagentid.getText();
            String status        = comboBox1.getSelectedItem() != null ? comboBox1.getSelectedItem().toString() : "";
            int    day           = (int) spinnerday.getValue();
            String month         = comboBoxmonth.getSelectedItem() != null ? comboBoxmonth.getSelectedItem().toString() : "";
            String year          = comboBoxyear.getSelectedItem()  != null ? comboBoxyear.getSelectedItem().toString()  : "";
            String scheduledDate = "";
            if (!month.isEmpty() && !year.isEmpty()) {
                int monthNum = java.time.Month.valueOf(month.toUpperCase()).getValue();
                scheduledDate = String.format("%s-%02d-%02d", year, monthNum, day);
            }
            String timeSlot = comboBoxtimeslot != null && comboBoxtimeslot.getSelectedItem() != null
                              ? comboBoxtimeslot.getSelectedItem().toString() : "";
            new Controller.TrackDeliveryController().updateDeliveryProgress(deliveryID, orderID, agentID, scheduledDate, timeSlot, status);
            loadDeliveryTable();
        });

        ordertable.getSelectionModel().addListSelectionListener(e -> {
            int r = ordertable.getSelectedRow();
            if (r < 0) return;
            txtdeliveryid.setText(val(ordertable, r, 0));
            txtorderid.setText(val(ordertable, r, 1));
            txtassignedagentid.setText(val(ordertable, r, 2));
            String date = val(ordertable, r, 3);
            if (!date.isEmpty()) {
                try {
                    String[] p = date.split("-");
                    if (p.length >= 3) {
                        comboBoxyear.setSelectedItem(p[0]);
                        String[] months = {"January","February","March","April","May","June","July","August","September","October","November","December"};
                        int mn = Integer.parseInt(p[1]);
                        if (mn >= 1 && mn <= 12) comboBoxmonth.setSelectedItem(months[mn - 1]);
                        spinnerday.setValue(Integer.parseInt(p[2]));
                    }
                } catch (Exception ignored) {}
            }
        });

        AllAgentsView.getSelectionModel().addListSelectionListener(e -> {
            int r = AllAgentsView.getSelectedRow();
            if (r < 0) return;
            String uname = val(AllAgentsView, r, 1);
            comboUserAgents.setSelectedItem(uname);
            txtID.setText(agentMap.containsKey(uname) ? String.valueOf(agentMap.get(uname)) : "");
            txtContact.setText(val(AllAgentsView, r, 2));
            comboBoxVehicleType.setSelectedItem(val(AllAgentsView, r, 3));
            txtVehicleNumber.setText(val(AllAgentsView, r, 4));
            txtAreaHistory.setText(val(AllAgentsView, r, 5));
            comboboxavailability.setSelectedItem(val(AllAgentsView, r, 6));
        });

        addAgentButton.addActionListener(e -> {
            if (txtContact.getText().isEmpty()) { JOptionPane.showMessageDialog(null, "Please fill required fields!", "Error", JOptionPane.ERROR_MESSAGE); return; }
            String sel = (String) comboUserAgents.getSelectedItem();
            if (sel == null || !agentMap.containsKey(sel)) { JOptionPane.showMessageDialog(null, "Please select a valid agent!", "Error", JOptionPane.ERROR_MESSAGE); return; }
            int id = agentMap.get(sel);
            new Controller.DeliveryAgentController().addDeliveryAgent(
                new Model.DeliveryAgent(id, sel, txtContact.getText(),
                    vt(), txtVehicleNumber.getText(), txtAreaHistory.getText(), av()));
            JOptionPane.showMessageDialog(null, "Agent added!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearAgentFields(); loadAgentTable();
        });

        updateAgentButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(txtID.getText());
                String sel = (String) comboUserAgents.getSelectedItem();
                if (sel == null || !agentMap.containsKey(sel)) { JOptionPane.showMessageDialog(null, "Please select a valid agent!", "Error", JOptionPane.ERROR_MESSAGE); return; }
                if (!agentMap.get(sel).equals(id)) { JOptionPane.showMessageDialog(null, "ID does not match selected agent!", "Error", JOptionPane.ERROR_MESSAGE); return; }
                new Controller.DeliveryAgentController().updateDeliveryAgent(
                    new Model.DeliveryAgent(id, sel, txtContact.getText(), vt(), txtVehicleNumber.getText(), txtAreaHistory.getText(), av()));
                JOptionPane.showMessageDialog(null, "Agent updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearAgentFields(); loadAgentTable();
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(null, "Please select a valid agent.", "Error", JOptionPane.ERROR_MESSAGE); }
        });

        deleteAgentButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(txtID.getText());
                String sel = (String) comboUserAgents.getSelectedItem();
                if (sel == null || !agentMap.containsKey(sel)) { JOptionPane.showMessageDialog(null, "Invalid agent!", "Error", JOptionPane.ERROR_MESSAGE); return; }
                if (!agentMap.get(sel).equals(id)) { JOptionPane.showMessageDialog(null, "ID mismatch!", "Error", JOptionPane.ERROR_MESSAGE); return; }
                boolean assigned = false;
                try (Connection conn = Utility.DBConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM deliveries WHERE agentID=? AND deliveryStatus NOT IN ('Delivered','Failed')")) {
                    stmt.setInt(1, id); ResultSet rs = stmt.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) assigned = true;
                } catch (Exception ex) { ex.printStackTrace(); return; }
                if (assigned) { JOptionPane.showMessageDialog(null, "Agent has active deliveries!", "Warning", JOptionPane.WARNING_MESSAGE); return; }
                Model.DeliveryAgent a = new Model.DeliveryAgent(); a.setAgentID(id);
                new Controller.DeliveryAgentController().deleteDeliveryAgent(a);
                JOptionPane.showMessageDialog(null, "Agent deleted!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearAgentFields(); loadAgentTable();
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(null, "Please select a valid agent.", "Error", JOptionPane.ERROR_MESSAGE); }
        });

        userdata.getSelectionModel().addListSelectionListener(e -> {
            int r = userdata.getSelectedRow();
            if (r < 0) return;
            txtemail.setText(val(userdata, r, 0));
            txtusername.setText(val(userdata, r, 1));
            txtpassword.setText(val(userdata, r, 2));
            comboboxrole.setSelectedItem(val(userdata, r, 3));
        });

        btnadduser.addActionListener(e -> {
            if (txtemail.getText().isEmpty() || txtusername.getText().isEmpty() || txtpassword.getText().isEmpty()) { JOptionPane.showMessageDialog(null, "Fill all fields!", "Error", JOptionPane.ERROR_MESSAGE); return; }
            Controller.UsersController c = new Controller.UsersController();
            if (c.addUser(txtemail.getText(), txtusername.getText(), txtpassword.getText(), role())) { JOptionPane.showMessageDialog(null, "User added!", "Success", JOptionPane.INFORMATION_MESSAGE); loadUserTable(); clearUserFields(); }
            else JOptionPane.showMessageDialog(null, "Failed to add user!", "Error", JOptionPane.ERROR_MESSAGE);
        });

        btnupdateuser.addActionListener(e -> {
            if (txtemail.getText().isEmpty() || txtusername.getText().isEmpty() || txtpassword.getText().isEmpty()) { JOptionPane.showMessageDialog(null, "Fill all fields!", "Error", JOptionPane.ERROR_MESSAGE); return; }
            Controller.UsersController c = new Controller.UsersController();
            if (c.updateUser(txtemail.getText(), txtusername.getText(), txtpassword.getText(), role())) { JOptionPane.showMessageDialog(null, "User updated!", "Success", JOptionPane.INFORMATION_MESSAGE); loadUserTable(); clearUserFields(); }
            else JOptionPane.showMessageDialog(null, "Failed to update user!", "Error", JOptionPane.ERROR_MESSAGE);
        });

        btndeleteuser.addActionListener(e -> {
            if (txtemail.getText().isEmpty()) { JOptionPane.showMessageDialog(null, "Select a user!", "Error", JOptionPane.ERROR_MESSAGE); return; }
            Controller.UsersController c = new Controller.UsersController();
            if (c.deleteUser(txtemail.getText())) { JOptionPane.showMessageDialog(null, "User deleted!", "Success", JOptionPane.INFORMATION_MESSAGE); loadUserTable(); clearUserFields(); }
            else JOptionPane.showMessageDialog(null, "Failed to delete user!", "Error", JOptionPane.ERROR_MESSAGE);
        });

        btnclearuserfields.addActionListener(e -> clearUserFields());

        orderdatatable.getSelectionModel().addListSelectionListener(e -> {
            int r = orderdatatable.getSelectedRow();
            if (r < 0) return;
            txtorderorderid.setText(val(orderdatatable, r, 0));
            txtorderClientId.setText(val(orderdatatable, r, 1));
            txtordernotes.setText(val(orderdatatable, r, 2));
            comboBox2.setSelectedItem(val(orderdatatable, r, 3));
        });

        btnaddorder.addActionListener(e -> {
            if (txtorderClientId.getText().isEmpty()) { JOptionPane.showMessageDialog(null, "Fill required fields!", "Error", JOptionPane.ERROR_MESSAGE); return; }
            try {
                new Controller.OrdersController().addOrder(Integer.parseInt(txtorderClientId.getText()),
                    comboBox2.getSelectedItem() != null ? comboBox2.getSelectedItem().toString() : "Pending", txtordernotes.getText());
                JOptionPane.showMessageDialog(null, "Order added!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearOrderFields(); loadOrderTable();
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(null, "Invalid client ID!", "Error", JOptionPane.ERROR_MESSAGE); }
        });

        btnupdateorderbtn.addActionListener(e -> {
            if (txtorderorderid.getText().isEmpty()) { JOptionPane.showMessageDialog(null, "Select an order!", "Error", JOptionPane.ERROR_MESSAGE); return; }
            try {
                new Controller.OrdersController().updateOrder(Integer.parseInt(txtorderorderid.getText()),
                    Integer.parseInt(txtorderClientId.getText()),
                    comboBox2.getSelectedItem() != null ? comboBox2.getSelectedItem().toString() : "Pending", txtordernotes.getText());
                JOptionPane.showMessageDialog(null, "Order updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearOrderFields(); loadOrderTable();
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(null, "Invalid ID!", "Error", JOptionPane.ERROR_MESSAGE); }
        });

        btndeleteorder.addActionListener(e -> {
            if (txtorderorderid.getText().isEmpty()) { JOptionPane.showMessageDialog(null, "Select an order!", "Error", JOptionPane.ERROR_MESSAGE); return; }
            try {
                new Controller.OrdersController().deleteOrder(Integer.parseInt(txtorderorderid.getText()));
                JOptionPane.showMessageDialog(null, "Order deleted!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearOrderFields(); loadOrderTable();
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(null, "Invalid ID!", "Error", JOptionPane.ERROR_MESSAGE); }
        });

        btnclearfields.addActionListener(e -> clearOrderFields());

        new Controller.MonthlyReportController(this);
    }

    // ── paintComponent — draw blurred background on root panel ───────────────
    @Override
    protected void paintComponent(java.awt.Graphics g) {
        if (blurredBgImage != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(blurredBgImage, 0, 0, getWidth(), getHeight(), null);
            g2.dispose();
        } else {
            super.paintComponent(g);
        }
    }

    // ── initComponents — NetBeans Form Builder compatible ─────────────────────
    @SuppressWarnings("unchecked")
    private void initComponents() {
        tabbedPane1 = new javax.swing.JTabbedPane();
        tabbedPane1.setFont(FONT_BOLD);
        tabbedPane1.setOpaque(false);
        tabbedPane1.setBackground(new Color(0, 0, 0, 0));

        // ══════════════════ TAB 1: TRACK DELIVERIES ══════════════════
        orderbackpanel = new BgPanel(null);

        lbldeliveryid    = lbl("Delivery ID:");
        lblorderid       = lbl("Order ID:");
        lblassignedagentid = lbl("Agent ID:");
        JLabel lblStatus = lbl("Status:");
        JLabel lblDay    = lbl("Day:");
        JLabel lblMonth2 = lbl("Month:");
        JLabel lblYear2  = lbl("Year:");
        JLabel lblTSlot  = lbl("Time Slot:");

        txtdeliveryid      = field();
        txtorderid         = field();
        txtassignedagentid = field();

        comboBox1 = new javax.swing.JComboBox<>(new String[]{"Pending","In Transit","Delivered","Failed"});
        comboBox1.setFont(FONT_PLAIN);

        spinnerday = new javax.swing.JSpinner(new SpinnerNumberModel(1,1,31,1));
        spinnerday.setFont(FONT_PLAIN);

        comboBoxmonth = new javax.swing.JComboBox<>(new String[]{"January","February","March","April","May","June","July","August","September","October","November","December"});
        comboBoxmonth.setFont(FONT_PLAIN);

        comboBoxyear = new javax.swing.JComboBox<>();
        comboBoxyear.setFont(FONT_PLAIN);
        int cy = java.time.Year.now().getValue();
        for (int y = cy - 3; y <= cy + 2; y++) comboBoxyear.addItem(String.valueOf(y));

        comboBoxtimeslot = new javax.swing.JComboBox<>(new String[]{"Morning (8AM-12PM)","Afternoon (12PM-4PM)","Evening (4PM-8PM)"});
        comboBoxtimeslot.setFont(FONT_PLAIN);

        btnupdateorder = btn("Update Delivery", GREEN_DARK);
        btnrefreshtrack = btn("↻ Refresh", GREEN_MID);

        ordertable = new javax.swing.JTable();
        styleTable(ordertable);
        jScrollPane1 = new javax.swing.JScrollPane(ordertable);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(GREEN_MID,1,true));
        jScrollPane1.setOpaque(false);
        jScrollPane1.getViewport().setOpaque(false);

        // Layout for Track Deliveries tab
        orderbackpanel.setLayout(new javax.swing.GroupLayout(orderbackpanel));
        javax.swing.GroupLayout gl1 = (javax.swing.GroupLayout) orderbackpanel.getLayout();
        gl1.setHorizontalGroup(gl1.createParallelGroup()
            .addGroup(gl1.createSequentialGroup().addGap(20)
                .addGroup(gl1.createParallelGroup()
                    .addGroup(gl1.createSequentialGroup()
                        .addGroup(gl1.createParallelGroup()
                            .addComponent(lbldeliveryid).addComponent(lblorderid).addComponent(lblassignedagentid).addComponent(lblStatus).addComponent(lblDay).addComponent(lblTSlot))
                        .addGap(15)
                        .addGroup(gl1.createParallelGroup()
                            .addComponent(txtdeliveryid,javax.swing.GroupLayout.PREFERRED_SIZE,120,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtorderid,javax.swing.GroupLayout.PREFERRED_SIZE,120,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtassignedagentid,javax.swing.GroupLayout.PREFERRED_SIZE,120,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(comboBox1,javax.swing.GroupLayout.PREFERRED_SIZE,150,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(gl1.createSequentialGroup()
                                .addComponent(spinnerday,javax.swing.GroupLayout.PREFERRED_SIZE,60,javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(8).addComponent(lblMonth2).addGap(5)
                                .addComponent(comboBoxmonth,javax.swing.GroupLayout.PREFERRED_SIZE,130,javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(8).addComponent(lblYear2).addGap(5)
                                .addComponent(comboBoxyear,javax.swing.GroupLayout.PREFERRED_SIZE,80,javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(comboBoxtimeslot,javax.swing.GroupLayout.PREFERRED_SIZE,200,javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(gl1.createSequentialGroup()
                        .addComponent(btnupdateorder).addGap(10).addComponent(btnrefreshtrack))
                    .addComponent(jScrollPane1,850,850,Short.MAX_VALUE))
                .addGap(20)));
        gl1.setVerticalGroup(gl1.createSequentialGroup().addGap(15)
            .addGroup(gl1.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lbldeliveryid).addComponent(txtdeliveryid,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl1.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblorderid).addComponent(txtorderid,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl1.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblassignedagentid).addComponent(txtassignedagentid,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl1.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblStatus).addComponent(comboBox1,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl1.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblDay).addComponent(spinnerday,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lblMonth2).addComponent(comboBoxmonth,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lblYear2).addComponent(comboBoxyear,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl1.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblTSlot).addComponent(comboBoxtimeslot,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12)
            .addGroup(gl1.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(btnupdateorder).addComponent(btnrefreshtrack)).addGap(10)
            .addComponent(jScrollPane1,280,280,Short.MAX_VALUE).addGap(15));

        // ══════════════════ TAB 2: MANAGE AGENTS ══════════════════
        AgentManagerPanel = new BgPanel(null);

        IDlbl           = lbl("Agent ID:");
        Namelbl         = lbl("Name:");
        contactlbl      = lbl("Contact:");
        vehicletypelbl  = lbl("Vehicle Type:");
        vehiclenumberlbl= lbl("Vehicle No:");
        JLabel historyLbl = lbl("History:");
        availabilitylbl = lbl("Availability:");

        txtID            = field(); txtID.setEditable(false);
        txtContact       = field();
        txtVehicleNumber = field();

        comboUserAgents = new javax.swing.JComboBox<>();
        comboUserAgents.setFont(FONT_PLAIN);

        comboBoxVehicleType = new javax.swing.JComboBox<>(new String[]{"Bike","Car","Van","Truck"});
        comboBoxVehicleType.setFont(FONT_PLAIN);

        comboboxavailability = new javax.swing.JComboBox<>(new String[]{"Available","Unavailable"});
        comboboxavailability.setFont(FONT_PLAIN);

        txtAreaHistory = new javax.swing.JTextArea();
        txtAreaHistory.setFont(FONT_PLAIN);
        txtAreaHistory.setRows(3);
        jScrollPaneHistory = new javax.swing.JScrollPane(txtAreaHistory);
        jScrollPaneHistory.setBorder(BorderFactory.createLineBorder(GREEN_MID,1,true));
        jScrollPaneHistory.setOpaque(false);
        jScrollPaneHistory.getViewport().setOpaque(false);

        addAgentButton    = btn("Add Agent",    GREEN_DARK);
        updateAgentButton = btn("Update Agent", GREEN_MID);
        deleteAgentButton = btn("Delete Agent", new Color(198,40,40));
        clearbtn          = btn("Clear",        new Color(117,117,117));
        btnrefreshagents  = btn("↻ Refresh",    GREEN_MID);

        AllAgentsView = new javax.swing.JTable();
        styleTable(AllAgentsView);
        jScrollPane2 = new javax.swing.JScrollPane(AllAgentsView);
        jScrollPane2.setBorder(BorderFactory.createLineBorder(GREEN_MID,1,true));
        jScrollPane2.setOpaque(false);
        jScrollPane2.getViewport().setOpaque(false);

        AgentManagerPanel.setLayout(new javax.swing.GroupLayout(AgentManagerPanel));
        javax.swing.GroupLayout gl2 = (javax.swing.GroupLayout) AgentManagerPanel.getLayout();
        gl2.setHorizontalGroup(gl2.createParallelGroup()
            .addGroup(gl2.createSequentialGroup().addGap(20)
                .addGroup(gl2.createParallelGroup()
                    .addGroup(gl2.createSequentialGroup()
                        .addGroup(gl2.createParallelGroup()
                            .addComponent(IDlbl).addComponent(Namelbl).addComponent(contactlbl).addComponent(vehicletypelbl).addComponent(vehiclenumberlbl).addComponent(historyLbl).addComponent(availabilitylbl))
                        .addGap(15)
                        .addGroup(gl2.createParallelGroup()
                            .addComponent(txtID,javax.swing.GroupLayout.PREFERRED_SIZE,120,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(comboUserAgents,javax.swing.GroupLayout.PREFERRED_SIZE,200,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtContact,javax.swing.GroupLayout.PREFERRED_SIZE,200,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(comboBoxVehicleType,javax.swing.GroupLayout.PREFERRED_SIZE,150,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtVehicleNumber,javax.swing.GroupLayout.PREFERRED_SIZE,150,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPaneHistory,javax.swing.GroupLayout.PREFERRED_SIZE,200,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(comboboxavailability,javax.swing.GroupLayout.PREFERRED_SIZE,150,javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(gl2.createSequentialGroup()
                        .addComponent(addAgentButton).addGap(8).addComponent(updateAgentButton).addGap(8)
                        .addComponent(deleteAgentButton).addGap(8).addComponent(clearbtn).addGap(8).addComponent(btnrefreshagents))
                    .addComponent(jScrollPane2,850,850,Short.MAX_VALUE))
                .addGap(20)));
        gl2.setVerticalGroup(gl2.createSequentialGroup().addGap(15)
            .addGroup(gl2.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(IDlbl).addComponent(txtID,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl2.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(Namelbl).addComponent(comboUserAgents,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl2.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(contactlbl).addComponent(txtContact,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl2.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(vehicletypelbl).addComponent(comboBoxVehicleType,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl2.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(vehiclenumberlbl).addComponent(txtVehicleNumber,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl2.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(historyLbl).addComponent(jScrollPaneHistory,javax.swing.GroupLayout.PREFERRED_SIZE,70,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl2.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(availabilitylbl).addComponent(comboboxavailability,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12)
            .addGroup(gl2.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(addAgentButton).addComponent(updateAgentButton).addComponent(deleteAgentButton).addComponent(clearbtn).addComponent(btnrefreshagents)).addGap(10)
            .addComponent(jScrollPane2,220,220,Short.MAX_VALUE).addGap(15));

        // ══════════════════ TAB 3: MANAGE ORDERS ══════════════════
        javax.swing.JPanel ordersPanel = new BgPanel(null);

        lblordersorderid = lbl("Order ID:");
        lblclientidlabel = lbl("Client ID:");
        lblordernotes    = lbl("Notes:");
        lblorderstatus   = lbl("Status:");

        txtorderorderid  = field();
        txtorderClientId = field();
        txtordernotes    = field();

        comboBox2 = new javax.swing.JComboBox<>(new String[]{"Pending","Processing","Shipped","Delivered","Cancelled"});
        comboBox2.setFont(FONT_PLAIN);

        btnaddorder       = btn("Add Order",    GREEN_DARK);
        btnupdateorderbtn = btn("Update Order", GREEN_MID);
        btndeleteorder    = btn("Delete Order", new Color(198,40,40));
        btnclearfields    = btn("Clear",        new Color(117,117,117));
        btnrefreshorders  = btn("↻ Refresh",    GREEN_MID);

        orderdatatable = new javax.swing.JTable();
        styleTable(orderdatatable);
        jScrollPane3 = new javax.swing.JScrollPane(orderdatatable);
        jScrollPane3.setBorder(BorderFactory.createLineBorder(GREEN_MID,1,true));
        jScrollPane3.setOpaque(false);
        jScrollPane3.getViewport().setOpaque(false);

        ordersPanel.setLayout(new javax.swing.GroupLayout(ordersPanel));
        javax.swing.GroupLayout gl3 = (javax.swing.GroupLayout) ordersPanel.getLayout();
        gl3.setHorizontalGroup(gl3.createParallelGroup()
            .addGroup(gl3.createSequentialGroup().addGap(20)
                .addGroup(gl3.createParallelGroup()
                    .addGroup(gl3.createSequentialGroup()
                        .addGroup(gl3.createParallelGroup()
                            .addComponent(lblordersorderid).addComponent(lblclientidlabel).addComponent(lblordernotes).addComponent(lblorderstatus))
                        .addGap(15)
                        .addGroup(gl3.createParallelGroup()
                            .addComponent(txtorderorderid,javax.swing.GroupLayout.PREFERRED_SIZE,120,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtorderClientId,javax.swing.GroupLayout.PREFERRED_SIZE,120,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtordernotes,javax.swing.GroupLayout.PREFERRED_SIZE,250,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(comboBox2,javax.swing.GroupLayout.PREFERRED_SIZE,180,javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(gl3.createSequentialGroup()
                        .addComponent(btnaddorder).addGap(8).addComponent(btnupdateorderbtn).addGap(8)
                        .addComponent(btndeleteorder).addGap(8).addComponent(btnclearfields).addGap(8).addComponent(btnrefreshorders))
                    .addComponent(jScrollPane3,850,850,Short.MAX_VALUE))
                .addGap(20)));
        gl3.setVerticalGroup(gl3.createSequentialGroup().addGap(15)
            .addGroup(gl3.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblordersorderid).addComponent(txtorderorderid,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl3.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblclientidlabel).addComponent(txtorderClientId,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl3.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblordernotes).addComponent(txtordernotes,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl3.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblorderstatus).addComponent(comboBox2,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12)
            .addGroup(gl3.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(btnaddorder).addComponent(btnupdateorderbtn).addComponent(btndeleteorder).addComponent(btnclearfields).addComponent(btnrefreshorders)).addGap(10)
            .addComponent(jScrollPane3,350,350,Short.MAX_VALUE).addGap(15));

        // ══════════════════ TAB 4: MANAGE USERS ══════════════════
        javax.swing.JPanel usersPanel = new BgPanel(null);

        lblemail    = lbl("Email:");
        lblusername = lbl("Username:");
        lblpassword = lbl("Password:");
        lblrole     = lbl("Role:");

        txtemail    = field();
        txtusername = field();
        txtpassword = field();

        comboboxrole = new javax.swing.JComboBox<>(new String[]{"admin","client","agent"});
        comboboxrole.setFont(FONT_PLAIN);

        btnadduser       = btn("Add User",    GREEN_DARK);
        btnupdateuser    = btn("Update User", GREEN_MID);
        btndeleteuser    = btn("Delete User", new Color(198,40,40));
        btnclearuserfields = btn("Clear",     new Color(117,117,117));
        btnrefreshusers  = btn("↻ Refresh",   GREEN_MID);

        userdata = new javax.swing.JTable();
        styleTable(userdata);
        jScrollPane4 = new javax.swing.JScrollPane(userdata);
        jScrollPane4.setBorder(BorderFactory.createLineBorder(GREEN_MID,1,true));
        jScrollPane4.setOpaque(false);
        jScrollPane4.getViewport().setOpaque(false);

        usersPanel.setLayout(new javax.swing.GroupLayout(usersPanel));
        javax.swing.GroupLayout gl4 = (javax.swing.GroupLayout) usersPanel.getLayout();
        gl4.setHorizontalGroup(gl4.createParallelGroup()
            .addGroup(gl4.createSequentialGroup().addGap(20)
                .addGroup(gl4.createParallelGroup()
                    .addGroup(gl4.createSequentialGroup()
                        .addGroup(gl4.createParallelGroup()
                            .addComponent(lblemail).addComponent(lblusername).addComponent(lblpassword).addComponent(lblrole))
                        .addGap(15)
                        .addGroup(gl4.createParallelGroup()
                            .addComponent(txtemail,javax.swing.GroupLayout.PREFERRED_SIZE,220,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtusername,javax.swing.GroupLayout.PREFERRED_SIZE,220,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtpassword,javax.swing.GroupLayout.PREFERRED_SIZE,220,javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(comboboxrole,javax.swing.GroupLayout.PREFERRED_SIZE,150,javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(gl4.createSequentialGroup()
                        .addComponent(btnadduser).addGap(8).addComponent(btnupdateuser).addGap(8)
                        .addComponent(btndeleteuser).addGap(8).addComponent(btnclearuserfields).addGap(8).addComponent(btnrefreshusers))
                    .addComponent(jScrollPane4,850,850,Short.MAX_VALUE))
                .addGap(20)));
        gl4.setVerticalGroup(gl4.createSequentialGroup().addGap(15)
            .addGroup(gl4.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblemail).addComponent(txtemail,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl4.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblusername).addComponent(txtusername,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl4.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblpassword).addComponent(txtpassword,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(gl4.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblrole).addComponent(comboboxrole,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12)
            .addGroup(gl4.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(btnadduser).addComponent(btnupdateuser).addComponent(btndeleteuser).addComponent(btnclearuserfields).addComponent(btnrefreshusers)).addGap(10)
            .addComponent(jScrollPane4,350,350,Short.MAX_VALUE).addGap(15));

        // ══════════════════ TAB 5: REPORTS ══════════════════
        reportsbackpanel = new BgPanel(null);

        lblgeneratemonthlyreports = new JLabel("Generate Monthly Report");
        lblgeneratemonthlyreports.setFont(FONT_TITLE);
        lblgeneratemonthlyreports.setForeground(GREEN_DARK);

        lblyear  = lbl("Year:");
        lblmonth = lbl("Month:");

        comboBoxYear = new javax.swing.JComboBox<>();
        comboBoxYear.setFont(FONT_PLAIN);
        int currY = java.time.Year.now().getValue();
        for (int y = currY - 5; y <= currY + 1; y++) comboBoxYear.addItem(String.valueOf(y));
        comboBoxYear.setSelectedItem(String.valueOf(currY));

        comboBoxMonth = new javax.swing.JComboBox<>(new String[]{"January","February","March","April","May","June","July","August","September","October","November","December"});
        comboBoxMonth.setFont(FONT_PLAIN);

        btnGenerate = btn("Generate", new Color(2,136,209));

        lbltotalorders     = lbl("Total Orders:");
        JLabel lblRevenue  = lbl("Total Revenue:");
        lbltotaldeliveries = lbl("Total Deliveries:");
        lblfaileddeliveries= lbl("Failed Deliveries:");
        JLabel lblLowStock = lbl("Low Stock Items:");

        lblTotalOrdersNumber    = resultLbl();
        lblTotalRevenueNumber   = resultLbl();
        lblTotalDeliveriesNumber= resultLbl();
        lblFailedDeliveriesNumber=resultLbl();
        lblLowStockItemsNumber  = resultLbl();

        reportsbackpanel.setLayout(new javax.swing.GroupLayout(reportsbackpanel));
        javax.swing.GroupLayout gl5 = (javax.swing.GroupLayout) reportsbackpanel.getLayout();
        gl5.setHorizontalGroup(gl5.createParallelGroup()
            .addGroup(gl5.createSequentialGroup().addGap(20)
                .addGroup(gl5.createParallelGroup()
                    .addComponent(lblgeneratemonthlyreports)
                    .addGroup(gl5.createSequentialGroup()
                        .addComponent(lblyear).addGap(10)
                        .addComponent(comboBoxYear,javax.swing.GroupLayout.PREFERRED_SIZE,100,javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20).addComponent(lblmonth).addGap(10)
                        .addComponent(comboBoxMonth,javax.swing.GroupLayout.PREFERRED_SIZE,130,javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20).addComponent(btnGenerate))
                    .addGroup(gl5.createSequentialGroup()
                        .addGroup(gl5.createParallelGroup()
                            .addComponent(lbltotalorders).addComponent(lblRevenue).addComponent(lbltotaldeliveries).addComponent(lblfaileddeliveries).addComponent(lblLowStock))
                        .addGap(20)
                        .addGroup(gl5.createParallelGroup()
                            .addComponent(lblTotalOrdersNumber).addComponent(lblTotalRevenueNumber).addComponent(lblTotalDeliveriesNumber).addComponent(lblFailedDeliveriesNumber).addComponent(lblLowStockItemsNumber))))
                .addGap(20)));
        gl5.setVerticalGroup(gl5.createSequentialGroup().addGap(20)
            .addComponent(lblgeneratemonthlyreports).addGap(20)
            .addGroup(gl5.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblyear).addComponent(comboBoxYear,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lblmonth).addComponent(comboBoxMonth,javax.swing.GroupLayout.PREFERRED_SIZE,30,javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnGenerate)).addGap(25)
            .addGroup(gl5.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lbltotalorders).addComponent(lblTotalOrdersNumber)).addGap(12)
            .addGroup(gl5.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblRevenue).addComponent(lblTotalRevenueNumber)).addGap(12)
            .addGroup(gl5.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lbltotaldeliveries).addComponent(lblTotalDeliveriesNumber)).addGap(12)
            .addGroup(gl5.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblfaileddeliveries).addComponent(lblFailedDeliveriesNumber)).addGap(12)
            .addGroup(gl5.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(lblLowStock).addComponent(lblLowStockItemsNumber)).addGap(20));

        // ══════════════════ ASSEMBLE TABS ══════════════════
        tabbedPane1.addTab("Track Deliveries", orderbackpanel);
        tabbedPane1.addTab("Manage Agents",    AgentManagerPanel);
        tabbedPane1.addTab("Manage Orders",    ordersPanel);
        tabbedPane1.addTab("Manage Users",     usersPanel);
        tabbedPane1.addTab("Reports",          reportsbackpanel);

        setPreferredSize(new Dimension(960, 640));
        setLayout(new BorderLayout());
        setOpaque(false);
        add(tabbedPane1, BorderLayout.CENTER);
    }

    // ── Style helpers ─────────────────────────────────────────────────────────
    private JLabel lbl(String text) {
        JLabel l = new JLabel(text); l.setFont(FONT_BOLD); l.setForeground(GREEN_DARK); return l;
    }
    private JLabel resultLbl() {
        JLabel l = new JLabel("-"); l.setFont(FONT_BOLD); l.setForeground(new Color(2,136,209)); return l;
    }
    // ── Transparent panel — passes paint through to adminView background ──────
    private static class TransparentPanel extends javax.swing.JPanel {
        TransparentPanel() { setOpaque(false); }
        @Override protected void paintComponent(java.awt.Graphics g) {
            // do nothing — background shows through from parent
        }
    }

    private JTextField field() {
        JTextField tf = new JTextField(); tf.setFont(FONT_PLAIN);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(GREEN_MID,1,true), new javax.swing.border.EmptyBorder(4,8,4,8)));
        return tf;
    }
    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text); b.setFont(FONT_BOLD);
        b.setBackground(bg); b.setForeground(WHITE); b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(7,16,7,16)); return b;
    }
    private void styleTable(javax.swing.JTable t) {
        t.setFont(FONT_PLAIN); t.setRowHeight(26);
        t.getTableHeader().setFont(FONT_BOLD);
        t.getTableHeader().setBackground(GREEN_MID);
        t.getTableHeader().setForeground(WHITE);
        t.setGridColor(GREEN_ACCENT);
        t.setSelectionBackground(GREEN_ACCENT);
        t.setSelectionForeground(GREEN_DARK);
        t.setOpaque(false);
        t.setBackground(new Color(255, 255, 255, 180));
    }
    private String val(javax.swing.JTable t, int r, int c) {
        Object v = t.getValueAt(r, c); return v != null ? v.toString() : "";
    }
    private String vt() { return comboBoxVehicleType.getSelectedItem() != null ? comboBoxVehicleType.getSelectedItem().toString() : ""; }
    private String av() { return comboboxavailability.getSelectedItem() != null ? comboboxavailability.getSelectedItem().toString() : "Available"; }
    private String role() { return comboboxrole.getSelectedItem() != null ? comboboxrole.getSelectedItem().toString() : "client"; }

    // ── Table loaders ─────────────────────────────────────────────────────────
    private void loadAgentUsers() {
        if (comboUserAgents == null) return;
        try (Connection conn = Utility.DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT userid, username FROM users WHERE role = 'agent'");
             ResultSet rs = stmt.executeQuery()) {
            comboUserAgents.removeAllItems(); agentMap.clear();
            while (rs.next()) {
                int uid = rs.getInt("userid"); String name = rs.getString("username");
                comboUserAgents.addItem(name); agentMap.put(name, uid);
            }
        } catch (SQLException e) { JOptionPane.showMessageDialog(null, "Error loading agents: " + e.getMessage()); }
        comboUserAgents.addActionListener(e -> {
            String sel = (String) comboUserAgents.getSelectedItem();
            txtID.setText(sel != null && agentMap.containsKey(sel) ? String.valueOf(agentMap.get(sel)) : "");
        });
    }

    private void loadDeliveryTable() {
        List<Delivery> list = new DeliveryDAO().getAllDeliveries();
        String[] cols = {"Delivery ID","Order ID","Agent ID","Scheduled Date","Time Slot","Status"};
        String[][] data = new String[list.size()][cols.length];
        for (int i = 0; i < list.size(); i++) {
            Delivery d = list.get(i);
            data[i] = new String[]{String.valueOf(d.getDeliveryID()), String.valueOf(d.getOrderID()), String.valueOf(d.getAgentID()), d.getScheduledDate(), d.getTimeSlot(), d.getDeliveryStatus()};
        }
        ordertable.setModel(new DefaultTableModel(data, cols));
    }

    private void loadAgentTable() {
        java.util.List<Model.DeliveryAgent> list = new Model.DeliveryAgentDAO().getAllAgents();
        String[] cols = {"ID","Name","Contact","Vehicle Type","Vehicle Number","History","Availability"};
        String[][] data = new String[list.size()][cols.length];
        for (int i = 0; i < list.size(); i++) {
            Model.DeliveryAgent a = list.get(i);
            data[i] = new String[]{String.valueOf(a.getAgentID()), a.getAgentName(), a.getAgentContact(), a.getVehicleType(), a.getVehicleNumber(), a.getDeliveryHistory(), a.getAvailability()};
        }
        AllAgentsView.setModel(new DefaultTableModel(data, cols));
    }

    private void loadUserTable() {
        Controller.UsersController ctrl = new Controller.UsersController();
        java.util.List<Model.Users> list = ctrl.getAllUsers();
        String[] cols = {"Email","Username","Password","Role"};
        String[][] data = new String[list.size()][cols.length];
        for (int i = 0; i < list.size(); i++) {
            Model.Users u = list.get(i);
            data[i] = new String[]{u.getEmail(), u.getUsername(), u.getPassword(), ctrl.getUserRole(u.getEmail())};
        }
        userdata.setModel(new DefaultTableModel(data, cols));
        loadAgentUsers();
    }

    private void loadOrderTable() {
        java.util.List<Model.Orders> list = new Controller.OrdersController().getAllOrders();
        String[] cols = {"Order ID","Client ID","Notes","Status","Total Amount"};
        String[][] data = new String[list.size()][cols.length];
        for (int i = 0; i < list.size(); i++) {
            Model.Orders o = list.get(i);
            data[i] = new String[]{String.valueOf(o.getOrderID()), String.valueOf(o.getClientID()), o.getOrderNotes() != null ? o.getOrderNotes() : "", o.getOrderStatus(), String.valueOf(o.getTotalAmount())};
        }
        orderdatatable.setModel(new DefaultTableModel(data, cols));
    }

    // ── ID helpers ────────────────────────────────────────────────────────────
    private int getNextAgentID() {
        int max = 0;
        for (Model.DeliveryAgent a : new Model.DeliveryAgentDAO().getAllAgents()) if (a.getAgentID() > max) max = a.getAgentID();
        return max + 1;
    }
    private void setNextAgentID() { txtID.setText(String.valueOf(getNextAgentID())); }

    private int getNextOrderID() {
        int max = 0;
        for (Model.Orders o : new Controller.OrdersController().getAllOrders()) if (o.getOrderID() > max) max = o.getOrderID();
        return max + 1;
    }
    private void setNextOrderID() { txtorderid.setText(String.valueOf(getNextOrderID())); }

    private int getNextDeliveryID() {
        int max = 0;
        for (Delivery d : new DeliveryDAO().getAllDeliveries()) if (d.getDeliveryID() > max) max = d.getDeliveryID();
        return max + 1;
    }
    public void setNextDeliveryID() { txtdeliveryid.setText(String.valueOf(getNextDeliveryID())); }

    // ── Clear helpers ─────────────────────────────────────────────────────────
    private void clearAgentFields() {
        txtID.setText("");
        if (comboUserAgents != null) comboUserAgents.setSelectedIndex(-1);
        txtContact.setText("");
        if (comboBoxVehicleType != null) comboBoxVehicleType.setSelectedIndex(0);
        txtVehicleNumber.setText("");
        txtAreaHistory.setText("");
        comboboxavailability.setSelectedItem("Available");
    }
    private void clearUserFields() { txtemail.setText(""); txtusername.setText(""); txtpassword.setText(""); comboboxrole.setSelectedIndex(0); }
    private void clearOrderFields() {
        txtorderorderid.setText(""); txtorderClientId.setText(loggedInUserId != null ? String.valueOf(loggedInUserId) : "");
        txtordernotes.setText(""); txtassignedagentid.setText(""); comboBox2.setSelectedIndex(0);
    }

    // ── Getters for MonthlyReportController ──────────────────────────────────
    public JComboBox<String> getComboBoxMonth()          { return comboBoxMonth; }
    public JComboBox<String> getComboBoxYear()           { return comboBoxYear; }
    public JButton getBtnGenerate()                      { return btnGenerate; }
    public JLabel getLblTotalOrdersNumber()              { return lblTotalOrdersNumber; }
    public JLabel getLblTotalRevenueNumber()             { return lblTotalRevenueNumber; }
    public JLabel getLblTotalDeliveriesNumber()          { return lblTotalDeliveriesNumber; }
    public JLabel getLblFailedDeliveriesNumber()         { return lblFailedDeliveriesNumber; }
    public JLabel getLblLowStockItemsNumber()            { return lblLowStockItemsNumber; }
    public JPanel getMainPanel()                         { return this; }

    // ── Main ──────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        new Model.OrderStatusPoller().startPolling();
        View.loginView.main(new String[]{});
    }
}
package View;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.io.IOException;
import javax.imageio.ImageIO;

public class agentView extends javax.swing.JPanel {

    private static final Color GREEN_DARK   = new Color(27, 94, 32);
    private static final Color GREEN_MID    = new Color(56, 142, 60);
    private static final Color GREEN_LIGHT  = new Color(232, 245, 233);
    private static final Color GREEN_ACCENT = new Color(165, 214, 167);
    private static final Color WHITE        = Color.WHITE;
    private static final Font  FONT_BOLD    = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font  FONT_PLAIN   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font  FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 16);

    // Background image
    private BufferedImage bgImage;
    private BufferedImage blurredBgImage;

    // ── Declared fields ───────────────────────────────────────────────────────
    private javax.swing.JTabbedPane tabbedPane1;

    // My Deliveries tab
    private javax.swing.JPanel      orderbackpanel;
    private javax.swing.JLabel      lblwelcome, txtagent, lblorderid, lblstatus, lblscheduleddate, lbltimeslot, lblAssignedOrders;
    private javax.swing.JTextField  txtorderid, txttimeslot;
    private javax.swing.JComboBox<String> comboBox1, comboBoxmonth, comboBoxyear;
    private javax.swing.JSpinner    spinnerday;
    private javax.swing.JCheckBox   availableCheckBox;
    private javax.swing.JButton     btnupdatedelivery, btnclearfields, btnrefreshorders;
    private javax.swing.JTable      ordertable;
    private javax.swing.JScrollPane jScrollPane1;

    // Notifications tab
    private javax.swing.JPanel      notificationsTab;
    private javax.swing.JLabel      lblNotif;
    private javax.swing.JButton     refreshButton, deleteButton, clearAllButton;
    private javax.swing.JTable      table1;
    private javax.swing.JScrollPane jScrollPane2;

    // Business logic
    private int agentId = -1;
    private String agentName = "";
    private Controller.AgentOrdersController agentOrdersController;

    // ── Background Image Panel ────────────────────────────────────────────────
    /**
     * A JPanel that paints a blurred background image underneath all children.
     * Children should be opaque=false so the image shows through.
     */
    private class BgPanel extends JPanel {
        BgPanel(LayoutManager lm) {
            super(lm);
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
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
    }

    /**
     * A semi-transparent wrapper panel (white 55% alpha) for placing over bg.
     */
    private static class GlassPanel extends JPanel {
        private final Color fill;
        GlassPanel(LayoutManager lm, Color fill) {
            super(lm);
            this.fill = fill;
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.dispose();
        }
    }

    // ── Blur helper ───────────────────────────────────────────────────────────
    private static BufferedImage blurImage(BufferedImage src, int radius) {
        int size   = radius * 2 + 1;
        float[] k  = new float[size * size];
        java.util.Arrays.fill(k, 1f / (size * size));
        // Apply multiple passes for stronger blur
        BufferedImage result = src;
        for (int pass = 0; pass < 3; pass++) {
            result = new ConvolveOp(new Kernel(size, size, k),
                                   ConvolveOp.EDGE_NO_OP, null).filter(result, null);
        }
        return result;
    }

    // ── Constructor ───────────────────────────────────────────────────────────
    public agentView(int agentId, String agentName) {
        // Load background image
        try {
            bgImage = ImageIO.read(
                getClass().getResource("/View/photos/agent.png"));
            blurredBgImage = blurImage(bgImage, 6);
        } catch (IOException | IllegalArgumentException e) {
            bgImage = null; blurredBgImage = null;
        }

        initComponents();
        this.agentId   = agentId;
        this.agentName = agentName;
        this.agentOrdersController = new Controller.AgentOrdersController();

        txtagent.setText(agentName);

        loadAssignedOrdersTable(agentId);
        loadAgentNotifications(agentId);

        // Load current availability
        try {
            for (Model.DeliveryAgent a : new Model.DeliveryAgentDAO().getAllAgents()) {
                if (a.getAgentID() == this.agentId) {
                    availableCheckBox.setSelected("Available".equalsIgnoreCase(a.getAvailability()));
                    break;
                }
            }
        } catch (Exception ignored) {}

        availableCheckBox.addActionListener(e -> {
            String newAvail = availableCheckBox.isSelected() ? "Available" : "Unavailable";
            try {
                Model.DeliveryAgentDAO dao = new Model.DeliveryAgentDAO();
                Model.DeliveryAgent a = new Model.DeliveryAgent();
                a.setAgentID(this.agentId);
                a.setAvailability(newAvail);
                for (Model.DeliveryAgent da : dao.getAllAgents()) {
                    if (da.getAgentID() == this.agentId) {
                        a.setAgentName(da.getAgentName());
                        a.setAgentContact(da.getAgentContact());
                        a.setVehicleType(da.getVehicleType());
                        a.setVehicleNumber(da.getVehicleNumber());
                        a.setDeliveryHistory(da.getDeliveryHistory());
                        break;
                    }
                }
                new Controller.DeliveryAgentController().updateDeliveryAgent(a);
                JOptionPane.showMessageDialog(null, "Availability updated to: " + newAvail);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnupdatedelivery.addActionListener(e -> {
            try {
                String orderIdStr = txtorderid.getText();
                if (orderIdStr.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please select an order first.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String status   = comboBox1.getSelectedItem().toString();
                int year        = Integer.parseInt(comboBoxyear.getSelectedItem().toString());
                int month       = java.time.Month.valueOf(comboBoxmonth.getSelectedItem().toString().toUpperCase()).getValue();
                int day         = (int) spinnerday.getValue();
                String sDate    = String.format("%04d-%02d-%02d", year, month, day);
                String timeSlot = txttimeslot.getText();
                String deliveryIdStr = "";
                for (Model.Delivery d : new Model.DeliveryDAO().getAllDeliveries()) {
                    if (d.getOrderID() == Integer.parseInt(orderIdStr) && d.getAgentID() == agentId) {
                        deliveryIdStr = String.valueOf(d.getDeliveryID()); break;
                    }
                }
                if (deliveryIdStr.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "No delivery found for this order.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                new Controller.TrackDeliveryController().updateDeliveryProgress(
                    deliveryIdStr, orderIdStr, String.valueOf(agentId), sDate, timeSlot, status);
                loadAssignedOrdersTable(agentId);
                JOptionPane.showMessageDialog(null, "Delivery updated successfully.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnclearfields.addActionListener(e -> {
            txtorderid.setText("");
            if (comboBoxyear.getItemCount()  > 0) comboBoxyear.setSelectedIndex(0);
            if (comboBoxmonth.getItemCount() > 0) comboBoxmonth.setSelectedIndex(0);
            spinnerday.setValue(1);
            txttimeslot.setText("");
            if (ordertable != null) ordertable.clearSelection();
        });

        btnrefreshorders.addActionListener(e -> loadAssignedOrdersTable(this.agentId));
        refreshButton.addActionListener(e    -> loadAgentNotifications(this.agentId));

        deleteButton.addActionListener(e -> {
            int row = table1.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(null, "Please select a notification."); return; }
            String msg  = String.valueOf(table1.getValueAt(row, 0));
            String sent = String.valueOf(table1.getValueAt(row, 1));
            Model.AgentNotificationDAO dao = new Model.AgentNotificationDAO();
            int id = dao.getNotificationIdByMessageAndTimestamp(this.agentId, msg, sent);
            if (id != -1) { dao.deleteNotification(id); loadAgentNotifications(this.agentId); JOptionPane.showMessageDialog(null, "Notification deleted."); }
            else JOptionPane.showMessageDialog(null, "Notification not found.");
        });

        clearAllButton.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(null, "Clear all notifications?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                new Model.AgentNotificationDAO().clearAllNotificationsForAgent(this.agentId);
                loadAgentNotifications(this.agentId);
                JOptionPane.showMessageDialog(null, "All notifications cleared.");
            }
        });
    }

    // ── initComponents ─────────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private void initComponents() {
        tabbedPane1 = new javax.swing.JTabbedPane();
        tabbedPane1.setFont(FONT_BOLD);
        tabbedPane1.setOpaque(false);
        tabbedPane1.setBackground(new Color(0, 0, 0, 0));

        // ══════════════════ TAB 1: MY DELIVERIES ══════════════════
        // orderbackpanel = full BgPanel for this tab
        orderbackpanel = new BgPanel(new BorderLayout(0, 0));
        orderbackpanel.setBorder(new EmptyBorder(0, 0, 0, 0));

        // Header labels
        lblwelcome = new javax.swing.JLabel("Welcome,");
        lblwelcome.setFont(FONT_PLAIN);
        lblwelcome.setForeground(WHITE);

        txtagent = new javax.swing.JLabel("");
        txtagent.setFont(FONT_TITLE);
        txtagent.setForeground(GREEN_ACCENT);

        // Form labels
        lblorderid        = lbl("Order ID:");
        lblstatus         = lbl("Status:");
        lblscheduleddate  = lbl("Scheduled Date:");
        lbltimeslot       = lbl("Time Slot:");
        lblAssignedOrders = lbl("My Assigned Orders:");

        // Fields
        txtorderid = field();
        txtorderid.setEditable(false);
        txtorderid.setBackground(new Color(245, 245, 245));

        txttimeslot = field();

        // Combos
        comboBox1 = new javax.swing.JComboBox<>(new String[]{"Pending","In Transit","Delivered","Failed"});
        comboBox1.setFont(FONT_PLAIN);

        spinnerday = new javax.swing.JSpinner(new SpinnerNumberModel(1, 1, 31, 1));
        spinnerday.setFont(FONT_PLAIN);

        comboBoxmonth = new javax.swing.JComboBox<>(new String[]{
            "January","February","March","April","May","June",
            "July","August","September","October","November","December"});
        comboBoxmonth.setFont(FONT_PLAIN);

        comboBoxyear = new javax.swing.JComboBox<>();
        comboBoxyear.setFont(FONT_PLAIN);
        int cy = java.time.Year.now().getValue();
        for (int y = cy - 2; y <= cy + 2; y++) comboBoxyear.addItem(String.valueOf(y));

        availableCheckBox = new javax.swing.JCheckBox("Available for Delivery");
        availableCheckBox.setFont(FONT_BOLD);
        availableCheckBox.setForeground(GREEN_DARK);
        availableCheckBox.setOpaque(false);

        // Buttons
        btnupdatedelivery = btn("✔ Update Delivery", GREEN_DARK);
        btnclearfields    = btn("✕ Clear Fields",    new Color(117, 117, 117));
        btnrefreshorders  = btn("↻ Refresh",         GREEN_MID);

        // Table — transparent
        ordertable = new javax.swing.JTable();
        styleTable(ordertable);
        ordertable.setOpaque(false);
        ordertable.setBackground(new Color(255, 255, 255, 0));

        jScrollPane1 = new javax.swing.JScrollPane(ordertable);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(GREEN_MID, 1, true));
        jScrollPane1.setOpaque(false);
        jScrollPane1.getViewport().setOpaque(false);
        jScrollPane1.getViewport().setBackground(new Color(255, 255, 255, 60));

        // Header panel — semi-transparent dark green bar
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 8)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(27, 94, 32, 210));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(8, 15, 8, 15));
        header.add(lblwelcome);
        header.add(txtagent);

        // Form panel — fully transparent, just border for grouping
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setBorder(BorderFactory.createCompoundBorder(
            new TitledBorder(BorderFactory.createLineBorder(new Color(56,142,60,180), 1, true),
                " Update Delivery ", TitledBorder.LEFT, TitledBorder.TOP, FONT_BOLD, GREEN_DARK),
            new EmptyBorder(10, 15, 10, 15)));

        javax.swing.GroupLayout formGL = new javax.swing.GroupLayout(form);
        form.setLayout(formGL);

        // Date row sub-panel
        JPanel dateRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        dateRow.setOpaque(false);
        JLabel lblDay = new JLabel("Day:"); lblDay.setFont(FONT_PLAIN); lblDay.setForeground(GREEN_DARK);
        JLabel lblMon = new JLabel("  Month:"); lblMon.setFont(FONT_PLAIN); lblMon.setForeground(GREEN_DARK);
        JLabel lblYr  = new JLabel("  Year:"); lblYr.setFont(FONT_PLAIN); lblYr.setForeground(GREEN_DARK);
        spinnerday.setPreferredSize(new Dimension(60, 30));
        comboBoxmonth.setPreferredSize(new Dimension(130, 30));
        comboBoxyear.setPreferredSize(new Dimension(80, 30));
        spinnerday.setOpaque(false);
        dateRow.add(lblDay); dateRow.add(spinnerday);
        dateRow.add(lblMon); dateRow.add(comboBoxmonth);
        dateRow.add(lblYr);  dateRow.add(comboBoxyear);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.add(btnupdatedelivery);
        btnRow.add(btnclearfields);
        btnRow.add(btnrefreshorders);

        formGL.setHorizontalGroup(formGL.createParallelGroup()
            .addGroup(formGL.createSequentialGroup()
                .addGroup(formGL.createParallelGroup()
                    .addComponent(lblorderid).addComponent(lblstatus)
                    .addComponent(lblscheduleddate).addComponent(lbltimeslot))
                .addGap(15)
                .addGroup(formGL.createParallelGroup()
                    .addComponent(txtorderid, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(comboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(dateRow)
                    .addComponent(txttimeslot, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)))
            .addComponent(availableCheckBox)
            .addComponent(btnRow)
            .addComponent(lblAssignedOrders)
            .addComponent(jScrollPane1, 820, 820, Short.MAX_VALUE));

        formGL.setVerticalGroup(formGL.createSequentialGroup()
            .addGroup(formGL.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(lblorderid)
                .addComponent(txtorderid, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(formGL.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(lblstatus)
                .addComponent(comboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addGroup(formGL.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(lblscheduleddate)
                .addComponent(dateRow)).addGap(10)
            .addGroup(formGL.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(lbltimeslot)
                .addComponent(txttimeslot, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(10)
            .addComponent(availableCheckBox).addGap(10)
            .addComponent(btnRow).addGap(10)
            .addComponent(lblAssignedOrders).addGap(6)
            .addComponent(jScrollPane1, 220, 220, Short.MAX_VALUE));

        // Semi-transparent overlay wrapper — white 40% so blur shows through
        GlassPanel formWrap = new GlassPanel(new BorderLayout(), new Color(255, 255, 255, 100));
        formWrap.setBorder(new EmptyBorder(15, 20, 15, 20));
        formWrap.add(form, BorderLayout.CENTER);

        orderbackpanel.add(header, BorderLayout.NORTH);
        orderbackpanel.add(formWrap, BorderLayout.CENTER);

        // ══════════════════ TAB 2: NOTIFICATIONS ══════════════════
        notificationsTab = new BgPanel(null);

        lblNotif = new javax.swing.JLabel("My Notifications");
        lblNotif.setFont(FONT_TITLE);
        lblNotif.setForeground(GREEN_DARK);

        refreshButton  = btn("↻ Refresh",         GREEN_MID);
        deleteButton   = btn("🗑 Delete Selected", new Color(198, 40, 40));
        clearAllButton = btn("✕ Clear All",        new Color(117, 117, 117));

        // Table — transparent
        table1 = new javax.swing.JTable();
        styleTable(table1);
        table1.setOpaque(false);
        table1.setBackground(new Color(255, 255, 255, 0));

        jScrollPane2 = new javax.swing.JScrollPane(table1);
        jScrollPane2.setBorder(BorderFactory.createLineBorder(GREEN_MID, 1, true));
        jScrollPane2.setOpaque(false);
        jScrollPane2.getViewport().setOpaque(false);
        jScrollPane2.getViewport().setBackground(new Color(255, 255, 255, 60));

        // Glass wrapper for the whole notifications content
        GlassPanel notifGlass = new GlassPanel(null, new Color(232, 245, 233, 180));
        notifGlass.setBorder(new EmptyBorder(15, 20, 15, 20));

        javax.swing.GroupLayout notifGL = new javax.swing.GroupLayout(notifGlass);
        notifGlass.setLayout(notifGL);
        notifGL.setHorizontalGroup(notifGL.createParallelGroup()
            .addGroup(notifGL.createSequentialGroup()
                .addGroup(notifGL.createParallelGroup()
                    .addGroup(notifGL.createSequentialGroup()
                        .addComponent(lblNotif).addGap(15).addComponent(refreshButton))
                    .addComponent(jScrollPane2, 820, 820, Short.MAX_VALUE)
                    .addGroup(notifGL.createSequentialGroup()
                        .addComponent(deleteButton).addGap(10).addComponent(clearAllButton)))));
        notifGL.setVerticalGroup(notifGL.createSequentialGroup().addGap(5)
            .addGroup(notifGL.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(lblNotif).addComponent(refreshButton)).addGap(10)
            .addComponent(jScrollPane2, 380, 380, Short.MAX_VALUE).addGap(10)
            .addGroup(notifGL.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(deleteButton).addComponent(clearAllButton)).addGap(5));

        notificationsTab.setLayout(new BorderLayout());
        notificationsTab.add(notifGlass, BorderLayout.CENTER);

        // ══════════════════ ASSEMBLE ══════════════════
        tabbedPane1.addTab("  My Deliveries  ",  orderbackpanel);
        tabbedPane1.addTab("  Notifications  ",  notificationsTab);

        setPreferredSize(new Dimension(900, 600));
        setLayout(new BorderLayout());
        setOpaque(false);
        add(tabbedPane1, BorderLayout.CENTER);
    }

    // ── paintComponent — draw background on the root panel ───────────────────
    @Override
    protected void paintComponent(Graphics g) {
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

    // ── Style helpers ─────────────────────────────────────────────────────────
    private JLabel lbl(String text) {
        JLabel l = new JLabel(text); l.setFont(FONT_BOLD); l.setForeground(GREEN_DARK);
        l.setOpaque(false); return l;
    }
    private JTextField field() {
        JTextField tf = new JTextField(); tf.setFont(FONT_PLAIN);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(GREEN_MID, 1, true), new EmptyBorder(5, 8, 5, 8)));
        return tf;
    }
    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text); b.setFont(FONT_BOLD);
        b.setBackground(bg); b.setForeground(WHITE); b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16)); return b;
    }
    private void styleTable(javax.swing.JTable t) {
        t.setFont(FONT_PLAIN); t.setRowHeight(26);
        t.getTableHeader().setFont(FONT_BOLD);
        t.getTableHeader().setBackground(new Color(56, 142, 60, 200));
        t.getTableHeader().setForeground(WHITE);
        t.getTableHeader().setOpaque(true);
        t.setGridColor(GREEN_ACCENT);
        t.setSelectionBackground(new Color(165, 214, 167, 180));
        t.setSelectionForeground(GREEN_DARK);
    }

    // ── Load tables ───────────────────────────────────────────────────────────
    private void loadAssignedOrdersTable(int agentId) {
        DefaultTableModel m = new DefaultTableModel(
            new String[]{"Order ID","Client ID","Status","Total Amount","Created On","Notes"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Model.Orders o : agentOrdersController.getOrdersForAgent(agentId))
            m.addRow(new Object[]{o.getOrderID(), o.getClientID(), o.getOrderStatus(),
                o.getTotalAmount(), o.getCreatedOn(), o.getOrderNotes()});
        if (ordertable != null) {
            ordertable.setModel(m);
            ordertable.getSelectionModel().addListSelectionListener(e -> {
                int row = ordertable.getSelectedRow();
                if (row >= 0) txtorderid.setText(String.valueOf(ordertable.getValueAt(row, 0)));
            });
        }
    }

    private void loadAgentNotifications(int agentId) {
        DefaultTableModel m = new DefaultTableModel(new String[]{"Message","Sent On"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Model.AgentNotification n : new Model.AgentNotificationDAO().getNotificationsByAgentId(agentId))
            m.addRow(new Object[]{n.getMessage(), n.getSentOn()});
        if (table1 != null) table1.setModel(m);
    }

    public JTabbedPane getMainPanel() { return tabbedPane1; }

    public static void main(String[] args) {
        JOptionPane.showMessageDialog(null, "Please login as a delivery agent.", "Access Denied", JOptionPane.WARNING_MESSAGE);
        loginView.main(new String[]{});
    }
}
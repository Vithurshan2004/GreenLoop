package View;

import Controller.LoginController;
import Model.UsersDAO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class loginView extends JFrame {

    // Variables declaration
    private JTabbedPane tabs;
    private JFormattedTextField txtloginemail;
    private JPasswordField txtloginpassword;
    private JButton btnlogin;
    private JPasswordField txtregisterpassword;
    private JTextField txtregisterusername;
    private JTextField txtregisteremail;
    private JButton btnregister;
    private JLabel lblloginemail;
    private JLabel lblloginpassword;
    private JLabel lblregisterusername;
    private JLabel lblregisteremail;
    private JLabel lblregisterpassword;
    private JPanel registerbackpanel;
    private JPanel loginbackpanel;
    // End of variables declaration

    public loginView() {
        initComponents();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        tabs = new JTabbedPane();
        loginbackpanel = new ImagePanel();
        lblloginemail = new JLabel();
        txtloginemail = new JFormattedTextField();
        lblloginpassword = new JLabel();
        txtloginpassword = new JPasswordField();
        btnlogin = new JButton();
        registerbackpanel = new ImagePanel();
        lblregisterusername = new JLabel();
        txtregisterusername = new JTextField();
        lblregisteremail = new JLabel();
        txtregisteremail = new JTextField();
        lblregisterpassword = new JLabel();
        txtregisterpassword = new JPasswordField();
        btnregister = new JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("GreenLoop \u2014 Login");
        setMinimumSize(new java.awt.Dimension(580, 400));

        tabs.setBackground(new java.awt.Color(232, 245, 233));
        tabs.setFont(new java.awt.Font("Segoe UI", 1, 13));

        // ── LOGIN PANEL ──

        JLabel lblLoginTitle = new JLabel("Welcome Back");
        lblLoginTitle.setFont(new java.awt.Font("Segoe UI", 1, 22));
        lblLoginTitle.setForeground(new java.awt.Color(27, 94, 32));
        lblLoginTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        JLabel lblLoginSub = new JLabel("Sign in to GreenLoop");
        lblLoginSub.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblLoginSub.setForeground(new java.awt.Color(80, 80, 80));
        lblLoginSub.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblloginemail.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblloginemail.setForeground(new java.awt.Color(27, 94, 32));
        lblloginemail.setText("Email:");

        txtloginemail.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtloginemail.setPreferredSize(new java.awt.Dimension(220, 35));

        lblloginpassword.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblloginpassword.setForeground(new java.awt.Color(27, 94, 32));
        lblloginpassword.setText("Password:");

        txtloginpassword.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtloginpassword.setPreferredSize(new java.awt.Dimension(220, 35));

        btnlogin.setBackground(new java.awt.Color(93, 64, 55));
        btnlogin.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnlogin.setForeground(new java.awt.Color(255, 255, 255));
        btnlogin.setText("Login");
        btnlogin.setFocusPainted(false);
        btnlogin.setPreferredSize(new java.awt.Dimension(200, 40));
        btnlogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnloginActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout loginLayout = new javax.swing.GroupLayout(loginbackpanel);
        loginbackpanel.setLayout(loginLayout);
        loginLayout.setHorizontalGroup(
            loginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addGroup(loginLayout.createSequentialGroup()
                    .addContainerGap(50, Short.MAX_VALUE)
                    .addGroup(loginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                        .addComponent(lblLoginTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)
                        .addComponent(lblLoginSub, javax.swing.GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)
                        .addGroup(loginLayout.createSequentialGroup()
                            .addComponent(lblloginemail, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtloginemail, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE))
                        .addGroup(loginLayout.createSequentialGroup()
                            .addComponent(lblloginpassword, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtloginpassword, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE))
                        .addComponent(btnlogin, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addContainerGap(50, Short.MAX_VALUE))
        );
        loginLayout.setVerticalGroup(
            loginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(loginLayout.createSequentialGroup()
                    .addGap(25)
                    .addComponent(lblLoginTitle)
                    .addGap(5)
                    .addComponent(lblLoginSub)
                    .addGap(25)
                    .addGroup(loginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblloginemail)
                        .addComponent(txtloginemail, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(12)
                    .addGroup(loginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblloginpassword)
                        .addComponent(txtloginpassword, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(20)
                    .addComponent(btnlogin, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(30, Short.MAX_VALUE))
        );

        tabs.addTab("  Login  ", loginbackpanel);

        // ── REGISTER PANEL ──

        JLabel lblRegTitle = new JLabel("Create Account");
        lblRegTitle.setFont(new java.awt.Font("Segoe UI", 1, 22));
        lblRegTitle.setForeground(new java.awt.Color(27, 94, 32));
        lblRegTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        JLabel lblRegSub = new JLabel("Join GreenLoop today");
        lblRegSub.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblRegSub.setForeground(new java.awt.Color(80, 80, 80));
        lblRegSub.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblregisterusername.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblregisterusername.setForeground(new java.awt.Color(27, 94, 32));
        lblregisterusername.setText("Username:");

        txtregisterusername.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtregisterusername.setPreferredSize(new java.awt.Dimension(220, 35));

        lblregisteremail.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblregisteremail.setForeground(new java.awt.Color(27, 94, 32));
        lblregisteremail.setText("Email:");

        txtregisteremail.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtregisteremail.setPreferredSize(new java.awt.Dimension(220, 35));

        lblregisterpassword.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblregisterpassword.setForeground(new java.awt.Color(27, 94, 32));
        lblregisterpassword.setText("Password:");

        txtregisterpassword.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtregisterpassword.setPreferredSize(new java.awt.Dimension(220, 35));

        btnregister.setBackground(new java.awt.Color(93,64,55));
        btnregister.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnregister.setForeground(new java.awt.Color(255, 255, 255));
        btnregister.setText("Register");
        btnregister.setFocusPainted(false);
        btnregister.setPreferredSize(new java.awt.Dimension(200, 40));
        btnregister.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnregisterActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout registerLayout = new javax.swing.GroupLayout(registerbackpanel);
        registerbackpanel.setLayout(registerLayout);
        registerLayout.setHorizontalGroup(
            registerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addGroup(registerLayout.createSequentialGroup()
                    .addContainerGap(50, Short.MAX_VALUE)
                    .addGroup(registerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                        .addComponent(lblRegTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)
                        .addComponent(lblRegSub, javax.swing.GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)
                        .addGroup(registerLayout.createSequentialGroup()
                            .addComponent(lblregisterusername, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtregisterusername, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE))
                        .addGroup(registerLayout.createSequentialGroup()
                            .addComponent(lblregisteremail, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtregisteremail, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE))
                        .addGroup(registerLayout.createSequentialGroup()
                            .addComponent(lblregisterpassword, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtregisterpassword, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE))
                        .addComponent(btnregister, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addContainerGap(50, Short.MAX_VALUE))
        );
        registerLayout.setVerticalGroup(
            registerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(registerLayout.createSequentialGroup()
                    .addGap(25)
                    .addComponent(lblRegTitle)
                    .addGap(5)
                    .addComponent(lblRegSub)
                    .addGap(20)
                    .addGroup(registerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblregisterusername)
                        .addComponent(txtregisterusername, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(12)
                    .addGroup(registerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblregisteremail)
                        .addComponent(txtregisteremail, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(12)
                    .addGroup(registerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblregisterpassword)
                        .addComponent(txtregisterpassword, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(20)
                    .addComponent(btnregister, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(25, Short.MAX_VALUE))
        );

        tabs.addTab("  Register  ", registerbackpanel);

        getContentPane().add(tabs, java.awt.BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);

    }// </editor-fold>

    private void btnloginActionPerformed(java.awt.event.ActionEvent evt) {
        String email = txtloginemail.getText();
        String password = new String(txtloginpassword.getPassword());
        LoginController controller = new LoginController();
        String role = controller.login(email, password);
        if (role != null) {
            if (role.equals("admin")) {
                adminView view = new adminView(email);
                JFrame frame = new JFrame("GreenLoop \u2014 Admin");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(1000, 650);
                frame.setLocationRelativeTo(null);
                frame.setContentPane(view.getMainPanel());
                frame.getContentPane().setBackground(new java.awt.Color(0, 0, 0, 0));
                frame.setVisible(true);
                dispose();
            } else if (role.equals("client")) {
                UsersDAO usersDAO = new UsersDAO();
                String username = usersDAO.getUsernameByEmail(email);
                int clientId = usersDAO.getUserIdByEmail(email);
                clientView view = new clientView(clientId, username);
                JFrame frame = new JFrame("GreenLoop \u2014 Client");
                frame.setContentPane(view.getMainPanel());
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(950, 600);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                dispose();
            } else if (role.equals("agent")) {
                UsersDAO usersDAO = new UsersDAO();
                String agentName = usersDAO.getUsernameByEmail(email);
                int agentId = usersDAO.getUserIdByEmail(email);
                agentView view = new agentView(agentId, agentName);
                JFrame frame = new JFrame("GreenLoop \u2014 Delivery Agent");
                frame.setContentPane(view.getMainPanel());
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(900, 600);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                dispose();
            }
        } else {
            JOptionPane.showMessageDialog(loginbackpanel, "Invalid credentials.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnregisterActionPerformed(java.awt.event.ActionEvent evt) {
        String username = txtregisterusername.getText();
        String email = txtregisteremail.getText();
        String password = new String(txtregisterpassword.getPassword());
        LoginController controller = new LoginController();
        boolean registered = controller.register(username, email, password, "client");
        if (registered) {
            JOptionPane.showMessageDialog(registerbackpanel, "Registration successful! You can now log in.");
            tabs.setSelectedIndex(0);
        } else {
            JOptionPane.showMessageDialog(registerbackpanel, "Registration failed. Email may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Background Image Panel ──
    private static class ImagePanel extends JPanel {
        private Image bgImage;

        public ImagePanel() {
            try {
                java.net.URL imgURL = getClass().getClassLoader().getResource("View/photos/bag2.png");
                if (imgURL != null) {
                    bgImage = new javax.swing.ImageIcon(imgURL).getImage();
                }
                if (bgImage == null) {
                    String base = System.getProperty("user.dir");
                    String[] paths = {
                        base + "/src/View/photos/bag2.png",
                        base + "\\src\\View\\photos\\bag2.png",
                        base + "/View/photos/bag2.png"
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
        SwingUtilities.invokeLater(() -> {
            new loginView().setVisible(true);
        });
    }
}
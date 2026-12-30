package com.oleholehpos.view;

import com.oleholehpos.controller.AuthController;
import com.oleholehpos.util.AssetUtil;
import com.oleholehpos.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LoginFrame extends JFrame {
    private final AuthController authController = new AuthController();
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginFrame() {
        setTitle("Login - Toko Oleh-Oleh Nusantara POS");
        setSize(1024, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        setLayout(new GridLayout(1, 2));
        add(createLeftPanel());
        add(createRightPanel());
    }

    private JPanel createLeftPanel() {
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(Theme.DARK_BG);
        leftPanel.setBorder(BorderFactory.createEmptyBorder(40, 48, 40, 48));

        JPanel contentBox = new JPanel(new BorderLayout(0, 14));
        contentBox.setBackground(Theme.DARK_BG);
        contentBox.setPreferredSize(new Dimension(380, 420));

        JLabel lblImage = new JLabel("", SwingConstants.CENTER);
        lblImage.setPreferredSize(new Dimension(380, 380));
        lblImage.setOpaque(true);
        lblImage.setBackground(Theme.CHARCOAL);

        ImageIcon banner = AssetUtil.loadIcon("login-banner.jpg", 380, 380);
        if (banner != null) {
            lblImage.setIcon(banner);
        } else {
            lblImage.setText("assets/login-banner.jpg");
            lblImage.setForeground(Theme.MUTED_ON_DARK);
            lblImage.setFont(Theme.MONO_MD);
        }

        JPanel captionRow = new JPanel(new BorderLayout());
        captionRow.setBackground(Theme.DARK_BG);

        JLabel lblBrand = new JLabel("Toko Oleh-Oleh Nusantara");
        lblBrand.setForeground(Theme.ON_CHARCOAL);
        lblBrand.setFont(Theme.LABEL_LG);

        JLabel lblVersion = new JLabel("POS v1.0");
        lblVersion.setForeground(Theme.MUTED_ON_DARK);
        lblVersion.setFont(Theme.MONO_MD);

        captionRow.add(lblBrand, BorderLayout.WEST);
        captionRow.add(lblVersion, BorderLayout.EAST);

        contentBox.add(lblImage, BorderLayout.CENTER);
        contentBox.add(captionRow, BorderLayout.SOUTH);

        leftPanel.add(contentBox);
        return leftPanel;
    }

    private JPanel createRightPanel() {
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Theme.SURFACE);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.CHARCOAL);
        card.setBorder(BorderFactory.createEmptyBorder(34, 34, 28, 34));
        card.setPreferredSize(new Dimension(360, 370));

        JPanel headerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        headerRow.setBackground(Theme.CHARCOAL);
        headerRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        ImageIcon storeIcon = AssetUtil.loadIcon("ic-store.png", 22, 22);
        if (storeIcon != null) {
            headerRow.add(new JLabel(storeIcon));
        }

        JLabel lblTitle = new JLabel("Login");
        lblTitle.setForeground(Theme.ON_CHARCOAL);
        lblTitle.setFont(Theme.HEADLINE_LG);
        headerRow.add(lblTitle);
        card.add(headerRow);

        card.add(Box.createRigidArea(new Dimension(0, 12)));

        JLabel lblKey = new JLabel();
        lblKey.setAlignmentX(Component.CENTER_ALIGNMENT);
        ImageIcon keyIcon = AssetUtil.loadIcon("ic-key.png", 16, 16);
        if (keyIcon != null) {
            lblKey.setIcon(keyIcon);
        } else {
            lblKey.setText("•");
            lblKey.setForeground(Theme.ON_CHARCOAL);
        }
        card.add(lblKey);

        card.add(Box.createRigidArea(new Dimension(0, 20)));

        JLabel lblUser = new JLabel("username");
        lblUser.setForeground(Theme.SOFT_GRAY);
        lblUser.setFont(Theme.BODY_SM);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel userWrap = new JPanel(new BorderLayout(0, 6));
        userWrap.setBackground(Theme.CHARCOAL);
        userWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        txtUsername = Theme.createSharpTextField(Theme.SOFT_GRAY, Theme.ON_SOFT_GRAY);
        txtUsername.setPreferredSize(new Dimension(290, 38));
        userWrap.add(lblUser, BorderLayout.NORTH);
        userWrap.add(txtUsername, BorderLayout.CENTER);
        card.add(userWrap);

        card.add(Box.createRigidArea(new Dimension(0, 14)));

        JLabel lblPass = new JLabel("password");
        lblPass.setForeground(Theme.SOFT_GRAY);
        lblPass.setFont(Theme.BODY_SM);

        JPanel passWrap = new JPanel(new BorderLayout(0, 6));
        passWrap.setBackground(Theme.CHARCOAL);
        passWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        txtPassword = Theme.createSharpPasswordField(Theme.SOFT_GRAY, Theme.ON_SOFT_GRAY);
        txtPassword.setPreferredSize(new Dimension(290, 38));
        passWrap.add(lblPass, BorderLayout.NORTH);
        passWrap.add(txtPassword, BorderLayout.CENTER);
        card.add(passWrap);

        card.add(Box.createRigidArea(new Dimension(0, 24)));

        btnLogin = Theme.createSharpButton("login", Theme.SOFT_GRAY, Theme.ON_SOFT_GRAY);
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.setPreferredSize(new Dimension(150, 38));
        btnLogin.setMaximumSize(new Dimension(150, 38));
        btnLogin.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());
        card.add(btnLogin);

        card.add(Box.createRigidArea(new Dimension(0, 18)));

        JPanel quickLinks = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        quickLinks.setBackground(Theme.CHARCOAL);
        quickLinks.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel linkAdmin = createQuickLink("Masuk sebagai Admin", "admin", "admin123");
        JLabel dot = new JLabel("•");
        dot.setForeground(Theme.MUTED_ON_DARK);
        JLabel linkKasir = createQuickLink("Masuk sebagai Kasir", "kasir1", "kasir123");

        quickLinks.add(linkAdmin);
        quickLinks.add(dot);
        quickLinks.add(linkKasir);
        card.add(quickLinks);

        rightPanel.add(card);
        return rightPanel;
    }

    private JLabel createQuickLink(String text, String username, String password) {
        JLabel label = new JLabel("<html><u>" + text + "</u></html>");
        label.setForeground(Theme.MUTED_ON_DARK);
        label.setFont(Theme.BODY_SM);
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                txtUsername.setText(username);
                txtPassword.setText(password);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                label.setForeground(Theme.ON_CHARCOAL);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                label.setForeground(Theme.MUTED_ON_DARK);
            }
        });
        return label;
    }

    private void prosesLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        authController.login(this, username, password);
    }
}
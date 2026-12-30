package com.oleholehpos.view;

import com.oleholehpos.controller.AuthController;
import com.oleholehpos.model.User;
import com.oleholehpos.util.IconUtil;
import com.oleholehpos.util.SessionManager;
import com.oleholehpos.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final AuthController authController = new AuthController();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, BasePanel> panelMap = new HashMap<>();
    private final Map<String, PillNavButton> navButtons = new LinkedHashMap<>();

    public MainFrame() {
        setTitle("Oleh-Oleh POS");
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int width = Math.min((int) (screen.width * 0.85), 1120);
        int height = Math.min((int) (screen.height * 0.85), 640);
        setSize(width, height);
        setMinimumSize(new Dimension(960, 580));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        tampilkanMenu("DASHBOARD");
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBackground(Theme.CHARCOAL);

        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setBackground(Theme.CHARCOAL);
        topSection.setBorder(BorderFactory.createEmptyBorder(18, 12, 16, 12));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        brandRow.setBackground(Theme.CHARCOAL);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        brandRow.add(new JLabel(IconUtil.create(IconUtil.Type.STORE, 18, Theme.ON_CHARCOAL)));

        JLabel lblBrand = new JLabel("Oleh-Oleh POS");
        lblBrand.setForeground(Theme.ON_CHARCOAL);
        lblBrand.setFont(Theme.TITLE_MD);
        brandRow.add(lblBrand);
        topSection.add(brandRow);

        topSection.add(Box.createRigidArea(new Dimension(0, 14)));

        User user = SessionManager.getCurrentUser();
        String username = user != null ? user.getUsername() : "guest";
        JPanel userBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        userBadge.setBackground(Theme.SOFT_GRAY);
        userBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        userBadge.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        userBadge.add(new JLabel(IconUtil.create(IconUtil.Type.USER, 18, Theme.ON_SOFT_GRAY)));

        JLabel lblUser = new JLabel(username);
        lblUser.setForeground(Theme.ON_SOFT_GRAY);
        lblUser.setFont(Theme.LABEL_LG);
        userBadge.add(lblUser);
        topSection.add(userBadge);

        topSection.add(Box.createRigidArea(new Dimension(0, 20)));

        tambahMenuSidebar(topSection, "beranda", "DASHBOARD", IconUtil.Type.HOME);
        tambahMenuSidebar(topSection, "transaksi", "TRANSAKSI", IconUtil.Type.TRANSAKSI);
        if (SessionManager.isAdmin()) {
            tambahMenuSidebar(topSection, "produk", "PRODUK", IconUtil.Type.PRODUK);
            tambahMenuSidebar(topSection, "kategori", "KATEGORI", IconUtil.Type.KATEGORI);
        }
        tambahMenuSidebar(topSection, "pelanggan", "PELANGGAN", IconUtil.Type.PELANGGAN);
        tambahMenuSidebar(topSection, "riwayat", "RIWAYAT", IconUtil.Type.RIWAYAT);
        if (SessionManager.isAdmin()) {
            tambahMenuSidebar(topSection, "laporan", "LAPORAN", IconUtil.Type.LAPORAN);
        }

        JButton btnLogout = Theme.createSharpButton("logout", Theme.SOFT_GRAY, Theme.ON_SOFT_GRAY);
        btnLogout.setPreferredSize(new Dimension(200, 42));
        btnLogout.addActionListener(e -> authController.logout(this));

        sidebar.add(topSection, BorderLayout.NORTH);
        sidebar.add(btnLogout, BorderLayout.SOUTH);

        contentPanel.setBackground(Theme.LIGHT_BG);
        BasePanel dashboardPanel = SessionManager.isAdmin()
                ? new AdminDashboardPanel(this)
                : new KasirDashboardPanel(this);
        daftarPanel("DASHBOARD", dashboardPanel);
        daftarPanel("PRODUK", new ProdukPanel());
        daftarPanel("KATEGORI", new KategoriPanel());
        daftarPanel("PELANGGAN", new PelangganPanel());
        daftarPanel("TRANSAKSI", new TransaksiPanel());
        daftarPanel("RIWAYAT", new RiwayatPanel());
        daftarPanel("LAPORAN", new LaporanPanel());

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private void tambahMenuSidebar(JPanel container, String label, String key, IconUtil.Type iconType) {
        PillNavButton btn = new PillNavButton(label, iconType);
        btn.addActionListener(e -> tampilkanMenu(key));
        navButtons.put(key, btn);
        container.add(btn);
        container.add(Box.createRigidArea(new Dimension(0, 6)));
    }

    private void daftarPanel(String key, BasePanel panel) {
        panelMap.put(key, panel);
        contentPanel.add(panel, key);
    }

    public void tampilkanMenu(String key) {
        BasePanel panel = panelMap.get(key);
        if (panel != null) {
            for (Map.Entry<String, PillNavButton> entry : navButtons.entrySet()) {
                entry.getValue().setActive(entry.getKey().equals(key));
            }
            panel.refreshData();
            cardLayout.show(contentPanel, key);
        }
    }

    private BasePanel buatPlaceholder(String judul) {
        return new BasePanel() {
            {
                setBackground(Theme.LIGHT_BG);
                setLayout(new GridBagLayout());
                JLabel lbl = new JLabel(judul);
                lbl.setFont(Theme.HEADLINE_MD);
                lbl.setForeground(Theme.ON_SURFACE_VARIANT);
                add(lbl);
            }

            @Override
            public void refreshData() {
            }
        };
    }

    private static class PillNavButton extends JButton {
        private final Icon activeIcon;
        private final Icon inactiveIcon;
        private boolean active = false;
        private boolean hovered = false;

        public PillNavButton(String text, IconUtil.Type iconType) {
            super(text);
            this.activeIcon = IconUtil.create(iconType, 16, Theme.ON_SOFT_GRAY);
            this.inactiveIcon = IconUtil.create(iconType, 16, Theme.ON_CHARCOAL);
            setIcon(inactiveIcon);
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(12);
            setFont(Theme.BODY_MD);
            setForeground(Theme.ON_CHARCOAL);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            setPreferredSize(new Dimension(176, 36));
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            setIcon(active ? activeIcon : inactiveIcon);
            setForeground(active ? Theme.ON_SOFT_GRAY : Theme.ON_CHARCOAL);
            setFont(active ? Theme.LABEL_LG : Theme.BODY_MD);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (active || hovered) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(active ? Theme.SOFT_GRAY : new Color(62, 62, 62));
                int arc = getHeight();
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
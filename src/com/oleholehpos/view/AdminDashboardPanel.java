package com.oleholehpos.view;

import com.oleholehpos.controller.DashboardController;
import com.oleholehpos.model.Produk;
import com.oleholehpos.util.FormatUtil;
import com.oleholehpos.util.IconUtil;
import com.oleholehpos.util.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

public class AdminDashboardPanel extends BasePanel {
    private final MainFrame mainFrame;
    private final DashboardController controller = new DashboardController();

    private JLabel lblNilaiOmzet;
    private JLabel lblSubOmzet;
    private JLabel lblNilaiTransaksi;
    private JLabel lblRataKeranjang;
    private JLabel lblBadgeStok;

    private DefaultTableModel modelStok;
    private DefaultTableModel modelExpired;

    public AdminDashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(Theme.LIGHT_BG);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        initComponents();
    }

    private void initComponents() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.LIGHT_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.OUTLINE_VARIANT),
                BorderFactory.createEmptyBorder(0, 0, 12, 0)
        ));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(Theme.LIGHT_BG);

        JLabel lblTitle = new JLabel("Dashboard Admin");
        lblTitle.setFont(Theme.HEADLINE_MD);
        lblTitle.setForeground(Theme.ON_SURFACE);

        String tglHariIni = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy", new Locale("id", "ID")));
        JLabel lblSubtitle = new JLabel("Ringkasan penjualan harian dan peringatan stok produk oleh-oleh • " + tglHariIni);
        lblSubtitle.setFont(Theme.BODY_SM);
        lblSubtitle.setForeground(Theme.ON_SURFACE_VARIANT);

        titleBox.add(lblTitle);
        titleBox.add(Box.createRigidArea(new Dimension(0, 2)));
        titleBox.add(lblSubtitle);

        JPanel actionBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBox.setBackground(Theme.LIGHT_BG);

        JButton btnProduk = Theme.createSharpButton("+ Produk", Theme.CHARCOAL, Theme.ON_CHARCOAL);
        btnProduk.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btnProduk.addActionListener(e -> mainFrame.tampilkanMenu("PRODUK"));

        JButton btnLaporan = Theme.createSharpButton("Laporan", Theme.SOFT_GRAY, Theme.ON_SOFT_GRAY);
        btnLaporan.setIcon(IconUtil.create(IconUtil.Type.LAPORAN, 14, Theme.ON_SOFT_GRAY));
        btnLaporan.setIconTextGap(8);
        btnLaporan.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btnLaporan.addActionListener(e -> mainFrame.tampilkanMenu("LAPORAN"));

        actionBox.add(btnProduk);
        actionBox.add(btnLaporan);

        header.add(titleBox, BorderLayout.WEST);
        header.add(actionBox, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(Theme.LIGHT_BG);

        JPanel kpiRow = new JPanel(new GridLayout(1, 2, 14, 0));
        kpiRow.setBackground(Theme.LIGHT_BG);

        JPanel cardOmzet = buatKartuKpi("OMZET HARI INI");
        lblNilaiOmzet = (JLabel) cardOmzet.getClientProperty("valueLabel");
        lblSubOmzet = (JLabel) cardOmzet.getClientProperty("subLabel");
        lblSubOmzet.setForeground(Theme.SUCCESS);
        lblSubOmzet.setText("Total penjualan terkonfirmasi hari ini");

        JPanel cardTransaksi = buatKartuKpi("TOTAL TRANSAKSI");
        lblNilaiTransaksi = (JLabel) cardTransaksi.getClientProperty("valueLabel");
        lblRataKeranjang = (JLabel) cardTransaksi.getClientProperty("subLabel");
        lblRataKeranjang.setForeground(Theme.ON_SURFACE_VARIANT);
        lblRataKeranjang.setText("Rata-rata keranjang Rp 0");

        kpiRow.add(cardOmzet);
        kpiRow.add(cardTransaksi);
        body.add(kpiRow, BorderLayout.NORTH);

        JPanel tableRow = new JPanel(new GridLayout(1, 2, 14, 0));
        tableRow.setBackground(Theme.LIGHT_BG);
        tableRow.setPreferredSize(new Dimension(0, 260));

        modelStok = new DefaultTableModel(new String[]{"Produk", "Pemasok", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tblStok = buatTabelBersih(modelStok);
        tblStok.getColumnModel().getColumn(0).setCellRenderer(new CleanTextRenderer(Theme.ON_SURFACE));
        tblStok.getColumnModel().getColumn(1).setCellRenderer(new CleanTextRenderer(Theme.ON_SURFACE_VARIANT));
        tblStok.getColumnModel().getColumn(2).setCellRenderer(new StatusBadgeRenderer(true));
        tblStok.getColumnModel().getColumn(2).setPreferredWidth(90);
        tblStok.getColumnModel().getColumn(2).setMaxWidth(105);

        lblBadgeStok = buatBadgeLabel("0 Produk", Theme.WARNING_BG, Theme.WARNING);
        JPanel cardStok = buatKartuTabel("Stok Menipis", IconUtil.Type.WARNING, Theme.WARNING, lblBadgeStok, tblStok);

        modelExpired = new DefaultTableModel(new String[]{"Produk", "Tgl Expired", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tblExpired = buatTabelBersih(modelExpired);
        tblExpired.getColumnModel().getColumn(0).setCellRenderer(new CleanTextRenderer(Theme.ON_SURFACE));
        tblExpired.getColumnModel().getColumn(1).setCellRenderer(new CleanTextRenderer(Theme.ON_SURFACE_VARIANT));
        tblExpired.getColumnModel().getColumn(2).setCellRenderer(new StatusBadgeRenderer(false));
        tblExpired.getColumnModel().getColumn(1).setPreferredWidth(95);
        tblExpired.getColumnModel().getColumn(1).setMaxWidth(105);
        tblExpired.getColumnModel().getColumn(2).setPreferredWidth(110);
        tblExpired.getColumnModel().getColumn(2).setMaxWidth(125);

        JLabel lblBadgeExp = buatBadgeLabel("Perlu Tindakan", Theme.ERROR_BG, Theme.ERROR);
        JPanel cardExpired = buatKartuTabel("Kedaluwarsa ≤ 14 Hari", IconUtil.Type.CALENDAR, Theme.ERROR, lblBadgeExp, tblExpired);

        tableRow.add(cardStok);
        tableRow.add(cardExpired);

        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setBackground(Theme.LIGHT_BG);
        tableWrap.add(tableRow, BorderLayout.NORTH);
        body.add(tableWrap, BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);
    }

    private JPanel buatKartuKpi(String judul) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Theme.SURFACE);
        card.setBorder(Theme.createOutlineBorder(14));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(Theme.LABEL_SM);
        lblJudul.setForeground(Theme.ON_SURFACE_VARIANT);

        JLabel lblNilai = new JLabel("0");
        lblNilai.setFont(Theme.HEADLINE_LG);
        lblNilai.setForeground(Theme.ON_SURFACE);

        JLabel lblSub = new JLabel(" ");
        lblSub.setFont(Theme.BODY_SM);

        card.add(lblJudul, BorderLayout.NORTH);
        card.add(lblNilai, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);

        card.putClientProperty("valueLabel", lblNilai);
        card.putClientProperty("subLabel", lblSub);
        return card;
    }

    private JPanel buatKartuTabel(String judul, IconUtil.Type iconType, Color iconColor, JLabel badge, JTable table) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.SURFACE);
        card.setBorder(BorderFactory.createLineBorder(Theme.OUTLINE_VARIANT, 1));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.SURFACE_MID),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.setBackground(Theme.SURFACE);
        titleRow.add(new JLabel(IconUtil.create(iconType, 16, iconColor)));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(Theme.LABEL_LG);
        lblJudul.setForeground(Theme.ON_SURFACE);
        titleRow.add(lblJudul);

        header.add(titleRow, BorderLayout.WEST);
        header.add(badge, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.SURFACE);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JTable buatTabelBersih(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(36);
        table.setFont(Theme.BODY_SM);
        table.setForeground(Theme.ON_SURFACE);
        table.setBackground(Theme.SURFACE);
        table.setGridColor(Theme.SURFACE_MID);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(Theme.SURFACE_LOW);
        table.setSelectionForeground(Theme.ON_SURFACE);

        table.getTableHeader().setDefaultRenderer(new CleanHeaderRenderer());
        table.getTableHeader().setPreferredSize(new Dimension(0, 32));
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    private JLabel buatBadgeLabel(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel(text);
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setForeground(fg);
        lbl.setFont(Theme.LABEL_SM);
        lbl.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        return lbl;
    }

    public void tampilkanRingkasan(int jumlahTransaksi, double totalOmzet) {
        lblNilaiOmzet.setText(FormatUtil.formatRupiah(totalOmzet));
        lblNilaiTransaksi.setText(jumlahTransaksi + " Transaksi");
        double rataRata = jumlahTransaksi > 0 ? totalOmzet / jumlahTransaksi : 0;
        lblRataKeranjang.setText("Rata-rata keranjang " + FormatUtil.formatRupiah(rataRata));
    }

    public void tampilkanStokMenipis(List<Produk> daftar) {
        modelStok.setRowCount(0);
        lblBadgeStok.setText(daftar.size() + " Produk");
        for (Produk p : daftar) {
            modelStok.addRow(new Object[]{
                    p.getNamaProduk(),
                    p.getPemasok() != null ? p.getPemasok() : "-",
                    p.getStok() + " " + p.getSatuan()
            });
        }
    }

    public void tampilkanKedaluwarsa(List<Produk> daftar) {
        modelExpired.setRowCount(0);
        LocalDate today = LocalDate.now();
        for (Produk p : daftar) {
            long sisaHari = ChronoUnit.DAYS.between(today, p.getTanggalKedaluwarsa());
            String statusText = sisaHari < 0 ? "Sudah Expired" : (sisaHari == 0 ? "Hari Ini" : sisaHari + " Hari Lagi");
            modelExpired.addRow(new Object[]{
                    p.getNamaProduk(),
                    FormatUtil.formatTanggal(p.getTanggalKedaluwarsa()),
                    statusText
            });
        }
    }

    @Override
    public void refreshData() {
        controller.muatDashboardAdmin(this);
    }

    private static class CleanHeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel lbl = new JLabel(value != null ? value.toString() : "");
            lbl.setOpaque(true);
            lbl.setBackground(Theme.SURFACE);
            lbl.setForeground(Theme.ON_SURFACE_VARIANT);
            lbl.setFont(Theme.LABEL_SM);
            boolean isLast = column == table.getColumnCount() - 1;
            lbl.setHorizontalAlignment(isLast ? SwingConstants.RIGHT : SwingConstants.LEFT);
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.OUTLINE_VARIANT),
                    BorderFactory.createEmptyBorder(0, 14, 0, 14)
            ));
            return lbl;
        }
    }

    private static class CleanTextRenderer extends DefaultTableCellRenderer {
        private final Color textColor;

        public CleanTextRenderer(Color textColor) {
            this.textColor = textColor;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setForeground(textColor);
            lbl.setBackground(isSelected ? Theme.SURFACE_LOW : Theme.SURFACE);
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            return lbl;
        }
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        private final boolean isStokMode;

        public StatusBadgeRenderer(boolean isStokMode) {
            this.isStokMode = isStokMode;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel wrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 6));
            wrap.setBackground(isSelected ? Theme.SURFACE_LOW : Theme.SURFACE);

            String text = value != null ? value.toString() : "";
            boolean critical = isCritical(text);

            JLabel badge = new JLabel(text);
            badge.setOpaque(true);
            badge.setFont(Theme.LABEL_SM);
            badge.setBackground(critical ? Theme.ERROR_BG : Theme.WARNING_BG);
            badge.setForeground(critical ? Theme.ERROR : Theme.WARNING);
            badge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

            wrap.add(badge);
            return wrap;
        }

        private boolean isCritical(String text) {
            if (isStokMode) {
                try {
                    int qty = Integer.parseInt(text.split(" ")[0]);
                    return qty <= 3;
                } catch (Exception e) {
                    return false;
                }
            }
            if (text.contains("Expired") || text.contains("Hari Ini")) return true;
            try {
                int hari = Integer.parseInt(text.split(" ")[0]);
                return hari <= 3;
            } catch (Exception e) {
                return false;
            }
        }
    }
}
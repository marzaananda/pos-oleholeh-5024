package com.oleholehpos.view;

import com.oleholehpos.controller.DashboardController;
import com.oleholehpos.model.Produk;
import com.oleholehpos.model.User;
import com.oleholehpos.util.FormatUtil;
import com.oleholehpos.util.IconUtil;
import com.oleholehpos.util.SessionManager;
import com.oleholehpos.util.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

public class KasirDashboardPanel extends BasePanel {
    private final MainFrame mainFrame;
    private final DashboardController controller = new DashboardController();

    private JLabel lblNilaiTransaksi;
    private JLabel lblTotalNilai;
    private DefaultTableModel modelStok;
    private DefaultTableModel modelExpired;

    public KasirDashboardPanel(MainFrame mainFrame) {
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
                BorderFactory.createEmptyBorder(0, 0, 12, 0)));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(Theme.LIGHT_BG);

        JLabel lblTitle = new JLabel("Beranda Kasir");
        lblTitle.setFont(Theme.HEADLINE_MD);
        lblTitle.setForeground(Theme.ON_SURFACE);

        User user = SessionManager.getCurrentUser();
        String namaKasir = user != null ? user.getNamaLengkap() : "Kasir";
        String shift = LocalTime.now().getHour() < 15 ? "Shift Pagi" : "Shift Sore";
        String tglHariIni = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy", new Locale("id", "ID")));

        JLabel lblSubtitle = new JLabel(shift + " — Kasir: " + namaKasir + " • " + tglHariIni);
        lblSubtitle.setFont(Theme.BODY_SM);
        lblSubtitle.setForeground(Theme.ON_SURFACE_VARIANT);

        titleBox.add(lblTitle);
        titleBox.add(Box.createRigidArea(new Dimension(0, 2)));
        titleBox.add(lblSubtitle);

        header.add(titleBox, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(Theme.LIGHT_BG);

        // Baris Atas: Kartu Transaksi Saya & Tombol Besar Mulai Transaksi Baru
        JPanel topRow = new JPanel(new GridLayout(1, 2, 14, 0));
        topRow.setBackground(Theme.LIGHT_BG);

        JPanel cardTransaksi = new JPanel(new BorderLayout(0, 6));
        cardTransaksi.setBackground(Theme.SURFACE);
        cardTransaksi.setBorder(Theme.createOutlineBorder(14));

        JPanel kpiHeader = new JPanel(new BorderLayout());
        kpiHeader.setBackground(Theme.SURFACE);
        JLabel lblJudulKpi = new JLabel("TRANSAKSI SAYA HARI INI");
        lblJudulKpi.setFont(Theme.LABEL_SM);
        lblJudulKpi.setForeground(Theme.ON_SURFACE_VARIANT);
        kpiHeader.add(lblJudulKpi, BorderLayout.WEST);
        kpiHeader.add(new JLabel(IconUtil.create(IconUtil.Type.TRANSAKSI, 18, Theme.ON_SURFACE)), BorderLayout.EAST);

        lblNilaiTransaksi = new JLabel("0 Transaksi");
        lblNilaiTransaksi.setFont(Theme.HEADLINE_LG);
        lblNilaiTransaksi.setForeground(Theme.ON_SURFACE);

        lblTotalNilai = new JLabel("Total nilai: Rp0");
        lblTotalNilai.setFont(Theme.BODY_SM);
        lblTotalNilai.setForeground(Theme.ON_SURFACE_VARIANT);

        cardTransaksi.add(kpiHeader, BorderLayout.NORTH);
        cardTransaksi.add(lblNilaiTransaksi, BorderLayout.CENTER);
        cardTransaksi.add(lblTotalNilai, BorderLayout.SOUTH);

        JButton btnMulaiTransaksi = Theme.createSharpButton("Mulai Transaksi Baru", Theme.CHARCOAL, Theme.ON_CHARCOAL);
        btnMulaiTransaksi.setFont(Theme.TITLE_MD);
        btnMulaiTransaksi.setIcon(IconUtil.create(IconUtil.Type.CART, 20, Theme.ON_CHARCOAL));
        btnMulaiTransaksi.setIconTextGap(10);
        btnMulaiTransaksi.addActionListener(e -> mainFrame.tampilkanMenu("TRANSAKSI"));

        topRow.add(cardTransaksi);
        topRow.add(btnMulaiTransaksi);
        body.add(topRow, BorderLayout.NORTH);

        // Baris Bawah: 2 Tabel Peringatan
        JPanel tableRow = new JPanel(new GridLayout(1, 2, 14, 0));
        tableRow.setBackground(Theme.LIGHT_BG);
        tableRow.setPreferredSize(new Dimension(0, 260));

        modelStok = new DefaultTableModel(new String[] { "Kode", "Nama Produk", "Sisa" }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable tblStok = buatTabelBersih(modelStok);
        tblStok.getColumnModel().getColumn(0)
                .setCellRenderer(new CleanTextRenderer(Theme.ON_SURFACE_VARIANT, Theme.MONO_MD));
        tblStok.getColumnModel().getColumn(1).setCellRenderer(new CleanTextRenderer(Theme.ON_SURFACE, Theme.BODY_SM));
        tblStok.getColumnModel().getColumn(2).setCellRenderer(new StatusBadgeRenderer(true));
        tblStok.getColumnModel().getColumn(0).setPreferredWidth(80);
        tblStok.getColumnModel().getColumn(0).setMaxWidth(95);
        tblStok.getColumnModel().getColumn(2).setPreferredWidth(90);
        tblStok.getColumnModel().getColumn(2).setMaxWidth(105);

        JPanel cardStok = buatKartuTabel("Stok Menipis", IconUtil.Type.WARNING, Theme.WARNING, tblStok);

        modelExpired = new DefaultTableModel(new String[] { "Produk", "Tgl Expired", "Status" }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable tblExpired = buatTabelBersih(modelExpired);
        tblExpired.getColumnModel().getColumn(0)
                .setCellRenderer(new CleanTextRenderer(Theme.ON_SURFACE, Theme.BODY_SM));
        tblExpired.getColumnModel().getColumn(1)
                .setCellRenderer(new CleanTextRenderer(Theme.ON_SURFACE_VARIANT, Theme.BODY_SM));
        tblExpired.getColumnModel().getColumn(2).setCellRenderer(new StatusBadgeRenderer(false));
        tblExpired.getColumnModel().getColumn(1).setPreferredWidth(95);
        tblExpired.getColumnModel().getColumn(1).setMaxWidth(105);
        tblExpired.getColumnModel().getColumn(2).setPreferredWidth(110);
        tblExpired.getColumnModel().getColumn(2).setMaxWidth(125);

        JPanel cardExpired = buatKartuTabel("Peringatan Kedaluwarsa", IconUtil.Type.CALENDAR, Theme.ERROR, tblExpired);

        tableRow.add(cardStok);
        tableRow.add(cardExpired);

        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setBackground(Theme.LIGHT_BG);
        tableWrap.add(tableRow, BorderLayout.NORTH);
        body.add(tableWrap, BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);
    }

    private JPanel buatKartuTabel(String judul, IconUtil.Type iconType, Color iconColor, JTable table) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.SURFACE);
        card.setBorder(BorderFactory.createLineBorder(Theme.OUTLINE_VARIANT, 1));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        header.setBackground(Theme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.SURFACE_MID),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        header.add(new JLabel(IconUtil.create(iconType, 16, iconColor)));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(Theme.LABEL_LG);
        lblJudul.setForeground(Theme.ON_SURFACE);
        header.add(lblJudul);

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

    public void tampilkanRingkasan(int jumlahTransaksi, double totalNilai) {
        lblNilaiTransaksi.setText(jumlahTransaksi + " Transaksi");
        lblTotalNilai.setText("Total nilai: " + FormatUtil.formatRupiah(totalNilai));
    }

    public void tampilkanStokMenipis(List<Produk> daftar) {
        modelStok.setRowCount(0);
        for (Produk p : daftar) {
            modelStok.addRow(new Object[] {
                    p.getKodeProduk(),
                    p.getNamaProduk(),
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
            modelExpired.addRow(new Object[] {
                    p.getNamaProduk(),
                    FormatUtil.formatTanggal(p.getTanggalKedaluwarsa()),
                    statusText
            });
        }
    }

    @Override
    public void refreshData() {
        controller.muatDashboardKasir(this);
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
                    BorderFactory.createEmptyBorder(0, 14, 0, 14)));
            return lbl;
        }
    }

    private static class CleanTextRenderer extends DefaultTableCellRenderer {
        private final Color textColor;
        private final Font textFont;

        public CleanTextRenderer(Color textColor, Font textFont) {
            this.textColor = textColor;
            this.textFont = textFont;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setForeground(textColor);
            lbl.setFont(textFont);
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
            if (text.contains("Expired") || text.contains("Hari Ini"))
                return true;
            try {
                int hari = Integer.parseInt(text.split(" ")[0]);
                return hari <= 3;
            } catch (Exception e) {
                return false;
            }
        }
    }
}
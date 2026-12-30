package com.oleholehpos.view;

import com.oleholehpos.controller.LaporanController;
import com.oleholehpos.model.Transaksi;
import com.oleholehpos.util.FormatUtil;
import com.oleholehpos.util.IconUtil;
import com.oleholehpos.util.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

public class LaporanPanel extends BasePanel {
    private static final DateTimeFormatter INPUT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy", new Locale("id", "ID"));

    private final LaporanController controller = new LaporanController();

    private JTextField txtMulai;
    private JTextField txtAkhir;
    private JLabel lblTotalOmzet;
    private JLabel lblPeriodeSub;
    private JLabel lblJumlahTransaksi;
    private DefaultTableModel tableModel;

    public LaporanPanel() {
        setBackground(Theme.LIGHT_BG);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        initComponents();
    }

    private void initComponents() {
        // 1. Header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Theme.LIGHT_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.OUTLINE_VARIANT),
                BorderFactory.createEmptyBorder(0, 0, 12, 0)
        ));

        JLabel lblTitle = new JLabel("Laporan Penjualan");
        lblTitle.setFont(Theme.HEADLINE_MD);
        lblTitle.setForeground(Theme.ON_SURFACE);

        JLabel lblSub = new JLabel("Pantau omzet dan jumlah transaksi berdasarkan rentang tanggal pilihan.");
        lblSub.setFont(Theme.BODY_SM);
        lblSub.setForeground(Theme.ON_SURFACE_VARIANT);

        header.add(lblTitle);
        header.add(Box.createRigidArea(new Dimension(0, 2)));
        header.add(lblSub);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(Theme.LIGHT_BG);

        // 2. Bagian Atas Body: Filter Card + KPI Cards
        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setBackground(Theme.LIGHT_BG);

        // Filter Card
        JPanel filterCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        filterCard.setBackground(Theme.SURFACE);
        filterCard.setBorder(BorderFactory.createLineBorder(Theme.OUTLINE_VARIANT, 1));
        filterCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        LocalDate hariIni = LocalDate.now();
        LocalDate awalBulan = hariIni.withDayOfMonth(1);

        txtMulai = buatInputTanggal(awalBulan.format(INPUT_FMT));
        txtAkhir = buatInputTanggal(hariIni.format(INPUT_FMT));

        JButton btnTampilkan = Theme.createSharpButton("Tampilkan Laporan", Theme.CHARCOAL, Theme.ON_CHARCOAL);
        btnTampilkan.setFont(Theme.LABEL_SM);
        btnTampilkan.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        btnTampilkan.addActionListener(e -> aksiTampilkan());

        filterCard.add(buatFieldGroup("Tanggal Mulai (dd/MM/yyyy)", txtMulai));
        filterCard.add(buatFieldGroup("Tanggal Akhir (dd/MM/yyyy)", txtAkhir));

        JPanel btnWrap = new JPanel(new BorderLayout());
        btnWrap.setBackground(Theme.SURFACE);
        btnWrap.setBorder(BorderFactory.createEmptyBorder(18, 4, 0, 0));
        btnWrap.add(btnTampilkan, BorderLayout.SOUTH);
        filterCard.add(btnWrap);

        topSection.add(filterCard);
        topSection.add(Box.createRigidArea(new Dimension(0, 14)));

        // KPI Cards
        JPanel kpiRow = new JPanel(new GridLayout(1, 2, 14, 0));
        kpiRow.setBackground(Theme.LIGHT_BG);
        kpiRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel cardOmzet = buatKartuKpi("TOTAL OMZET PERIODE", IconUtil.Type.LAPORAN);
        lblTotalOmzet = (JLabel) cardOmzet.getClientProperty("valueLabel");
        lblPeriodeSub = (JLabel) cardOmzet.getClientProperty("subLabel");
        lblPeriodeSub.setForeground(Theme.ON_SURFACE_VARIANT);

        JPanel cardTrx = buatKartuKpi("JUMLAH TRANSAKSI", IconUtil.Type.TRANSAKSI);
        lblJumlahTransaksi = (JLabel) cardTrx.getClientProperty("valueLabel");
        JLabel lblTrxSub = (JLabel) cardTrx.getClientProperty("subLabel");
        lblTrxSub.setForeground(Theme.SUCCESS);
        lblTrxSub.setText("Semua transaksi lunas & terverifikasi");

        kpiRow.add(cardOmzet);
        kpiRow.add(cardTrx);
        topSection.add(kpiRow);

        body.add(topSection, BorderLayout.NORTH);

        // 3. Tabel Transaksi Periode
        tableModel = new DefaultTableModel(
                new String[]{"No. Transaksi", "Tanggal", "Kasir", "Metode", "Total"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(36);
        table.setFont(Theme.BODY_SM);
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

        table.getColumnModel().getColumn(0).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.MONO_MD, SwingConstants.LEFT));
        table.getColumnModel().getColumn(1).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE_VARIANT, Theme.MONO_MD, SwingConstants.LEFT));
        table.getColumnModel().getColumn(2).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.BODY_SM, SwingConstants.LEFT));
        table.getColumnModel().getColumn(3).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.LABEL_SM, SwingConstants.LEFT));
        table.getColumnModel().getColumn(4).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.LABEL_SM, SwingConstants.RIGHT));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.OUTLINE_VARIANT, 1));
        scroll.getViewport().setBackground(Theme.SURFACE);

        body.add(scroll, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JTextField buatInputTanggal(String defaultValue) {
        JTextField tf = new JTextField(defaultValue);
        tf.setFont(Theme.MONO_MD);
        tf.setForeground(Theme.ON_SURFACE);
        tf.setBackground(Theme.SURFACE);
        tf.setPreferredSize(new Dimension(150, 34));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.OUTLINE_VARIANT, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        return tf;
    }

    private JPanel buatFieldGroup(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(Theme.SURFACE);
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.LABEL_SM);
        lbl.setForeground(Theme.ON_SURFACE);
        p.add(lbl, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JPanel buatKartuKpi(String judul, IconUtil.Type iconType) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Theme.SURFACE);
        card.setBorder(Theme.createOutlineBorder(14));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.SURFACE);
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(Theme.LABEL_SM);
        lblJudul.setForeground(Theme.ON_SURFACE_VARIANT);
        top.add(lblJudul, BorderLayout.WEST);
        top.add(new JLabel(IconUtil.create(iconType, 16, Theme.ON_SURFACE)), BorderLayout.EAST);

        JLabel lblNilai = new JLabel("0");
        lblNilai.setFont(Theme.HEADLINE_LG);
        lblNilai.setForeground(Theme.ON_SURFACE);

        JLabel lblSub = new JLabel(" ");
        lblSub.setFont(Theme.BODY_SM);

        card.add(top, BorderLayout.NORTH);
        card.add(lblNilai, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);

        card.putClientProperty("valueLabel", lblNilai);
        card.putClientProperty("subLabel", lblSub);
        return card;
    }

    private void aksiTampilkan() {
        try {
            LocalDate mulai = parseTanggal(txtMulai.getText());
            LocalDate akhir = parseTanggal(txtAkhir.getText());
            controller.tampilkanLaporan(this, mulai, akhir);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Format Tanggal Salah", JOptionPane.WARNING_MESSAGE);
        }
    }

    private LocalDate parseTanggal(String text) {
        String s = text == null ? "" : text.trim();
        try {
            return LocalDate.parse(s, INPUT_FMT);
        } catch (DateTimeParseException e1) {
            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException e2) {
                throw new IllegalArgumentException("Format tanggal harus dd/MM/yyyy (contoh: 01/12/2026).");
            }
        }
    }

    public void tampilkanHasil(List<Transaksi> daftar, double totalOmzet, LocalDate mulai, LocalDate akhir) {
        lblTotalOmzet.setText(FormatUtil.formatRupiah(totalOmzet));
        lblPeriodeSub.setText("Periode " + mulai.format(DISPLAY_FMT) + " – " + akhir.format(DISPLAY_FMT));
        lblJumlahTransaksi.setText(daftar.size() + " Transaksi");

        tableModel.setRowCount(0);
        for (Transaksi t : daftar) {
            String tgl = t.getTanggalTransaksi() != null
                    ? t.getTanggalTransaksi().toLocalDate().format(INPUT_FMT)
                    : "-";
            tableModel.addRow(new Object[]{
                    t.getKodeTransaksi(),
                    tgl,
                    t.getNamaKasir(),
                    t.getMetodePembayaran(),
                    FormatUtil.formatRupiah(t.getTotalHarga())
            });
        }
    }

    @Override
    public void refreshData() {
        aksiTampilkan();
    }

    private static class CleanHeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel lbl = new JLabel(value != null ? value.toString() : "");
            lbl.setOpaque(true);
            lbl.setBackground(Theme.SURFACE_LOW);
            lbl.setForeground(Theme.ON_SURFACE_VARIANT);
            lbl.setFont(Theme.LABEL_SM);
            lbl.setHorizontalAlignment(column == 4 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.OUTLINE_VARIANT),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)
            ));
            return lbl;
        }
    }

    private static class TextCellRenderer extends DefaultTableCellRenderer {
        private final Color color;
        private final Font font;
        private final int align;

        public TextCellRenderer(Color color, Font font, int align) {
            this.color = color;
            this.font = font;
            this.align = align;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setForeground(color);
            lbl.setFont(font);
            lbl.setHorizontalAlignment(align);
            lbl.setBackground(isSelected ? Theme.SURFACE_LOW : Theme.SURFACE);
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            return lbl;
        }
    }
}
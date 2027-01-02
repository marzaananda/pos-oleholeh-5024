package com.oleholehpos.view;

import com.oleholehpos.controller.RiwayatController;
import com.oleholehpos.model.DetailTransaksi;
import com.oleholehpos.model.Transaksi;
import com.oleholehpos.util.FormatUtil;
import com.oleholehpos.util.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class RiwayatPanel extends BasePanel {
    private final RiwayatController controller = new RiwayatController();
    private List<Transaksi> daftarTransaksi = new ArrayList<>();
    private Transaksi selectedTransaksi = null;

    private DefaultTableModel modelTransaksi;
    private JTable tblTransaksi;
    private DefaultTableModel modelDetail;
    private JLabel lblDetailJudul;
    private JLabel lblDetailJumlah;

    public RiwayatPanel() {
        setBackground(Theme.LIGHT_BG);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        initComponents();
    }

    private void initComponents() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.LIGHT_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.OUTLINE_VARIANT),
                BorderFactory.createEmptyBorder(0, 0, 12, 0)
        ));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(Theme.LIGHT_BG);

        JLabel lblTitle = new JLabel("Riwayat Transaksi");
        lblTitle.setFont(Theme.HEADLINE_MD);
        lblTitle.setForeground(Theme.ON_SURFACE);

        JLabel lblSub = new JLabel("Klik baris transaksi untuk melihat rincian item dan mencetak ulang struk.");
        lblSub.setFont(Theme.BODY_SM);
        lblSub.setForeground(Theme.ON_SURFACE_VARIANT);

        titleBox.add(lblTitle);
        titleBox.add(Box.createRigidArea(new Dimension(0, 2)));
        titleBox.add(lblSub);

        JButton btnStruk = Theme.createSharpButton("Lihat Struk", Theme.CHARCOAL, Theme.ON_CHARCOAL);
        btnStruk.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        btnStruk.addActionListener(e -> {
            if (selectedTransaksi == null) {
                JOptionPane.showMessageDialog(this, "Pilih transaksi dari tabel terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            controller.bukaStruk(this, selectedTransaksi);
        });

        header.add(titleBox, BorderLayout.WEST);
        header.add(btnStruk, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Body: 2 Card Tabel (Atas & Bawah)
        JPanel body = new JPanel(new GridLayout(2, 1, 0, 14));
        body.setBackground(Theme.LIGHT_BG);

        // Card 1: Daftar Transaksi
        modelTransaksi = new DefaultTableModel(
                new String[]{"No. Transaksi", "Waktu", "Kasir", "Pelanggan", "Metode", "Total"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tblTransaksi = buatTabel(modelTransaksi);
        tblTransaksi.getColumnModel().getColumn(0).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.MONO_MD, SwingConstants.LEFT));
        tblTransaksi.getColumnModel().getColumn(1).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE_VARIANT, Theme.MONO_MD, SwingConstants.LEFT));
        tblTransaksi.getColumnModel().getColumn(2).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.BODY_SM, SwingConstants.LEFT));
        tblTransaksi.getColumnModel().getColumn(3).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.BODY_SM, SwingConstants.LEFT));
        tblTransaksi.getColumnModel().getColumn(4).setCellRenderer(new MetodeBadgeRenderer());
        tblTransaksi.getColumnModel().getColumn(5).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.LABEL_SM, SwingConstants.RIGHT));

        tblTransaksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblTransaksi.getSelectedRow() >= 0) {
                selectedTransaksi = daftarTransaksi.get(tblTransaksi.getSelectedRow());
                controller.muatDetail(this, selectedTransaksi);
            }
        });

        body.add(buatCardTabel("Daftar Transaksi", null, tblTransaksi));

        // Card 2: Detail Item
        modelDetail = new DefaultTableModel(
                new String[]{"Kode", "Nama Produk", "Harga Satuan", "Qty", "Subtotal"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable tblDetail = buatTabel(modelDetail);
        tblDetail.getColumnModel().getColumn(0).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE_VARIANT, Theme.MONO_MD, SwingConstants.LEFT));
        tblDetail.getColumnModel().getColumn(1).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.BODY_SM, SwingConstants.LEFT));
        tblDetail.getColumnModel().getColumn(2).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.BODY_SM, SwingConstants.RIGHT));
        tblDetail.getColumnModel().getColumn(3).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.BODY_SM, SwingConstants.RIGHT));
        tblDetail.getColumnModel().getColumn(4).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.LABEL_SM, SwingConstants.RIGHT));

        lblDetailJudul = new JLabel("Detail Item");
        lblDetailJudul.setFont(Theme.LABEL_LG);
        lblDetailJudul.setForeground(Theme.ON_SURFACE);

        lblDetailJumlah = new JLabel("0 Item");
        lblDetailJumlah.setFont(Theme.MONO_MD);
        lblDetailJumlah.setForeground(Theme.ON_SURFACE_VARIANT);

        body.add(buatCardTabelCustomHeader(lblDetailJudul, lblDetailJumlah, tblDetail));
        add(body, BorderLayout.CENTER);
    }

    private JTable buatTabel(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(36);
        table.setFont(Theme.BODY_SM);
        table.setBackground(Theme.SURFACE);
        table.setGridColor(Theme.SURFACE_MID);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(Theme.SURFACE_LOW);
        table.setSelectionForeground(Theme.ON_SURFACE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setDefaultRenderer(new CleanHeaderRenderer());
        table.getTableHeader().setPreferredSize(new Dimension(0, 32));
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    private JPanel buatCardTabel(String judul, JLabel kanan, JTable table) {
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(Theme.LABEL_LG);
        lblJudul.setForeground(Theme.ON_SURFACE);
        return buatCardTabelCustomHeader(lblJudul, kanan, table);
    }

    private JPanel buatCardTabelCustomHeader(JLabel lblJudul, JLabel lblKanan, JTable table) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.SURFACE);
        card.setBorder(BorderFactory.createLineBorder(Theme.OUTLINE_VARIANT, 1));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.SURFACE_LOW);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.OUTLINE_VARIANT),
                BorderFactory.createEmptyBorder(9, 14, 9, 14)
        ));
        header.add(lblJudul, BorderLayout.WEST);
        if (lblKanan != null) {
            header.add(lblKanan, BorderLayout.EAST);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.SURFACE);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    public void tampilkanDaftarTransaksi(List<Transaksi> list) {
        this.daftarTransaksi = list;
        selectedTransaksi = null;
        modelTransaksi.setRowCount(0);
        modelDetail.setRowCount(0);
        lblDetailJudul.setText("Detail Item");
        lblDetailJumlah.setText("0 Item");

        for (Transaksi t : list) {
            modelTransaksi.addRow(new Object[]{
                    t.getKodeTransaksi(),
                    FormatUtil.formatTanggalWaktu(t.getTanggalTransaksi()),
                    t.getNamaKasir(),
                    t.getNamaPelanggan(),
                    t.getMetodePembayaran(),
                    FormatUtil.formatRupiah(t.getTotalHarga())
            });
        }
    }

    public void tampilkanDetailItem(Transaksi trx, List<DetailTransaksi> items) {
        lblDetailJudul.setText("Detail Item — " + trx.getKodeTransaksi());
        lblDetailJumlah.setText(items.size() + " Item");
        modelDetail.setRowCount(0);
        for (DetailTransaksi d : items) {
            modelDetail.addRow(new Object[]{
                    String.format("PRD-%03d", d.getIdProduk()),
                    d.getNamaProduk(),
                    FormatUtil.formatRupiah(d.getHargaSatuan()),
                    d.getJumlah(),
                    FormatUtil.formatRupiah(d.getSubtotal())
            });
        }
    }

    @Override
    public void refreshData() {
        controller.muatRiwayat(this);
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
            boolean right = column == table.getColumnCount() - 1
                    || (table.getColumnCount() == 5 && column >= 2);
            lbl.setHorizontalAlignment(right ? SwingConstants.RIGHT : SwingConstants.LEFT);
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
            this.color = color; this.font = font; this.align = align;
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

    private static class MetodeBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 7));
            wrap.setBackground(isSelected ? Theme.SURFACE_LOW : Theme.SURFACE);
            JLabel badge = new JLabel(value != null ? value.toString() : "");
            badge.setOpaque(true);
            badge.setBackground(Theme.SOFT_GRAY);
            badge.setForeground(Theme.ON_SOFT_GRAY);
            badge.setFont(Theme.LABEL_SM);
            badge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
            wrap.add(badge);
            return wrap;
        }
    }
}
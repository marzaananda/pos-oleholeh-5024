package com.oleholehpos.view;

import com.oleholehpos.controller.TransaksiController;
import com.oleholehpos.model.DetailTransaksi;
import com.oleholehpos.model.Kategori;
import com.oleholehpos.model.Pelanggan;
import com.oleholehpos.model.Produk;
import com.oleholehpos.model.Transaksi;
import com.oleholehpos.util.FormatUtil;
import com.oleholehpos.util.Theme;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class TransaksiPanel extends BasePanel {
    private final TransaksiController controller = new TransaksiController();
    private List<Produk> daftarProduk = new ArrayList<>();
    private final List<DetailTransaksi> keranjang = new ArrayList<>();

    private JLabel lblKodePreview;
    private JTextField txtCari;
    private JComboBox<Kategori> cmbKategori;
    private DefaultTableModel modelProduk;
    private JTable tblProduk;

    private JPanel panelItemKeranjang;
    private JComboBox<Pelanggan> cmbPelanggan;
    private JTextField txtDiskon;
    private JComboBox<String> cmbMetode;
    private JTextField txtBayar;
    private JLabel lblTotalTagihan;
    private JLabel lblKembalian;

    public TransaksiPanel() {
        setBackground(Theme.LIGHT_BG);
        setLayout(new BorderLayout(16, 0));
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        initComponents();
    }

    private void initComponents() {
        // ==================== KIRI: KATALOG PRODUK ====================
        JPanel leftPanel = new JPanel(new BorderLayout(0, 12));
        leftPanel.setBackground(Theme.LIGHT_BG);

        JPanel leftHeader = new JPanel(new BorderLayout());
        leftHeader.setBackground(Theme.LIGHT_BG);

        JLabel lblTitle = new JLabel("Kasir Transaksi");
        lblTitle.setFont(Theme.HEADLINE_MD);
        lblTitle.setForeground(Theme.ON_SURFACE);

        lblKodePreview = new JLabel(FormatUtil.generateKodeTransaksi());
        lblKodePreview.setFont(Theme.MONO_MD);
        lblKodePreview.setForeground(Theme.ON_SURFACE_VARIANT);

        leftHeader.add(lblTitle, BorderLayout.WEST);
        leftHeader.add(lblKodePreview, BorderLayout.EAST);

        // Bar Pencarian & Filter Kategori
        JPanel filterBar = new JPanel(new BorderLayout(10, 0));
        filterBar.setBackground(Theme.LIGHT_BG);

        txtCari = buatInput();
        txtCari.setToolTipText("Cari kode atau nama oleh-oleh...");
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { jalankanFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { jalankanFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { jalankanFilter(); }
        });

        cmbKategori = new JComboBox<>();
        cmbKategori.setFont(Theme.BODY_SM);
        cmbKategori.setBackground(Theme.SURFACE);
        cmbKategori.setPreferredSize(new Dimension(170, 34));
        cmbKategori.addActionListener(e -> jalankanFilter());

        filterBar.add(txtCari, BorderLayout.CENTER);
        filterBar.add(cmbKategori, BorderLayout.EAST);

        JPanel topLeft = new JPanel(new BorderLayout(0, 10));
        topLeft.setBackground(Theme.LIGHT_BG);
        topLeft.add(leftHeader, BorderLayout.NORTH);
        topLeft.add(filterBar, BorderLayout.SOUTH);
        leftPanel.add(topLeft, BorderLayout.NORTH);

        // Tabel Produk
        modelProduk = new DefaultTableModel(new String[]{"Kode", "Produk", "Harga", "Stok", "Aksi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tblProduk = new JTable(modelProduk);
        tblProduk.setRowHeight(42);
        tblProduk.setFont(Theme.BODY_SM);
        tblProduk.setBackground(Theme.SURFACE);
        tblProduk.setGridColor(Theme.SURFACE_MID);
        tblProduk.setShowVerticalLines(false);
        tblProduk.setIntercellSpacing(new Dimension(0, 1));
        tblProduk.setFillsViewportHeight(true);
        tblProduk.setSelectionBackground(Theme.SURFACE_LOW);
        tblProduk.setSelectionForeground(Theme.ON_SURFACE);
        tblProduk.getTableHeader().setDefaultRenderer(new CleanHeaderRenderer());
        tblProduk.getTableHeader().setPreferredSize(new Dimension(0, 32));
        tblProduk.getTableHeader().setReorderingAllowed(false);

        tblProduk.getColumnModel().getColumn(0).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE_VARIANT, Theme.MONO_MD, SwingConstants.LEFT));
        tblProduk.getColumnModel().getColumn(1).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.BODY_SM, SwingConstants.LEFT));
        tblProduk.getColumnModel().getColumn(2).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.BODY_SM, SwingConstants.RIGHT));
        tblProduk.getColumnModel().getColumn(3).setCellRenderer(new StokBadgeRenderer());
        tblProduk.getColumnModel().getColumn(4).setCellRenderer(new AddButtonRenderer());

        tblProduk.getColumnModel().getColumn(0).setPreferredWidth(75);
        tblProduk.getColumnModel().getColumn(1).setPreferredWidth(210);
        tblProduk.getColumnModel().getColumn(2).setPreferredWidth(95);
        tblProduk.getColumnModel().getColumn(3).setPreferredWidth(65);
        tblProduk.getColumnModel().getColumn(4).setPreferredWidth(95);

        tblProduk.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblProduk.rowAtPoint(e.getPoint());
                int col = tblProduk.columnAtPoint(e.getPoint());
                if (row >= 0 && (col == 4 || e.getClickCount() == 2)) {
                    tambahKeKeranjang(daftarProduk.get(row));
                }
            }
        });

        JScrollPane scrollProduk = new JScrollPane(tblProduk);
        scrollProduk.setBorder(BorderFactory.createLineBorder(Theme.OUTLINE_VARIANT, 1));
        scrollProduk.getViewport().setBackground(Theme.SURFACE);
        leftPanel.add(scrollProduk, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.CENTER);

        // ==================== KANAN: KERANJANG BELANJA ====================
        JPanel rightCard = new JPanel(new BorderLayout(0, 12));
        rightCard.setPreferredSize(new Dimension(330, 0));
        rightCard.setBackground(Theme.SURFACE);
        rightCard.setBorder(Theme.createOutlineBorder(16));

        JLabel lblKeranjang = new JLabel("Keranjang Belanja");
        lblKeranjang.setFont(Theme.TITLE_MD);
        lblKeranjang.setForeground(Theme.ON_SURFACE);
        lblKeranjang.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.SURFACE_MID),
                BorderFactory.createEmptyBorder(0, 0, 10, 0)
        ));
        rightCard.add(lblKeranjang, BorderLayout.NORTH);

        // Daftar Item + Form Pembayaran
        JPanel rightCenter = new JPanel(new BorderLayout(0, 12));
        rightCenter.setBackground(Theme.SURFACE);

        panelItemKeranjang = new JPanel();
        panelItemKeranjang.setLayout(new BoxLayout(panelItemKeranjang, BoxLayout.Y_AXIS));
        panelItemKeranjang.setBackground(Theme.SURFACE);

        JScrollPane scrollCart = new JScrollPane(panelItemKeranjang);
        scrollCart.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.SURFACE_MID));
        scrollCart.getViewport().setBackground(Theme.SURFACE);
        scrollCart.setPreferredSize(new Dimension(0, 170));
        rightCenter.add(scrollCart, BorderLayout.CENTER);

        // Form Pelanggan, Diskon, Metode, Bayar
        JPanel formBayar = new JPanel();
        formBayar.setLayout(new BoxLayout(formBayar, BoxLayout.Y_AXIS));
        formBayar.setBackground(Theme.SURFACE);

        cmbPelanggan = new JComboBox<>();
        cmbPelanggan.setFont(Theme.BODY_SM);
        cmbPelanggan.setBackground(Theme.SURFACE);
        cmbPelanggan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        formBayar.add(buatField("Pelanggan", cmbPelanggan));
        formBayar.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel rowDiskonMetode = new JPanel(new GridLayout(1, 2, 10, 0));
        rowDiskonMetode.setBackground(Theme.SURFACE);
        rowDiskonMetode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        txtDiskon = buatInput();
        txtDiskon.setText("0");
        txtDiskon.getDocument().addDocumentListener(new SimpleDocListener(this::hitungRingkasan));

        cmbMetode = new JComboBox<>(new String[]{"TUNAI", "QRIS", "TRANSFER", "DEBIT"});
        cmbMetode.setFont(Theme.BODY_SM);
        cmbMetode.setBackground(Theme.SURFACE);
        cmbMetode.addActionListener(e -> {
            boolean tunai = "TUNAI".equals(cmbMetode.getSelectedItem());
            txtBayar.setEnabled(tunai);
            hitungRingkasan();
        });

        rowDiskonMetode.add(buatField("Diskon (Rp)", txtDiskon));
        rowDiskonMetode.add(buatField("Metode Bayar", cmbMetode));
        formBayar.add(rowDiskonMetode);
        formBayar.add(Box.createRigidArea(new Dimension(0, 10)));

        txtBayar = buatInput();
        txtBayar.setText("0");
        txtBayar.getDocument().addDocumentListener(new SimpleDocListener(this::hitungRingkasan));
        formBayar.add(buatField("Jumlah Bayar (Rp)", txtBayar));

        rightCenter.add(formBayar, BorderLayout.SOUTH);
        rightCard.add(rightCenter, BorderLayout.CENTER);

        // Footer Total, Kembalian, Tombol Bayar & Cetak
        JPanel rightFooter = new JPanel();
        rightFooter.setLayout(new BoxLayout(rightFooter, BoxLayout.Y_AXIS));
        rightFooter.setBackground(Theme.SURFACE);
        rightFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.OUTLINE_VARIANT),
                BorderFactory.createEmptyBorder(12, 0, 0, 0)
        ));

        lblTotalTagihan = new JLabel("Rp 0");
        lblTotalTagihan.setFont(Theme.TITLE_MD);
        lblTotalTagihan.setForeground(Theme.ON_SURFACE);

        lblKembalian = new JLabel("Rp 0");
        lblKembalian.setFont(Theme.LABEL_LG);
        lblKembalian.setForeground(Theme.SUCCESS);

        rightFooter.add(buatBarisRingkasan("Total Tagihan", lblTotalTagihan));
        rightFooter.add(Box.createRigidArea(new Dimension(0, 6)));
        rightFooter.add(buatBarisRingkasan("Kembalian", lblKembalian));
        rightFooter.add(Box.createRigidArea(new Dimension(0, 12)));

        JButton btnBayar = Theme.createSharpButton("Bayar & Cetak", Theme.CHARCOAL, Theme.ON_CHARCOAL);
        btnBayar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBayar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnBayar.addActionListener(e -> aksiBayar());
        rightFooter.add(btnBayar);

        rightCard.add(rightFooter, BorderLayout.SOUTH);
        add(rightCard, BorderLayout.EAST);

        renderKeranjang();
    }

    private JTextField buatInput() {
        JTextField tf = new JTextField();
        tf.setFont(Theme.BODY_SM);
        tf.setForeground(Theme.ON_SURFACE);
        tf.setBackground(Theme.SURFACE);
        tf.setPreferredSize(new Dimension(100, 34));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.OUTLINE_VARIANT, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        return tf;
    }

    private JPanel buatField(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(Theme.SURFACE);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.LABEL_SM);
        lbl.setForeground(Theme.ON_SURFACE);
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JPanel buatBarisRingkasan(String label, JLabel nilai) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.SURFACE);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.BODY_SM);
        lbl.setForeground(Theme.ON_SURFACE_VARIANT);
        p.add(lbl, BorderLayout.WEST);
        p.add(nilai, BorderLayout.EAST);
        return p;
    }

    public void tampilkanKategori(List<Kategori> list) {
        cmbKategori.removeAllItems();
        cmbKategori.addItem(new Kategori(0, "Semua Kategori", ""));
        for (Kategori k : list) {
            cmbKategori.addItem(k);
        }
    }

    public void tampilkanPelanggan(List<Pelanggan> list) {
        cmbPelanggan.removeAllItems();
        cmbPelanggan.addItem(new Pelanggan(0, "Pelanggan Umum", "", ""));
        for (Pelanggan p : list) {
            cmbPelanggan.addItem(p);
        }
    }

    public void tampilkanProduk(List<Produk> list) {
        this.daftarProduk = list;
        modelProduk.setRowCount(0);
        for (Produk p : list) {
            modelProduk.addRow(new Object[]{
                    p.getKodeProduk(),
                    p.getNamaProduk(),
                    FormatUtil.formatRupiah(p.getHarga()),
                    p.getStok(),
                    "+ Tambah"
            });
        }
    }

    private void jalankanFilter() {
        Kategori kat = (Kategori) cmbKategori.getSelectedItem();
        Integer idKat = (kat != null && kat.getIdKategori() > 0) ? kat.getIdKategori() : null;
        controller.cariProduk(this, txtCari.getText(), idKat);
    }

    private void tambahKeKeranjang(Produk p) {
        if (p.isKedaluwarsa()) {
            JOptionPane.showMessageDialog(this, "Produk " + p.getNamaProduk() + " sudah kedaluwarsa!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (p.getStok() <= 0) {
            JOptionPane.showMessageDialog(this, "Stok " + p.getNamaProduk() + " habis.", "Stok Habis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        for (DetailTransaksi item : keranjang) {
            if (item.getIdProduk() == p.getIdProduk()) {
                if (item.getJumlah() + 1 > p.getStok()) {
                    JOptionPane.showMessageDialog(this, "Jumlah melebihi stok tersedia (" + p.getStok() + ").", "Stok Terbatas", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                item.setJumlah(item.getJumlah() + 1);
                renderKeranjang();
                return;
            }
        }

        keranjang.add(new DetailTransaksi(p.getIdProduk(), p.getNamaProduk(), 1, p.getHarga()));
        renderKeranjang();
    }

    private void kurangiItem(DetailTransaksi item) {
        if (item.getJumlah() > 1) {
            item.setJumlah(item.getJumlah() - 1);
        } else {
            keranjang.remove(item);
        }
        renderKeranjang();
    }

    private void renderKeranjang() {
        panelItemKeranjang.removeAll();

        if (keranjang.isEmpty()) {
            JLabel lblKosong = new JLabel("Keranjang masih kosong");
            lblKosong.setFont(Theme.BODY_SM);
            lblKosong.setForeground(Theme.ON_SURFACE_VARIANT);
            lblKosong.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
            lblKosong.setAlignmentX(Component.CENTER_ALIGNMENT);
            panelItemKeranjang.add(lblKosong);
        } else {
            for (DetailTransaksi item : keranjang) {
                JPanel row = new JPanel(new BorderLayout(8, 0));
                row.setBackground(Theme.SURFACE);
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.SURFACE_MID),
                        BorderFactory.createEmptyBorder(8, 0, 8, 0)
                ));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

                JPanel info = new JPanel();
                info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
                info.setBackground(Theme.SURFACE);

                JLabel lblNama = new JLabel(item.getNamaProduk());
                lblNama.setFont(Theme.BODY_SM);
                lblNama.setForeground(Theme.ON_SURFACE);

                JLabel lblQty = new JLabel(item.getJumlah() + " × " + FormatUtil.formatRupiah(item.getHargaSatuan()));
                lblQty.setFont(Theme.BODY_SM);
                lblQty.setForeground(Theme.ON_SURFACE_VARIANT);

                info.add(lblNama);
                info.add(lblQty);

                JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
                kanan.setBackground(Theme.SURFACE);

                JLabel lblSub = new JLabel(FormatUtil.formatRupiah(item.getSubtotal()));
                lblSub.setFont(Theme.LABEL_SM);
                lblSub.setForeground(Theme.ON_SURFACE);

                JButton btnMinus = Theme.createSharpButton("−", Theme.SOFT_GRAY, Theme.ON_SOFT_GRAY);
                btnMinus.setFont(Theme.LABEL_SM);
                btnMinus.setBorder(BorderFactory.createEmptyBorder(2, 7, 2, 7));
                btnMinus.addActionListener(e -> kurangiItem(item));

                kanan.add(lblSub);
                kanan.add(btnMinus);

                row.add(info, BorderLayout.CENTER);
                row.add(kanan, BorderLayout.EAST);
                panelItemKeranjang.add(row);
            }
        }

        panelItemKeranjang.revalidate();
        panelItemKeranjang.repaint();
        hitungRingkasan();
    }

    private void hitungRingkasan() {
        double subtotal = 0;
        for (DetailTransaksi item : keranjang) {
            subtotal += item.getSubtotal();
        }
        double diskon = parseDoubleSafe(txtDiskon.getText());
        double total = Math.max(0, subtotal - diskon);
        lblTotalTagihan.setText(FormatUtil.formatRupiah(total));

        boolean tunai = "TUNAI".equals(cmbMetode.getSelectedItem());
        if (!tunai) {
            lblKembalian.setText(FormatUtil.formatRupiah(0));
        } else {
            double bayar = parseDoubleSafe(txtBayar.getText());
            double kembali = Math.max(0, bayar - total);
            lblKembalian.setText(FormatUtil.formatRupiah(kembali));
        }
    }

    private void aksiBayar() {
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tambahkan produk ke keranjang terlebih dahulu.", "Keranjang Kosong", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Transaksi trx = new Transaksi();
        trx.setItems(new ArrayList<>(keranjang));

        Pelanggan pel = (Pelanggan) cmbPelanggan.getSelectedItem();
        if (pel != null && pel.getIdPelanggan() > 0) {
            trx.setIdPelanggan(pel.getIdPelanggan());
            trx.setNamaPelanggan(pel.getNamaPelanggan());
        } else {
            trx.setNamaPelanggan("Pelanggan Umum");
        }

        trx.setDiskon(parseDoubleSafe(txtDiskon.getText()));
        trx.setMetodePembayaran((String) cmbMetode.getSelectedItem());
        trx.setNominalBayar(parseDoubleSafe(txtBayar.getText()));

        controller.prosesBayar(this, trx);
    }

    public void resetTransaksi() {
        keranjang.clear();
        txtDiskon.setText("0");
        txtBayar.setText("0");
        cmbMetode.setSelectedIndex(0);
        txtBayar.setEnabled(true);
        lblKodePreview.setText(FormatUtil.generateKodeTransaksi());
        renderKeranjang();
    }

    private double parseDoubleSafe(String val) {
        try {
            return Double.parseDouble(val.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public void refreshData() {
        controller.muatDataAwal(this);
    }

    private static class SimpleDocListener implements DocumentListener {
        private final Runnable action;
        public SimpleDocListener(Runnable action) { this.action = action; }
        @Override public void insertUpdate(DocumentEvent e) { action.run(); }
        @Override public void removeUpdate(DocumentEvent e) { action.run(); }
        @Override public void changedUpdate(DocumentEvent e) { action.run(); }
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
            lbl.setHorizontalAlignment(column >= 2 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.OUTLINE_VARIANT),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)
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
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return lbl;
        }
    }

    private static class StokBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel wrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 9));
            wrap.setBackground(isSelected ? Theme.SURFACE_LOW : Theme.SURFACE);
            int stok = value instanceof Integer ? (Integer) value : 0;
            JLabel badge = new JLabel(String.valueOf(stok));
            badge.setOpaque(true);
            badge.setFont(Theme.LABEL_SM);
            badge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
            if (stok <= 3) {
                badge.setBackground(Theme.ERROR_BG);
                badge.setForeground(Theme.ERROR);
            } else if (stok <= 10) {
                badge.setBackground(Theme.WARNING_BG);
                badge.setForeground(Theme.WARNING);
            } else {
                badge.setBackground(Theme.SUCCESS_BG);
                badge.setForeground(Theme.SUCCESS);
            }
            wrap.add(badge);
            return wrap;
        }
    }

    private static class AddButtonRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel wrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 7));
            wrap.setBackground(isSelected ? Theme.SURFACE_LOW : Theme.SURFACE);
            JLabel btn = new JLabel("+ Tambah");
            btn.setOpaque(true);
            btn.setBackground(Theme.CHARCOAL);
            btn.setForeground(Theme.ON_CHARCOAL);
            btn.setFont(Theme.LABEL_SM);
            btn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            wrap.add(btn);
            return wrap;
        }
    }
}
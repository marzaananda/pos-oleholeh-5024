package com.oleholehpos.view;

import com.oleholehpos.controller.ProdukController;
import com.oleholehpos.model.Kategori;
import com.oleholehpos.model.Produk;
import com.oleholehpos.util.FormatUtil;
import com.oleholehpos.util.Theme;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class ProdukPanel extends BasePanel {
    private static final DateTimeFormatter INPUT_DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ProdukController controller = new ProdukController();
    private List<Produk> daftarProduk = new ArrayList<>();
    private Integer selectedId = null;

    private JTextField txtKode;
    private JTextField txtNama;
    private JComboBox<Kategori> cmbKategori;
    private JTextField txtPemasok;
    private JTextField txtHarga;
    private JTextField txtStok;
    private JTextField txtSatuan;
    private JTextField txtKedaluwarsa;
    private JTextField txtCari;

    private DefaultTableModel tableModel;
    private JTable table;

    public ProdukPanel() {
        setBackground(Theme.LIGHT_BG);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        initComponents();
    }

    private void initComponents() {
        // Header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Theme.LIGHT_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.OUTLINE_VARIANT),
                BorderFactory.createEmptyBorder(0, 0, 12, 0)
        ));

        JLabel lblTitle = new JLabel("Manajemen Produk Oleh-Oleh");
        lblTitle.setFont(Theme.HEADLINE_MD);
        lblTitle.setForeground(Theme.ON_SURFACE);

        JLabel lblSub = new JLabel("Tambah, ubah, atau hapus data produk beserta pemasok dan tanggal kedaluwarsa.");
        lblSub.setFont(Theme.BODY_SM);
        lblSub.setForeground(Theme.ON_SURFACE_VARIANT);

        header.add(lblTitle);
        header.add(Box.createRigidArea(new Dimension(0, 2)));
        header.add(lblSub);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(Theme.LIGHT_BG);

        // Card Form Atas
        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBackground(Theme.SURFACE);
        formCard.setBorder(Theme.createOutlineBorder(16));

        // Baris 1: Kode Produk, Nama Produk, Kategori
        JPanel row1 = new JPanel(new GridBagLayout());
        row1.setBackground(Theme.SURFACE);
        GridBagConstraints g1 = new GridBagConstraints();
        g1.fill = GridBagConstraints.HORIZONTAL;
        g1.insets = new Insets(0, 0, 10, 12);

        txtKode = buatInput();
        txtNama = buatInput();
        cmbKategori = new JComboBox<>();
        cmbKategori.setFont(Theme.BODY_SM);
        cmbKategori.setBackground(Theme.SURFACE);
        cmbKategori.setPreferredSize(new Dimension(160, 34));

        g1.gridx = 0; g1.weightx = 0.22;
        row1.add(buatFieldGroup("Kode Produk", txtKode), g1);
        g1.gridx = 1; g1.weightx = 0.50;
        row1.add(buatFieldGroup("Nama Produk", txtNama), g1);
        g1.gridx = 2; g1.weightx = 0.28; g1.insets = new Insets(0, 0, 10, 0);
        row1.add(buatFieldGroup("Kategori", cmbKategori), g1);

        // Baris 2: Pemasok, Harga (Rp), Stok, Satuan, Tgl Kedaluwarsa (Opsional)
        JPanel row2 = new JPanel(new GridBagLayout());
        row2.setBackground(Theme.SURFACE);
        GridBagConstraints g2 = new GridBagConstraints();
        g2.fill = GridBagConstraints.HORIZONTAL;
        g2.insets = new Insets(0, 0, 12, 12);

        txtPemasok = buatInput();
        txtHarga = buatInput();
        txtStok = buatInput();
        txtSatuan = buatInput();
        txtKedaluwarsa = buatInput();
        txtKedaluwarsa.setToolTipText("Format: dd/MM/yyyy (kosongkan jika non-makanan)");

        g2.gridx = 0; g2.weightx = 0.24;
        row2.add(buatFieldGroup("Pemasok", txtPemasok), g2);
        g2.gridx = 1; g2.weightx = 0.22;
        row2.add(buatFieldGroup("Harga (Rp)", txtHarga), g2);
        g2.gridx = 2; g2.weightx = 0.12;
        row2.add(buatFieldGroup("Stok", txtStok), g2);
        g2.gridx = 3; g2.weightx = 0.14;
        row2.add(buatFieldGroup("Satuan", txtSatuan), g2);
        g2.gridx = 4; g2.weightx = 0.28; g2.insets = new Insets(0, 0, 12, 0);
        row2.add(buatFieldGroup("Tgl Kedaluwarsa (dd/MM/yyyy)", txtKedaluwarsa), g2);

        // Baris 3: Tombol Aksi (Kiri) + Search Box (Kanan)
        JPanel row3 = new JPanel(new BorderLayout());
        row3.setBackground(Theme.SURFACE);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setBackground(Theme.SURFACE);

        JButton btnSimpan = buatTombol("Simpan", Theme.CHARCOAL, Theme.ON_CHARCOAL);
        JButton btnUbah = buatTombol("Ubah", Theme.SOFT_GRAY, Theme.ON_SOFT_GRAY);
        JButton btnHapus = buatTombol("Hapus", Theme.ERROR, Theme.ON_CHARCOAL);
        JButton btnReset = buatTombol("Reset", Theme.SOFT_GRAY, Theme.ON_SOFT_GRAY);

        btnSimpan.addActionListener(e -> aksiSimpan());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnReset.addActionListener(e -> resetForm());

        btnPanel.add(btnSimpan);
        btnPanel.add(btnUbah);
        btnPanel.add(btnHapus);
        btnPanel.add(btnReset);

        txtCari = buatInput();
        txtCari.setPreferredSize(new Dimension(240, 34));
        txtCari.setToolTipText("Cari nama produk, kode, atau pemasok...");
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { controller.cari(ProdukPanel.this, txtCari.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { controller.cari(ProdukPanel.this, txtCari.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { controller.cari(ProdukPanel.this, txtCari.getText()); }
        });

        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchWrap.setBackground(Theme.SURFACE);
        JLabel lblCari = new JLabel("Cari:");
        lblCari.setFont(Theme.LABEL_SM);
        lblCari.setForeground(Theme.ON_SURFACE_VARIANT);
        searchWrap.add(lblCari);
        searchWrap.add(txtCari);

        row3.add(btnPanel, BorderLayout.WEST);
        row3.add(searchWrap, BorderLayout.EAST);

        formCard.add(row1);
        formCard.add(row2);
        formCard.add(row3);
        body.add(formCard, BorderLayout.NORTH);

        // Card Tabel Bawah
        tableModel = new DefaultTableModel(
                new String[]{"Kode", "Nama Produk", "Kategori", "Pemasok", "Harga", "Stok", "Kedaluwarsa"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(tableModel);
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

        table.getColumnModel().getColumn(0).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.MONO_MD, SwingConstants.LEFT));
        table.getColumnModel().getColumn(1).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.BODY_SM, SwingConstants.LEFT));
        table.getColumnModel().getColumn(2).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE_VARIANT, Theme.BODY_SM, SwingConstants.LEFT));
        table.getColumnModel().getColumn(3).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE_VARIANT, Theme.BODY_SM, SwingConstants.LEFT));
        table.getColumnModel().getColumn(4).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.BODY_SM, SwingConstants.RIGHT));
        table.getColumnModel().getColumn(5).setCellRenderer(new TextCellRenderer(Theme.ON_SURFACE, Theme.BODY_SM, SwingConstants.RIGHT));
        table.getColumnModel().getColumn(6).setCellRenderer(new ExpiryBadgeRenderer());

        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(210);
        table.getColumnModel().getColumn(4).setPreferredWidth(95);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(115);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                isiFormDariBaris(table.getSelectedRow());
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.OUTLINE_VARIANT, 1));
        scroll.getViewport().setBackground(Theme.SURFACE);

        body.add(scroll, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JTextField buatInput() {
        JTextField tf = new JTextField();
        tf.setFont(Theme.BODY_SM);
        tf.setForeground(Theme.ON_SURFACE);
        tf.setBackground(Theme.SURFACE);
        tf.setPreferredSize(new Dimension(120, 34));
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

    private JButton buatTombol(String text, Color bg, Color fg) {
        JButton btn = Theme.createSharpButton(text, bg, fg);
        btn.setFont(Theme.LABEL_SM);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public void tampilkanKategori(List<Kategori> list) {
        Kategori selected = (Kategori) cmbKategori.getSelectedItem();
        cmbKategori.removeAllItems();
        for (Kategori k : list) {
            cmbKategori.addItem(k);
        }
        if (selected != null) {
            pilihKategoriById(selected.getIdKategori());
        }
    }

    public void tampilkanTabel(List<Produk> list) {
        this.daftarProduk = list;
        tableModel.setRowCount(0);
        for (Produk p : list) {
            String tgl = p.getTanggalKedaluwarsa() != null
                    ? p.getTanggalKedaluwarsa().format(INPUT_DATE_FMT)
                    : "Non-Expired";
            tableModel.addRow(new Object[]{
                    p.getKodeProduk(),
                    p.getNamaProduk(),
                    p.getNamaKategori(),
                    p.getPemasok() != null ? p.getPemasok() : "-",
                    FormatUtil.formatRupiah(p.getHarga()),
                    p.getStok() + " " + p.getSatuan(),
                    tgl
            });
        }
    }

    private void isiFormDariBaris(int row) {
        if (row < 0 || row >= daftarProduk.size()) return;
        Produk p = daftarProduk.get(row);
        selectedId = p.getIdProduk();
        txtKode.setText(p.getKodeProduk());
        txtNama.setText(p.getNamaProduk());
        pilihKategoriById(p.getIdKategori());
        txtPemasok.setText(p.getPemasok() != null ? p.getPemasok() : "");
        txtHarga.setText(String.valueOf((long) p.getHarga()));
        txtStok.setText(String.valueOf(p.getStok()));
        txtSatuan.setText(p.getSatuan());
        txtKedaluwarsa.setText(p.getTanggalKedaluwarsa() != null ? p.getTanggalKedaluwarsa().format(INPUT_DATE_FMT) : "");
    }

    private void pilihKategoriById(int idKategori) {
        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
            if (cmbKategori.getItemAt(i).getIdKategori() == idKategori) {
                cmbKategori.setSelectedIndex(i);
                return;
            }
        }
    }

    private Produk bacaForm() {
        Produk p = new Produk();
        if (selectedId != null) p.setIdProduk(selectedId);
        p.setKodeProduk(txtKode.getText());
        p.setNamaProduk(txtNama.getText());

        Kategori kat = (Kategori) cmbKategori.getSelectedItem();
        if (kat == null) throw new IllegalArgumentException("Kategori belum tersedia.");
        p.setIdKategori(kat.getIdKategori());

        p.setPemasok(txtPemasok.getText());
        try {
            p.setHarga(Double.parseDouble(txtHarga.getText().trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Harga harus berupa angka.");
        }
        try {
            p.setStok(Integer.parseInt(txtStok.getText().trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stok harus berupa angka bulat.");
        }
        p.setSatuan(txtSatuan.getText());

        String tglStr = txtKedaluwarsa.getText().trim();
        if (!tglStr.isEmpty()) {
            try {
                p.setTanggalKedaluwarsa(LocalDate.parse(tglStr, INPUT_DATE_FMT));
            } catch (DateTimeParseException e1) {
                try {
                    p.setTanggalKedaluwarsa(LocalDate.parse(tglStr));
                } catch (DateTimeParseException e2) {
                    throw new IllegalArgumentException("Format tanggal kedaluwarsa harus dd/MM/yyyy (contoh: 15/01/2027).");
                }
            }
        }
        return p;
    }

    private void aksiSimpan() {
        try {
            selectedId = null;
            controller.simpan(this, bacaForm());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiUbah() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih produk dari tabel terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            controller.ubah(this, bacaForm());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapus() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih produk yang akan dihapus dari tabel.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        controller.hapus(this, selectedId, txtNama.getText());
    }

    public void resetForm() {
        selectedId = null;
        txtKode.setText("");
        txtNama.setText("");
        txtPemasok.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        txtSatuan.setText("");
        txtKedaluwarsa.setText("");
        table.clearSelection();
    }

    @Override
    public void refreshData() {
        controller.muatData(this);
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
            lbl.setHorizontalAlignment(column >= 4 ? SwingConstants.RIGHT : SwingConstants.LEFT);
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

    private static class ExpiryBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel wrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
            wrap.setBackground(isSelected ? Theme.SURFACE_LOW : Theme.SURFACE);

            String text = value != null ? value.toString() : "Non-Expired";
            JLabel badge = new JLabel(text);
            badge.setFont(Theme.LABEL_SM);
            badge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));

            if ("Non-Expired".equals(text)) {
                badge.setOpaque(false);
                badge.setForeground(Theme.ON_SURFACE_VARIANT);
            } else {
                try {
                    LocalDate tgl = LocalDate.parse(text, INPUT_DATE_FMT);
                    long sisa = ChronoUnit.DAYS.between(LocalDate.now(), tgl);
                    badge.setOpaque(true);
                    if (sisa <= 3) {
                        badge.setBackground(Theme.ERROR_BG);
                        badge.setForeground(Theme.ERROR);
                    } else if (sisa <= 14) {
                        badge.setBackground(Theme.WARNING_BG);
                        badge.setForeground(Theme.WARNING);
                    } else {
                        badge.setBackground(Theme.SUCCESS_BG);
                        badge.setForeground(Theme.SUCCESS);
                    }
                } catch (Exception e) {
                    badge.setOpaque(false);
                    badge.setForeground(Theme.ON_SURFACE_VARIANT);
                }
            }
            wrap.add(badge);
            return wrap;
        }
    }
}
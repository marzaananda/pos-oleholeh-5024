package com.oleholehpos.view;

import com.oleholehpos.controller.KategoriController;
import com.oleholehpos.model.Kategori;
import com.oleholehpos.util.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class KategoriPanel extends BasePanel {
    private final KategoriController controller = new KategoriController();
    private List<Kategori> daftarKategori = new ArrayList<>();
    private Integer selectedId = null;

    private JTextField txtNama;
    private JTextArea txtDeskripsi;
    private DefaultTableModel tableModel;
    private JTable table;

    public KategoriPanel() {
        setBackground(Theme.LIGHT_BG);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        initComponents();
    }

    private void initComponents() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Theme.LIGHT_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.OUTLINE_VARIANT),
                BorderFactory.createEmptyBorder(0, 0, 12, 0)
        ));

        JLabel lblTitle = new JLabel("Manajemen Kategori");
        lblTitle.setFont(Theme.HEADLINE_MD);
        lblTitle.setForeground(Theme.ON_SURFACE);

        JLabel lblSub = new JLabel("Kelompokkan produk oleh-oleh untuk memudahkan pencarian kasir.");
        lblSub.setFont(Theme.BODY_SM);
        lblSub.setForeground(Theme.ON_SURFACE_VARIANT);

        header.add(lblTitle);
        header.add(Box.createRigidArea(new Dimension(0, 2)));
        header.add(lblSub);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setBackground(Theme.LIGHT_BG);

        // Kiri: Form Kategori
        JPanel leftWrap = new JPanel(new BorderLayout());
        leftWrap.setBackground(Theme.LIGHT_BG);
        leftWrap.setPreferredSize(new Dimension(320, 0));

        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBackground(Theme.SURFACE);
        formCard.setBorder(Theme.createOutlineBorder(16));

        JLabel lblFormTitle = new JLabel("Form Kategori");
        lblFormTitle.setFont(Theme.TITLE_MD);
        lblFormTitle.setForeground(Theme.ON_SURFACE);
        lblFormTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(lblFormTitle);
        formCard.add(Box.createRigidArea(new Dimension(0, 14)));

        txtNama = new JTextField();
        txtNama.setFont(Theme.BODY_SM);
        txtNama.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.OUTLINE_VARIANT, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        txtNama.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        formCard.add(buatLabel("Nama Kategori"));
        formCard.add(Box.createRigidArea(new Dimension(0, 4)));
        formCard.add(txtNama);
        formCard.add(Box.createRigidArea(new Dimension(0, 12)));

        txtDeskripsi = new JTextArea(4, 20);
        txtDeskripsi.setFont(Theme.BODY_SM);
        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);
        txtDeskripsi.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JScrollPane scrollDesc = new JScrollPane(txtDeskripsi);
        scrollDesc.setBorder(BorderFactory.createLineBorder(Theme.OUTLINE_VARIANT, 1));
        scrollDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        formCard.add(buatLabel("Deskripsi"));
        formCard.add(Box.createRigidArea(new Dimension(0, 4)));
        formCard.add(scrollDesc);
        formCard.add(Box.createRigidArea(new Dimension(0, 16)));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnPanel.setBackground(Theme.SURFACE);
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnSimpan = buatTombol("Simpan", Theme.CHARCOAL, Theme.ON_CHARCOAL);
        JButton btnUbah = buatTombol("Ubah", Theme.SOFT_GRAY, Theme.ON_SOFT_GRAY);
        JButton btnHapus = buatTombol("Hapus", Theme.ERROR, Theme.ON_CHARCOAL);
        JButton btnReset = buatTombol("Reset", Theme.SOFT_GRAY, Theme.ON_SOFT_GRAY);

        btnSimpan.addActionListener(e -> {
            selectedId = null;
            controller.simpan(this, new Kategori(0, txtNama.getText(), txtDeskripsi.getText()));
        });
        btnUbah.addActionListener(e -> {
            if (selectedId == null) {
                JOptionPane.showMessageDialog(this, "Pilih kategori dari tabel terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            controller.ubah(this, new Kategori(selectedId, txtNama.getText(), txtDeskripsi.getText()));
        });
        btnHapus.addActionListener(e -> {
            if (selectedId == null) {
                JOptionPane.showMessageDialog(this, "Pilih kategori yang akan dihapus.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            controller.hapus(this, selectedId, txtNama.getText());
        });
        btnReset.addActionListener(e -> resetForm());

        btnPanel.add(btnSimpan);
        btnPanel.add(btnUbah);
        btnPanel.add(btnHapus);
        btnPanel.add(btnReset);
        formCard.add(btnPanel);

        leftWrap.add(formCard, BorderLayout.NORTH);
        body.add(leftWrap, BorderLayout.WEST);

        // Kanan: Tabel Kategori
        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Kategori", "Deskripsi", "Produk"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(40);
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

        table.getColumnModel().getColumn(0).setCellRenderer(new CellRenderer(Theme.ON_SURFACE_VARIANT, Theme.MONO_MD, SwingConstants.LEFT));
        table.getColumnModel().getColumn(1).setCellRenderer(new CellRenderer(Theme.ON_SURFACE, Theme.LABEL_SM, SwingConstants.LEFT));
        table.getColumnModel().getColumn(2).setCellRenderer(new CellRenderer(Theme.ON_SURFACE_VARIANT, Theme.BODY_SM, SwingConstants.LEFT));
        table.getColumnModel().getColumn(3).setCellRenderer(new CellRenderer(Theme.ON_SURFACE, Theme.LABEL_SM, SwingConstants.RIGHT));

        table.getColumnModel().getColumn(0).setPreferredWidth(75);
        table.getColumnModel().getColumn(0).setMaxWidth(85);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(3).setMaxWidth(80);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                Kategori k = daftarKategori.get(table.getSelectedRow());
                selectedId = k.getIdKategori();
                txtNama.setText(k.getNamaKategori());
                txtDeskripsi.setText(k.getDeskripsi() != null ? k.getDeskripsi() : "");
            }
        });

        JScrollPane scrollTable = new JScrollPane(table);
        scrollTable.setBorder(BorderFactory.createLineBorder(Theme.OUTLINE_VARIANT, 1));
        scrollTable.getViewport().setBackground(Theme.SURFACE);

        body.add(scrollTable, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JLabel buatLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.LABEL_SM);
        lbl.setForeground(Theme.ON_SURFACE);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JButton buatTombol(String text, Color bg, Color fg) {
        JButton btn = Theme.createSharpButton(text, bg, fg);
        btn.setFont(Theme.LABEL_SM);
        btn.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        return btn;
    }

    public void tampilkanTabel(List<Kategori> list, Map<Integer, Integer> jumlahProdukMap) {
        this.daftarKategori = list;
        tableModel.setRowCount(0);
        for (Kategori k : list) {
            String kodeId = String.format("KAT-%02d", k.getIdKategori());
            int jumlah = jumlahProdukMap.getOrDefault(k.getIdKategori(), 0);
            tableModel.addRow(new Object[]{
                    kodeId,
                    k.getNamaKategori(),
                    k.getDeskripsi() != null ? k.getDeskripsi() : "-",
                    jumlah
            });
        }
    }

    public void resetForm() {
        selectedId = null;
        txtNama.setText("");
        txtDeskripsi.setText("");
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
            lbl.setHorizontalAlignment(column == 3 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.OUTLINE_VARIANT),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)
            ));
            return lbl;
        }
    }

    private static class CellRenderer extends DefaultTableCellRenderer {
        private final Color color;
        private final Font font;
        private final int align;

        public CellRenderer(Color color, Font font, int align) {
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
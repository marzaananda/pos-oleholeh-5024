package com.oleholehpos.view;

import com.oleholehpos.model.DetailTransaksi;
import com.oleholehpos.model.Transaksi;
import com.oleholehpos.util.FormatUtil;
import com.oleholehpos.util.Theme;

import javax.swing.*;
import java.awt.*;

public class StrukDialog extends JDialog {
    private final Transaksi transaksi;
    private JTextArea txtStruk;

    public StrukDialog(Window owner, Transaksi transaksi) {
        super(owner, "Struk Pembayaran", ModalityType.APPLICATION_MODAL);
        this.transaksi = transaksi;
        setSize(380, 520);
        setResizable(false);
        setLocationRelativeTo(owner);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header Charcoal
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.CHARCOAL);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel lblTitle = new JLabel("Struk Pembayaran");
        lblTitle.setFont(Theme.TITLE_MD);
        lblTitle.setForeground(Theme.ON_CHARCOAL);
        header.add(lblTitle, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        // Konten Struk Monospace
        txtStruk = new JTextArea(buatKontenStruk());
        txtStruk.setFont(Theme.MONO_MD);
        txtStruk.setEditable(false);
        txtStruk.setBackground(Theme.SURFACE);
        txtStruk.setForeground(Theme.ON_SURFACE);
        txtStruk.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JScrollPane scroll = new JScrollPane(txtStruk);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);

        // Footer Tombol Tutup & Cetak
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(Theme.SURFACE_LOW);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.OUTLINE_VARIANT));

        JButton btnTutup = Theme.createSharpButton("Tutup", Theme.SOFT_GRAY, Theme.ON_SOFT_GRAY);
        btnTutup.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        btnTutup.addActionListener(e -> dispose());

        JButton btnCetak = Theme.createSharpButton("Cetak", Theme.CHARCOAL, Theme.ON_CHARCOAL);
        btnCetak.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btnCetak.addActionListener(e -> cetakStruk());

        footer.add(btnTutup);
        footer.add(btnCetak);
        add(footer, BorderLayout.SOUTH);
    }

    private String buatKontenStruk() {
        StringBuilder sb = new StringBuilder();
        sb.append("      TOKO OLEH-OLEH NUSANTARA\n");
        sb.append("     Jl. Siliwangi No. 25, Cianjur\n");
        sb.append("         Telp: (0263) 555-0192\n");
        sb.append("--------------------------------------\n");
        sb.append(formatBaris("No. Nota", transaksi.getKodeTransaksi())).append("\n");
        sb.append(formatBaris("Tanggal", FormatUtil.formatTanggalWaktu(transaksi.getTanggalTransaksi()))).append("\n");
        sb.append(formatBaris("Kasir", transaksi.getNamaKasir() != null ? transaksi.getNamaKasir() : "-")).append("\n");
        sb.append(formatBaris("Pelanggan", transaksi.getNamaPelanggan() != null ? transaksi.getNamaPelanggan() : "Umum")).append("\n");
        sb.append("--------------------------------------\n");

        for (DetailTransaksi item : transaksi.getItems()) {
            String nama = item.getNamaProduk();
            if (nama.length() > 20) nama = nama.substring(0, 20);
            String kiri = nama + " (x" + item.getJumlah() + ")";
            String kanan = FormatUtil.formatRupiah(item.getSubtotal()).replace("Rp", "").trim();
            sb.append(formatBaris(kiri, kanan)).append("\n");
        }

        sb.append("--------------------------------------\n");
        sb.append(formatBaris("Subtotal", FormatUtil.formatRupiah(transaksi.getSubtotalHarga()))).append("\n");
        sb.append(formatBaris("Diskon", FormatUtil.formatRupiah(transaksi.getDiskon()))).append("\n");
        sb.append(formatBaris("TOTAL", FormatUtil.formatRupiah(transaksi.getTotalHarga()))).append("\n");
        sb.append(formatBaris(transaksi.getMetodePembayaran(), FormatUtil.formatRupiah(transaksi.getNominalBayar()))).append("\n");
        sb.append(formatBaris("KEMBALI", FormatUtil.formatRupiah(transaksi.getKembalian()))).append("\n");
        sb.append("--------------------------------------\n");
        sb.append("   Terima kasih atas kunjungan Anda!\n");
        return sb.toString();
    }

    private String formatBaris(String kiri, String kanan) {
        int lebar = 38;
        int spasi = Math.max(1, lebar - kiri.length() - kanan.length());
        return kiri + " ".repeat(spasi) + kanan;
    }

    private void cetakStruk() {
        try {
            txtStruk.print();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak struk: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
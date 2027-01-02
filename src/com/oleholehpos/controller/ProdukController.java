package com.oleholehpos.controller;

import com.oleholehpos.model.Kategori;
import com.oleholehpos.model.Produk;
import com.oleholehpos.service.KategoriService;
import com.oleholehpos.service.ProdukService;
import com.oleholehpos.view.ProdukPanel;

import javax.swing.JOptionPane;
import java.util.List;

public class ProdukController {
    private final ProdukService produkService = new ProdukService();
    private final KategoriService kategoriService = new KategoriService();

    public void muatData(ProdukPanel view) {
        try {
            List<Kategori> kategoriList = kategoriService.getAll();
            List<Produk> produkList = produkService.getAll();
            view.tampilkanKategori(kategoriList);
            view.tampilkanTabel(produkList);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Gagal memuat data produk: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void cari(ProdukPanel view, String keyword) {
        try {
            List<Produk> hasil = produkService.cariProduk(keyword, null);
            view.tampilkanTabel(hasil);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Gagal mencari produk: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void simpan(ProdukPanel view, Produk produk) {
        try {
            produkService.simpan(produk);
            JOptionPane.showMessageDialog(view, "Produk berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            view.resetForm();
            muatData(view);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, e.getMessage(), "Validasi / Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void ubah(ProdukPanel view, Produk produk) {
        try {
            produkService.ubah(produk);
            JOptionPane.showMessageDialog(view, "Produk berhasil diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            view.resetForm();
            muatData(view);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, e.getMessage(), "Validasi / Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void hapus(ProdukPanel view, int idProduk, String namaProduk) {
        int konfirmasi = JOptionPane.showConfirmDialog(
                view,
                "Hapus produk \"" + namaProduk + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try {
            produkService.hapus(idProduk);
            JOptionPane.showMessageDialog(view, "Produk berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            view.resetForm();
            muatData(view);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, e.getMessage(), "Gagal Hapus", JOptionPane.ERROR_MESSAGE);
        }
    }
}
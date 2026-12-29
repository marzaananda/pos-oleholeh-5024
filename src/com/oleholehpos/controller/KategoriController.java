package com.oleholehpos.controller;

import com.oleholehpos.model.Kategori;
import com.oleholehpos.model.Produk;
import com.oleholehpos.service.KategoriService;
import com.oleholehpos.service.ProdukService;
import com.oleholehpos.view.KategoriPanel;

import javax.swing.JOptionPane;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KategoriController {
    private final KategoriService kategoriService = new KategoriService();
    private final ProdukService produkService = new ProdukService();

    public void muatData(KategoriPanel view) {
        try {
            List<Kategori> daftarKategori = kategoriService.getAll();
            List<Produk> daftarProduk = produkService.getAll();

            Map<Integer, Integer> jumlahProdukMap = new HashMap<>();
            for (Produk p : daftarProduk) {
                jumlahProdukMap.put(p.getIdKategori(), jumlahProdukMap.getOrDefault(p.getIdKategori(), 0) + 1);
            }

            view.tampilkanTabel(daftarKategori, jumlahProdukMap);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Gagal memuat kategori: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void simpan(KategoriPanel view, Kategori kategori) {
        try {
            kategoriService.simpan(kategori);
            JOptionPane.showMessageDialog(view, "Kategori berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            view.resetForm();
            muatData(view);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, e.getMessage(), "Validasi / Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void ubah(KategoriPanel view, Kategori kategori) {
        try {
            kategoriService.ubah(kategori);
            JOptionPane.showMessageDialog(view, "Kategori berhasil diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            view.resetForm();
            muatData(view);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, e.getMessage(), "Validasi / Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void hapus(KategoriPanel view, int idKategori, String namaKategori) {
        int konfirmasi = JOptionPane.showConfirmDialog(
                view,
                "Hapus kategori \"" + namaKategori + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try {
            kategoriService.hapus(idKategori);
            JOptionPane.showMessageDialog(view, "Kategori berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            view.resetForm();
            muatData(view);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, e.getMessage(), "Gagal Hapus", JOptionPane.ERROR_MESSAGE);
        }
    }
}
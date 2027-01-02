package com.oleholehpos.controller;

import com.oleholehpos.model.Kategori;
import com.oleholehpos.model.Pelanggan;
import com.oleholehpos.model.Produk;
import com.oleholehpos.model.Transaksi;
import com.oleholehpos.service.KategoriService;
import com.oleholehpos.service.PelangganService;
import com.oleholehpos.service.ProdukService;
import com.oleholehpos.service.TransaksiService;
import com.oleholehpos.view.StrukDialog;
import com.oleholehpos.view.TransaksiPanel;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TransaksiController {
    private final ProdukService produkService = new ProdukService();
    private final KategoriService kategoriService = new KategoriService();
    private final PelangganService pelangganService = new PelangganService();
    private final TransaksiService transaksiService = new TransaksiService();

    public void muatDataAwal(TransaksiPanel view) {
        try {
            List<Kategori> kategoriList = kategoriService.getAll();
            List<Pelanggan> pelangganList = pelangganService.getAll();
            List<Produk> produkList = produkService.getAll();

            view.tampilkanKategori(kategoriList);
            view.tampilkanPelanggan(pelangganList);
            view.tampilkanProduk(produkList);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Gagal memuat data kasir: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void cariProduk(TransaksiPanel view, String keyword, Integer idKategori) {
        try {
            List<Produk> hasil = produkService.cariProduk(keyword, idKategori);
            view.tampilkanProduk(hasil);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Gagal mencari produk: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void prosesBayar(TransaksiPanel view, Transaksi trx) {
        try {
            Transaksi hasil = transaksiService.prosesTransaksi(trx);
            Window parent = SwingUtilities.getWindowAncestor(view);
            StrukDialog dialog = new StrukDialog(parent, hasil);
            dialog.setVisible(true);

            view.resetTransaksi();
            muatDataAwal(view);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, e.getMessage(), "Transaksi Gagal", JOptionPane.WARNING_MESSAGE);
        }
    }
}
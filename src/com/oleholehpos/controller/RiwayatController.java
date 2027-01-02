package com.oleholehpos.controller;

import com.oleholehpos.model.DetailTransaksi;
import com.oleholehpos.model.Transaksi;
import com.oleholehpos.service.LaporanService;
import com.oleholehpos.view.RiwayatPanel;
import com.oleholehpos.view.StrukDialog;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class RiwayatController {
    private final LaporanService laporanService = new LaporanService();

    public void muatRiwayat(RiwayatPanel view) {
        try {
            List<Transaksi> daftar = laporanService.getRiwayatTransaksi();
            view.tampilkanDaftarTransaksi(daftar);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Gagal memuat riwayat transaksi: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void muatDetail(RiwayatPanel view, Transaksi trx) {
        try {
            List<DetailTransaksi> items = laporanService.getDetailTransaksi(trx.getIdTransaksi());
            trx.setItems(items);
            view.tampilkanDetailItem(trx, items);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Gagal memuat detail item: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void bukaStruk(RiwayatPanel view, Transaksi trx) {
        try {
            if (trx.getItems() == null || trx.getItems().isEmpty()) {
                trx.setItems(laporanService.getDetailTransaksi(trx.getIdTransaksi()));
            }
            Window parent = SwingUtilities.getWindowAncestor(view);
            new StrukDialog(parent, trx).setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Gagal membuka struk: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
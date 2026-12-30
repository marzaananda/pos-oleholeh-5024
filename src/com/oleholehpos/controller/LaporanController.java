package com.oleholehpos.controller;

import com.oleholehpos.model.Transaksi;
import com.oleholehpos.service.LaporanService;
import com.oleholehpos.view.LaporanPanel;

import javax.swing.JOptionPane;
import java.time.LocalDate;
import java.util.List;

public class LaporanController {
    private final LaporanService laporanService = new LaporanService();

    public void tampilkanLaporan(LaporanPanel view, LocalDate mulai, LocalDate akhir) {
        try {
            List<Transaksi> daftar = laporanService.getLaporanPeriode(mulai, akhir);
            double totalOmzet = 0;
            for (Transaksi t : daftar) {
                totalOmzet += t.getTotalHarga();
            }
            view.tampilkanHasil(daftar, totalOmzet, mulai, akhir);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    view,
                    e.getMessage(),
                    "Validasi / Error Laporan",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
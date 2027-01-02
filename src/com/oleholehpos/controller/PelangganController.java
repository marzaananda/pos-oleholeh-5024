package com.oleholehpos.controller;

import com.oleholehpos.model.Pelanggan;
import com.oleholehpos.service.PelangganService;
import com.oleholehpos.view.PelangganPanel;

import javax.swing.JOptionPane;
import java.util.List;

public class PelangganController {
    private final PelangganService pelangganService = new PelangganService();

    public void muatData(PelangganPanel view) {
        try {
            List<Pelanggan> daftar = pelangganService.getAll();
            view.tampilkanTabel(daftar);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Gagal memuat pelanggan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void simpan(PelangganPanel view, Pelanggan pelanggan) {
        try {
            pelangganService.simpan(pelanggan);
            JOptionPane.showMessageDialog(view, "Pelanggan berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            view.resetForm();
            muatData(view);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, e.getMessage(), "Validasi / Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void ubah(PelangganPanel view, Pelanggan pelanggan) {
        try {
            pelangganService.ubah(pelanggan);
            JOptionPane.showMessageDialog(view, "Pelanggan berhasil diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            view.resetForm();
            muatData(view);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, e.getMessage(), "Validasi / Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void hapus(PelangganPanel view, int idPelanggan, String namaPelanggan) {
        int konfirmasi = JOptionPane.showConfirmDialog(
                view,
                "Hapus pelanggan \"" + namaPelanggan + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try {
            pelangganService.hapus(idPelanggan);
            JOptionPane.showMessageDialog(view, "Pelanggan berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            view.resetForm();
            muatData(view);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, e.getMessage(), "Gagal Hapus", JOptionPane.ERROR_MESSAGE);
        }
    }
}
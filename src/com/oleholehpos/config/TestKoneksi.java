package com.oleholehpos.config;

import java.sql.Connection;

public class TestKoneksi {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("Koneksi via .env BERHASIL!");
            System.out.println("Database aktif : " + conn.getCatalog());
            System.out.println("URL            : " + conn.getMetaData().getURL());
        } catch (Exception e) {
            System.err.println("Koneksi GAGAL: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
package com.laundry;

import com.laundry.config.DatabaseConnection;
import com.laundry.view.AppLaundry;

import javax.swing.*;

/**
 * Entry Point Aplikasi Kelompok 1 Laundry (Proyek PBO - MVC).
 */
public class Main {
    public static void main(String[] args) {
        // Mengatur tampilan UI agar lebih modern (Nimbus Look & Feel)
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            try {
                // Otomatis menyiapkan database & tabel jika belum ada di MySQL
                DatabaseConnection.initializeDatabase();
                new AppLaundry().setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    null,
                    "Gagal terhubung ke MySQL!\n\n" +
                    "Pastikan:\n" +
                    "1. MySQL / XAMPP sudah dijalankan (Start).\n" +
                    "2. Username/Password di DatabaseConnection.java sudah sesuai.\n\n" +
                    "Detail error: " + ex.getMessage(),
                    "Koneksi Database Gagal",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}

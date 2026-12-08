package com.laundry.view;

import com.laundry.controller.PaketController;
import com.laundry.controller.TransaksiController;
import com.laundry.model.PaketLaundry;
import com.laundry.model.TransaksiLaundry;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * View utama aplikasi Kelompok 1 Laundry (Java Swing - Arsitektur MVC).
 */
public class MainFrame extends JFrame {

    private final PaketController paketController = new PaketController();
    private final TransaksiController transaksiController = new TransaksiController();
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    // Palette warna modern
    private static final Color PRIMARY_COLOR = new Color(25, 118, 210);
    private static final Color SUCCESS_COLOR = new Color(46, 125, 50);
    private static final Color WARNING_COLOR = new Color(237, 108, 2);
    private static final Color DANGER_COLOR = new Color(211, 47, 47);
    private static final Color BG_LIGHT = new Color(245, 247, 250);

    // Komponen Dashboard
    private JLabel lblTotalTransaksi;
    private JLabel lblTotalPendapatan;
    private JLabel lblSedangProses;
    private JLabel lblTotalBerat;

    // Komponen Tab Transaksi
    private JTextField txtNamaPelanggan;
    private JTextField txtNoHp;
    private JComboBox<PaketLaundry> cmbPaket;
    private JTextField txtBerat;
    private JComboBox<String> cmbStatus;
    private JLabel lblSubtotal;
    private JLabel lblDiskon;
    private JLabel lblTotalHarga;
    private JLabel lblEstimasiSelesai;
    private JLabel lblFotoPreview;
    private JTextField txtCariTransaksi;
    private JTable tblTransaksi;
    private DefaultTableModel modelTransaksi;

    private int selectedTransaksiId = -1;
    private LocalDate selectedTanggalMasuk = null;
    private byte[] currentFotoBytes = null;
    private List<TransaksiLaundry> currentTransaksiList = new ArrayList<>();

    // Komponen Tab Paket
    private JTextField txtNamaPaket;
    private JTextField txtHargaPerKg;
    private JTextField txtEstimasiHari;
    private JTable tblPaket;
    private DefaultTableModel modelPaket;
    private int selectedPaketId = -1;

    public MainFrame() {
        setTitle("Kelompok 1 Laundry - Sistem Manajemen Laundry (MVC + MySQL)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 740);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createHeaderPanel(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabbedPane.addTab("  Transaksi Laundry  ", createTransaksiPanel());
        tabbedPane.addTab("  Master Paket Laundry  ", createPaketPanel());
        add(tabbedPane, BorderLayout.CENTER);

        loadAllData();
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_COLOR);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);

        JLabel title = new JLabel("KELOMPOK 1 LAUNDRY");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel subtitle = new JLabel("Aplikasi Desktop PBO | Arsitektur MVC • Relasi MySQL • Diskon Otomatis >= 5 Kg • Upload Foto Cucian");
        subtitle.setForeground(new Color(220, 235, 255));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));

        titleBox.add(title);
        titleBox.add(subtitle);
        header.add(titleBox, BorderLayout.WEST);

        // Panel Ringkasan Statistik di Header
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        statsPanel.setOpaque(false);

        lblTotalTransaksi = createStatCard(statsPanel, "Total Order", "0");
        lblSedangProses = createStatCard(statsPanel, "Sedang Proses", "0");
        lblTotalBerat = createStatCard(statsPanel, "Total Berat", "0 kg");
        lblTotalPendapatan = createStatCard(statsPanel, "Pendapatan", "Rp 0");

        header.add(statsPanel, BorderLayout.EAST);
        return header;
    }

    private JLabel createStatCard(JPanel parent, String label, String initialValue) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(new Color(255, 255, 255, 35));
        card.setBorder(new EmptyBorder(6, 12, 6, 12));

        JLabel lblTitle = new JLabel(label);
        lblTitle.setForeground(new Color(225, 240, 255));
        lblTitle.setFont(new Font("SansSerif", Font.PLAIN, 11));

        JLabel lblValue = new JLabel(initialValue);
        lblValue.setForeground(Color.WHITE);
        lblValue.setFont(new Font("SansSerif", Font.BOLD, 14));

        card.add(lblTitle);
        card.add(lblValue);
        parent.add(card);
        return lblValue;
    }

    // ==================== TAB 1: TRANSAKSI LAUNDRY ====================
    private JPanel createTransaksiPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Panel Form Kiri
        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setPreferredSize(new Dimension(380, 0));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder("Form Input Transaksi"),
                new EmptyBorder(8, 10, 10, 10)
        ));

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtNamaPelanggan = new JTextField();
        txtNoHp = new JTextField();
        cmbPaket = new JComboBox<>();
        txtBerat = new JTextField();
        cmbStatus = new JComboBox<>(new String[]{"Proses", "Selesai", "Diambil"});

        int row = 0;
        addFormRow(formGrid, gbc, row++, "Nama Pelanggan", txtNamaPelanggan);
        addFormRow(formGrid, gbc, row++, "No. HP / WA", txtNoHp);
        addFormRow(formGrid, gbc, row++, "Paket Laundry", cmbPaket);
        addFormRow(formGrid, gbc, row++, "Berat (Kg)", txtBerat);
        addFormRow(formGrid, gbc, row++, "Status Cucian", cmbStatus);

        // Tombol Hitung Preview Biaya
        JButton btnHitung = createButton("Hitung Otomatis", new Color(69, 90, 100));
        btnHitung.addActionListener(e -> updatePreviewPerhitungan());
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        formGrid.add(btnHitung, gbc);

        // Panel Hasil Perhitungan Otomatis (Nilai Tambah)
        JPanel calcPanel = new JPanel(new GridLayout(4, 2, 4, 4));
        calcPanel.setBackground(new Color(238, 246, 255));
        calcPanel.setBorder(new EmptyBorder(8, 10, 8, 10));

        lblSubtotal = new JLabel("Rp 0");
        lblDiskon = new JLabel("Rp 0 (Diskon 10% >= 5kg)");
        lblDiskon.setForeground(SUCCESS_COLOR);
        lblTotalHarga = new JLabel("Rp 0");
        lblTotalHarga.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTotalHarga.setForeground(PRIMARY_COLOR);
        lblEstimasiSelesai = new JLabel("-");

        calcPanel.add(new JLabel("Subtotal:"));
        calcPanel.add(lblSubtotal);
        calcPanel.add(new JLabel("Diskon:"));
        calcPanel.add(lblDiskon);
        calcPanel.add(new JLabel("Total Bayar:"));
        calcPanel.add(lblTotalHarga);
        calcPanel.add(new JLabel("Estimasi Selesai:"));
        calcPanel.add(lblEstimasiSelesai);

        gbc.gridy = row++;
        formGrid.add(calcPanel, gbc);

        // Panel Upload & Preview Foto Cucian (Nilai Tambah Gambar)
        JPanel fotoPanel = new JPanel(new BorderLayout(6, 6));
        fotoPanel.setBackground(Color.WHITE);
        fotoPanel.setBorder(new TitledBorder("Foto Cucian / Nota (Opsional)"));

        lblFotoPreview = new JLabel("Belum ada foto", SwingConstants.CENTER);
        lblFotoPreview.setPreferredSize(new Dimension(180, 115));
        lblFotoPreview.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        lblFotoPreview.setOpaque(true);
        lblFotoPreview.setBackground(new Color(250, 250, 250));

        JPanel fotoBtnPanel = new JPanel(new GridLayout(1, 2, 6, 0));
        fotoBtnPanel.setBackground(Color.WHITE);
        JButton btnUploadFoto = createButton("Pilih Foto", PRIMARY_COLOR);
        JButton btnHapusFoto = createButton("Hapus Foto", Color.GRAY);

        btnUploadFoto.addActionListener(e -> pilihFotoCucian());
        btnHapusFoto.addActionListener(e -> {
            currentFotoBytes = null;
            lblFotoPreview.setIcon(null);
            lblFotoPreview.setText("Belum ada foto");
        });

        fotoBtnPanel.add(btnUploadFoto);
        fotoBtnPanel.add(btnHapusFoto);

        fotoPanel.add(lblFotoPreview, BorderLayout.CENTER);
        fotoPanel.add(fotoBtnPanel, BorderLayout.SOUTH);

        gbc.gridy = row++;
        formGrid.add(fotoPanel, gbc);

        leftPanel.add(new JScrollPane(formGrid), BorderLayout.CENTER);

        // Tombol CRUD Transaksi
        JPanel actionPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        actionPanel.setBackground(Color.WHITE);
        actionPanel.setBorder(new EmptyBorder(8, 0, 0, 0));

        JButton btnSimpan = createButton("Simpan Baru", SUCCESS_COLOR);
        JButton btnUbah = createButton("Update Data", WARNING_COLOR);
        JButton btnHapus = createButton("Hapus", DANGER_COLOR);
        JButton btnReset = createButton("Reset Form", Color.DARK_GRAY);

        btnSimpan.addActionListener(e -> simpanTransaksi());
        btnUbah.addActionListener(e -> ubahTransaksi());
        btnHapus.addActionListener(e -> hapusTransaksi());
        btnReset.addActionListener(e -> resetFormTransaksi());

        actionPanel.add(btnSimpan);
        actionPanel.add(btnUbah);
        actionPanel.add(btnHapus);
        actionPanel.add(btnReset);

        leftPanel.add(actionPanel, BorderLayout.SOUTH);

        // Panel Tabel Kanan
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder("Daftar Transaksi Laundry (Relasi Paket Laundry)"),
                new EmptyBorder(8, 10, 10, 10)
        ));

        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setBackground(Color.WHITE);
        txtCariTransaksi = new JTextField();
        txtCariTransaksi.setToolTipText("Cari nama pelanggan, no HP, paket, atau status...");
        JButton btnCari = createButton("Cari", PRIMARY_COLOR);
        JButton btnRefresh = createButton("Refresh", new Color(69, 90, 100));

        btnCari.addActionListener(e -> loadTabelTransaksi());
        btnRefresh.addActionListener(e -> {
            txtCariTransaksi.setText("");
            loadAllData();
        });

        JPanel searchBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBtns.setBackground(Color.WHITE);
        searchBtns.add(btnCari);
        searchBtns.add(btnRefresh);

        searchPanel.add(new JLabel("Pencarian: "), BorderLayout.WEST);
        searchPanel.add(txtCariTransaksi, BorderLayout.CENTER);
        searchPanel.add(searchBtns, BorderLayout.EAST);

        String[] cols = {"ID", "Pelanggan", "No. HP", "Paket", "Berat", "Diskon", "Total Bayar", "Masuk", "Selesai", "Status", "Foto"};
        modelTransaksi = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tblTransaksi = new JTable(modelTransaksi);
        tblTransaksi.setRowHeight(26);
        tblTransaksi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblTransaksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabelTransaksi();
            }
        });

        rightPanel.add(searchPanel, BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(tblTransaksi), BorderLayout.CENTER);

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.CENTER);

        // Auto-hitung saat ganti paket
        cmbPaket.addActionListener(e -> {
            if (!txtBerat.getText().trim().isEmpty()) {
                updatePreviewPerhitungan();
            }
        });

        return panel;
    }

    // ==================== TAB 2: MASTER PAKET LAUNDRY ====================
    private JPanel createPaketPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setPreferredSize(new Dimension(360, 0));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder("Form Master Paket Laundry"),
                new EmptyBorder(10, 12, 12, 12)
        ));

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtNamaPaket = new JTextField();
        txtHargaPerKg = new JTextField();
        txtEstimasiHari = new JTextField();

        addFormRow(formGrid, gbc, 0, "Nama Paket", txtNamaPaket);
        addFormRow(formGrid, gbc, 1, "Harga / Kg (Rp)", txtHargaPerKg);
        addFormRow(formGrid, gbc, 2, "Estimasi (Hari)", txtEstimasiHari);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(new EmptyBorder(12, 0, 0, 0));

        JButton btnTambah = createButton("Tambah Paket", SUCCESS_COLOR);
        JButton btnUbah = createButton("Update Paket", WARNING_COLOR);
        JButton btnHapus = createButton("Hapus Paket", DANGER_COLOR);
        JButton btnReset = createButton("Reset", Color.DARK_GRAY);

        btnTambah.addActionListener(e -> tambahPaket());
        btnUbah.addActionListener(e -> ubahPaket());
        btnHapus.addActionListener(e -> hapusPaket());
        btnReset.addActionListener(e -> resetFormPaket());

        btnPanel.add(btnTambah);
        btnPanel.add(btnUbah);
        btnPanel.add(btnHapus);
        btnPanel.add(btnReset);

        leftPanel.add(formGrid, BorderLayout.NORTH);
        leftPanel.add(btnPanel, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder("Daftar Paket Laundry"),
                new EmptyBorder(8, 10, 10, 10)
        ));

        String[] cols = {"ID Paket", "Nama Paket", "Harga / Kg", "Estimasi Selesai"};
        modelPaket = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tblPaket = new JTable(modelPaket);
        tblPaket.setRowHeight(26);
        tblPaket.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPaket.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabelPaket();
            }
        });

        rightPanel.add(new JScrollPane(tblPaket), BorderLayout.CENTER);

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.CENTER);
        return panel;
    }

    // ==================== HELPER UI ====================
    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(field, gbc);
    }

    private JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ==================== LOAD DATA ====================
    private void loadAllData() {
        loadPaketData();
        loadTabelTransaksi();
        loadDashboardStats();
    }

    private void loadDashboardStats() {
        try {
            double[] stats = transaksiController.getStatistikDashboard();
            lblTotalTransaksi.setText(String.format("%.0f Order", stats[0]));
            lblTotalPendapatan.setText(rupiahFormat.format(stats[1]));
            lblSedangProses.setText(String.format("%.0f Order", stats[2]));
            lblTotalBerat.setText(String.format("%.1f Kg", stats[3]));
        } catch (SQLException ex) {
            showError("Gagal memuat statistik dashboard: " + ex.getMessage());
        }
    }

    private void loadPaketData() {
        try {
            List<PaketLaundry> list = paketController.getAllPaket();
            modelPaket.setRowCount(0);
            cmbPaket.removeAllItems();

            for (PaketLaundry p : list) {
                modelPaket.addRow(new Object[]{
                    p.getId(),
                    p.getNamaPaket(),
                    rupiahFormat.format(p.getHargaPerKg()),
                    p.getEstimasiHari() + " Hari"
                });
                cmbPaket.addItem(p);
            }
        } catch (SQLException ex) {
            showError("Gagal memuat data paket: " + ex.getMessage());
        }
    }

    private void loadTabelTransaksi() {
        try {
            currentTransaksiList = transaksiController.getAllTransaksi(txtCariTransaksi.getText());
            modelTransaksi.setRowCount(0);

            for (TransaksiLaundry t : currentTransaksiList) {
                modelTransaksi.addRow(new Object[]{
                    t.getId(),
                    t.getNamaPelanggan(),
                    t.getNoHp(),
                    t.getNamaPaket(),
                    t.getBeratKg() + " kg",
                    rupiahFormat.format(t.getDiskon()),
                    rupiahFormat.format(t.getTotalHarga()),
                    t.getTanggalMasuk(),
                    t.getTanggalSelesai(),
                    t.getStatus(),
                    (t.getFotoCucian() != null && t.getFotoCucian().length > 0) ? "Ada" : "-"
                });
            }
        } catch (SQLException ex) {
            showError("Gagal memuat data transaksi: " + ex.getMessage());
        }
    }

    // ==================== AKSI TRANSAKSI ====================
    private void updatePreviewPerhitungan() {
        try {
            PaketLaundry paket = (PaketLaundry) cmbPaket.getSelectedItem();
            if (paket == null) return;
            double berat = Double.parseDouble(txtBerat.getText().trim().replace(",", "."));
            if (berat <= 0) return;

            LocalDate tgl = (selectedTanggalMasuk != null) ? selectedTanggalMasuk : LocalDate.now();
            TransaksiLaundry preview = transaksiController.hitungPreview(paket, berat, tgl);

            lblSubtotal.setText(rupiahFormat.format(preview.getSubtotal()));
            lblDiskon.setText(rupiahFormat.format(preview.getDiskon()) + (preview.getDiskon() > 0 ? " (10%)" : ""));
            lblTotalHarga.setText(rupiahFormat.format(preview.getTotalHarga()));
            lblEstimasiSelesai.setText(preview.getTanggalSelesai().toString());
        } catch (NumberFormatException ex) {
            showError("Masukkan angka berat yang valid (contoh: 3.5)");
        }
    }

    private void pilihFotoCucian() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Cucian / Nota");
        chooser.setFileFilter(new FileNameExtensionFilter("File Gambar (JPG, PNG)", "jpg", "jpeg", "png"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = chooser.getSelectedFile();
                if (file.length() > 5 * 1024 * 1024) {
                    showError("Ukuran gambar maksimal 5 MB.");
                    return;
                }
                currentFotoBytes = Files.readAllBytes(file.toPath());
                tampilkanPreviewFoto(currentFotoBytes);
            } catch (Exception ex) {
                showError("Gagal membaca file gambar: " + ex.getMessage());
            }
        }
    }

    private void tampilkanPreviewFoto(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            lblFotoPreview.setIcon(null);
            lblFotoPreview.setText("Belum ada foto");
            return;
        }
        ImageIcon icon = new ImageIcon(bytes);
        Image scaled = icon.getImage().getScaledInstance(170, 105, Image.SCALE_SMOOTH);
        lblFotoPreview.setText("");
        lblFotoPreview.setIcon(new ImageIcon(scaled));
    }

    private void simpanTransaksi() {
        try {
            PaketLaundry paket = (PaketLaundry) cmbPaket.getSelectedItem();
            double berat = Double.parseDouble(txtBerat.getText().trim().replace(",", "."));
            String status = (String) cmbStatus.getSelectedItem();

            transaksiController.tambahTransaksi(
                    txtNamaPelanggan.getText(),
                    txtNoHp.getText(),
                    paket,
                    berat,
                    status,
                    currentFotoBytes
            );

            JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetFormTransaksi();
            loadTabelTransaksi();
            loadDashboardStats();
        } catch (NumberFormatException ex) {
            showError("Berat cucian harus berupa angka yang valid.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void ubahTransaksi() {
        try {
            PaketLaundry paket = (PaketLaundry) cmbPaket.getSelectedItem();
            double berat = Double.parseDouble(txtBerat.getText().trim().replace(",", "."));
            String status = (String) cmbStatus.getSelectedItem();

            transaksiController.ubahTransaksi(
                    selectedTransaksiId,
                    txtNamaPelanggan.getText(),
                    txtNoHp.getText(),
                    paket,
                    berat,
                    selectedTanggalMasuk,
                    status,
                    currentFotoBytes
            );

            JOptionPane.showMessageDialog(this, "Transaksi berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetFormTransaksi();
            loadTabelTransaksi();
            loadDashboardStats();
        } catch (NumberFormatException ex) {
            showError("Berat cucian harus berupa angka yang valid.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void hapusTransaksi() {
        if (selectedTransaksiId <= 0) {
            showError("Pilih transaksi di tabel yang ingin dihapus.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus transaksi ID #" + selectedTransaksiId + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                transaksiController.hapusTransaksi(selectedTransaksiId);
                JOptionPane.showMessageDialog(this, "Transaksi berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetFormTransaksi();
                loadTabelTransaksi();
                loadDashboardStats();
            } catch (Exception ex) {
                showError("Gagal menghapus transaksi: " + ex.getMessage());
            }
        }
    }

    private void isiFormDariTabelTransaksi() {
        int row = tblTransaksi.getSelectedRow();
        if (row < 0 || row >= currentTransaksiList.size()) return;

        TransaksiLaundry t = currentTransaksiList.get(row);
        selectedTransaksiId = t.getId();
        selectedTanggalMasuk = t.getTanggalMasuk();
        currentFotoBytes = t.getFotoCucian();

        txtNamaPelanggan.setText(t.getNamaPelanggan());
        txtNoHp.setText(t.getNoHp());
        txtBerat.setText(String.valueOf(t.getBeratKg()));
        cmbStatus.setSelectedItem(t.getStatus());

        for (int i = 0; i < cmbPaket.getItemCount(); i++) {
            if (cmbPaket.getItemAt(i).getId() == t.getIdPaket()) {
                cmbPaket.setSelectedIndex(i);
                break;
            }
        }

        lblSubtotal.setText(rupiahFormat.format(t.getSubtotal()));
        lblDiskon.setText(rupiahFormat.format(t.getDiskon()));
        lblTotalHarga.setText(rupiahFormat.format(t.getTotalHarga()));
        lblEstimasiSelesai.setText(t.getTanggalSelesai() != null ? t.getTanggalSelesai().toString() : "-");
        tampilkanPreviewFoto(currentFotoBytes);
    }

    private void resetFormTransaksi() {
        selectedTransaksiId = -1;
        selectedTanggalMasuk = null;
        currentFotoBytes = null;
        txtNamaPelanggan.setText("");
        txtNoHp.setText("");
        txtBerat.setText("");
        cmbStatus.setSelectedIndex(0);
        if (cmbPaket.getItemCount() > 0) cmbPaket.setSelectedIndex(0);
        lblSubtotal.setText("Rp 0");
        lblDiskon.setText("Rp 0 (Diskon 10% >= 5kg)");
        lblTotalHarga.setText("Rp 0");
        lblEstimasiSelesai.setText("-");
        lblFotoPreview.setIcon(null);
        lblFotoPreview.setText("Belum ada foto");
        tblTransaksi.clearSelection();
    }

    // ==================== AKSI MASTER PAKET ====================
    private void tambahPaket() {
        try {
            double harga = Double.parseDouble(txtHargaPerKg.getText().trim().replace(",", "."));
            int estimasi = Integer.parseInt(txtEstimasiHari.getText().trim());
            paketController.tambahPaket(txtNamaPaket.getText(), harga, estimasi);

            JOptionPane.showMessageDialog(this, "Paket berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetFormPaket();
            loadPaketData();
        } catch (NumberFormatException ex) {
            showError("Harga dan Estimasi Hari harus berupa angka.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void ubahPaket() {
        try {
            double harga = Double.parseDouble(txtHargaPerKg.getText().trim().replace(",", "."));
            int estimasi = Integer.parseInt(txtEstimasiHari.getText().trim());
            paketController.ubahPaket(selectedPaketId, txtNamaPaket.getText(), harga, estimasi);

            JOptionPane.showMessageDialog(this, "Paket berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetFormPaket();
            loadAllData();
        } catch (NumberFormatException ex) {
            showError("Harga dan Estimasi Hari harus berupa angka.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void hapusPaket() {
        if (selectedPaketId <= 0) {
            showError("Pilih paket yang ingin dihapus dari tabel.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus paket ID #" + selectedPaketId + "?\n(Paket yang sudah dipakai di transaksi tidak bisa dihapus)",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                paketController.hapusPaket(selectedPaketId);
                JOptionPane.showMessageDialog(this, "Paket berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetFormPaket();
                loadPaketData();
            } catch (SQLException ex) {
                showError("Paket tidak dapat dihapus karena masih digunakan oleh data transaksi.\nDetail: " + ex.getMessage());
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void isiFormDariTabelPaket() {
        int row = tblPaket.getSelectedRow();
        if (row < 0) return;

        try {
            List<PaketLaundry> list = paketController.getAllPaket();
            if (row < list.size()) {
                PaketLaundry p = list.get(row);
                selectedPaketId = p.getId();
                txtNamaPaket.setText(p.getNamaPaket());
                txtHargaPerKg.setText(String.valueOf((long) p.getHargaPerKg()));
                txtEstimasiHari.setText(String.valueOf(p.getEstimasiHari()));
            }
        } catch (SQLException ex) {
            showError("Gagal memuat detail paket: " + ex.getMessage());
        }
    }

    private void resetFormPaket() {
        selectedPaketId = -1;
        txtNamaPaket.setText("");
        txtHargaPerKg.setText("");
        txtEstimasiHari.setText("");
        tblPaket.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Perhatian", JOptionPane.ERROR_MESSAGE);
    }
}

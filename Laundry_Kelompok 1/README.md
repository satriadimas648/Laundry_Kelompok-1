# CleanWash Laundry - Proyek PBO (Java Swing + MVC + MySQL)

Aplikasi desktop manajemen laundry berbasis **Java Swing (Apache NetBeans / Maven)** dengan arsitektur **MVC (Model-View-Controller)** dan database relasional **MySQL**.

## Fitur Utama (Sesuai Kriteria Tugas PBO)
1. **Minimal 2 Entitas & Tabel Berelasi (Foreign Key)**:
   - `paket_laundry` (Master Paket Layanan)
   - `transaksi_laundry` (Transaksi Pelanggan, berelasi via `id_paket` -> `paket_laundry.id_paket`)
2. **Arsitektur MVC + OOP**:
   - `config/` : Koneksi JDBC MySQL + auto-inisialisasi database
   - `model/` : `BaseEntity` (Abstract / Inheritance), `PaketLaundry`, `TransaksiLaundry`, `PaketLaundryDAO`, `TransaksiLaundryDAO`
   - `controller/` : `PaketController`, `TransaksiController`
   - `view/` : `MainFrame` (Antarmuka Desktop Java Swing)
3. **CRUD Lengkap & Pencarian**:
   - Create, Read, Update, Delete untuk **Master Paket Laundry** dan **Transaksi Laundry**.
4. **Pengolahan Data / Nilai Tambah**:
   - Perhitungan otomatis **Subtotal** (`berat_kg * harga_per_kg`).
   - **Diskon Otomatis 10%** untuk cucian dengan berat `>= 5 kg`.
   - Perhitungan otomatis **Estimasi Tanggal Selesai** (`tanggal_masuk + estimasi_hari` paket).
   - **Dashboard Statistik Real-Time** di header (Total Order, Sedang Proses, Total Berat, Total Pendapatan).
5. **Data Berupa Gambar (Nilai Tambah)**:
   - Upload & Preview **Foto Cucian / Nota** (JPG/PNG), disimpan langsung ke database MySQL menggunakan tipe data `LONGBLOB`.

## Cara Menjalankan di Apache NetBeans
1. Ekstrak file `SistemLaundryPBO.zip`.
2. Jalankan **MySQL** (via XAMPP / MAMP / Laragon / MySQL Service).
3. *(Opsional)* Import file `database/db_laundry.sql` di phpMyAdmin. (Jika tidak di-import pun, aplikasi akan otomatis membuat database `db_laundry` dan tabelnya saat pertama kali dijalankan).
4. Jika MySQL Anda menggunakan password (bukan kosong), ubah `PASSWORD` pada file:
   `src/main/java/com/laundry/config/DatabaseConnection.java`
5. Buka **Apache NetBeans** -> **File** -> **Open Project** -> pilih folder `SistemLaundryPBO`.
6. Klik kanan pada project -> **Build with Dependencies** (untuk mengunduh `mysql-connector-j` otomatis lewat Maven).
7. Tekan **F6** atau klik tombol **Run Project**.

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private static final String STYLE_ERROR = "-fx-border-color: #dc2626;";

    private ManajemenKedai kedai;
    private Runnable onLogoutCallback;

    // Menyimpan indeks asli produk agar ListView tetap akurat saat difilter
    private final List<Integer> indeksTampil = new ArrayList<>();

    // ---------- Header & status bar ----------
    @FXML private Label lblJudul;
    @FXML private Label lblPetugas;
    @FXML private Label lblStatus;
    @FXML private Label lblStatistik;

    // ---------- Tab Produk ----------
    @FXML private ToggleGroup tgJenis;
    @FXML private RadioButton rbKopi;
    @FXML private RadioButton rbNonKopi;
    @FXML private RadioButton rbMakanan;

    @FXML private TextField tfNama;
    @FXML private Label lblErrorNama;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrorHarga;
    @FXML private TextField tfStok;
    @FXML private Label lblErrorStok;

    @FXML private Label lblAtr1;
    @FXML private ComboBox<String> cbAtr1;
    @FXML private Label lblErrorAtr1;
    @FXML private Label lblAtr2;
    @FXML private ComboBox<String> cbAtr2;
    @FXML private Label lblErrorAtr2;

    @FXML private CheckBox chkVerifikasi;
    @FXML private Label lblErrorVerifikasi;

    @FXML private TextField tfCari;
    @FXML private ListView<String> lvProduk;

    // ---------- Tab Pelanggan ----------
    @FXML private TextField tfIdPelanggan;
    @FXML private Label lblErrorIdPelanggan;
    @FXML private TextField tfNamaPelanggan;
    @FXML private Label lblErrorNamaPelanggan;
    @FXML private ListView<String> lvPelanggan;

    // Dipanggil otomatis oleh FXMLLoader setelah injeksi @FXML selesai
    @FXML
    public void initialize() {
        isiPilihanJenis();
    }

    // Disuntikkan dari KedaiKopiGUI setelah FXMLLoader.load() selesai
    public void initData(ManajemenKedai kedai, String petugas, Runnable onLogout) {
        this.kedai = kedai;
        this.onLogoutCallback = onLogout;
        lblPetugas.setText("Petugas: " + petugas);
        refreshSemuaTampilan();
    }

    // =====================================================================
    // TAB PRODUK: EVENT HANDLING
    // =====================================================================

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        isiPilihanJenis();
        bersihkanErrorProduk();
    }

    // 1. ActionEvent.getSource() untuk membedakan 2 tombol
    @FXML
    private void handleAksiProduk(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahProduk".equals(sumber.getId())) {
            prosesTambahProduk();
        } else if ("btnResetProduk".equals(sumber.getId())) {
            resetFormProduk();
            lblStatus.setText("Form produk dibersihkan.");
        }
    }

    // 2. KeyEvent.getCode() untuk tombol Enter
    @FXML
    private void handleKeyForm(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahProduk();
        }
    }

    // 3. KeyEvent pada live search
    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListProduk(tfCari.getText());
        lblStatus.setText("Filter aktif: \"" + tfCari.getText() + "\"");
    }

    // 4. MouseEvent: klik ganda (getClickCount) dan klik kanan (getButton)
    @FXML
    private void handleKlikDaftar(MouseEvent event) {
        ProdukKopi terpilih = getProdukTerpilih();
        if (terpilih == null) {
            return;
        }

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Produk",
                    terpilih.getNama(), detailLengkap(terpilih));
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatus.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f) - gunakan tombol di bawah untuk aksi.",
                    terpilih.getNama(), event.getX(), event.getY()));
        }
    }

    // =====================================================================
    // TAB PRODUK: VALIDASI + ERROR HANDLING
    // =====================================================================

    private void prosesTambahProduk() {
        bersihkanErrorProduk();
        boolean valid = true;

        String nama = tfNama.getText().trim();
        String teksHarga = tfHarga.getText().trim();
        String teksStok = tfStok.getText().trim();
        String atr1 = cbAtr1.getValue();
        String atr2 = cbAtr2.getValue();
        double harga = 0;
        int stok = 0;

        // Validasi 1: Presence + Length + Regex + Uniqueness (nama)
        if (nama.isEmpty()) {
            setError(tfNama, lblErrorNama, "Nama produk wajib diisi.");
            valid = false;
        } else if (nama.length() < 3) {
            setError(tfNama, lblErrorNama, "Nama minimal 3 karakter.");
            valid = false;
        } else if (!nama.matches("[\\p{L}0-9 .'-]+")) {
            setError(tfNama, lblErrorNama, "Nama hanya boleh huruf, angka, spasi, titik, apostrof, atau strip.");
            valid = false;
        } else if (namaSudahAda(nama)) {
            setError(tfNama, lblErrorNama, "Produk \"" + nama + "\" sudah ada (duplikasi ditolak).");
            valid = false;
        }

        // Validasi 2: Presence + Tipe data + Rentang (harga)
        if (teksHarga.isEmpty()) {
            setError(tfHarga, lblErrorHarga, "Harga wajib diisi.");
            valid = false;
        } else {
            try {
                harga = Double.parseDouble(teksHarga);
                if (harga < 1000 || harga > 1_000_000) {
                    setError(tfHarga, lblErrorHarga, "Harga harus antara Rp1.000 dan Rp1.000.000.");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                setError(tfHarga, lblErrorHarga, "Harga hanya boleh berisi angka.");
                valid = false;
            }
        }

        // Validasi 3: Presence + Tipe data + Rentang (stok)
        if (teksStok.isEmpty()) {
            setError(tfStok, lblErrorStok, "Stok wajib diisi.");
            valid = false;
        } else {
            try {
                stok = Integer.parseInt(teksStok);
                if (stok < 0 || stok > 1000) {
                    setError(tfStok, lblErrorStok, "Stok harus antara 0 dan 1000.");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                setError(tfStok, lblErrorStok, "Stok harus berupa angka bulat.");
                valid = false;
            }
        }

        // Validasi 4: Null check pada ComboBox
        if (atr1 == null) {
            setError(cbAtr1, lblErrorAtr1, "Silakan pilih salah satu opsi.");
            valid = false;
        }
        if (atr2 == null) {
            setError(cbAtr2, lblErrorAtr2, "Silakan pilih salah satu opsi.");
            valid = false;
        }

        // Validasi 5: CheckBox verifikasi
        if (!chkVerifikasi.isSelected()) {
            lblErrorVerifikasi.setText("Centang dulu untuk memastikan data sudah benar.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Produk Belum Lengkap",
                    "Periksa kembali kolom yang ditandai merah sebelum menyimpan.");
            return;
        }

        // Error handling berlapis saat membuat objek
        try {
            ProdukKopi baru;
            if (rbKopi.isSelected()) {
                baru = new Kopi(nama, harga, stok, atr1, atr2);
            } else if (rbNonKopi.isSelected()) {
                baru = new NonKopi(nama, harga, stok, atr1, atr2);
            } else {
                baru = new Makanan(nama, harga, stok, atr1, atr2);
            }

            kedai.tambahProduk(baru);
            resetFormProduk();
            refreshSemuaTampilan();

            lblStatus.setText("Produk \"" + nama + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Produk \"" + nama + "\" berhasil ditambahkan ke daftar.");

        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Gagal menambahkan produk", e.getMessage());
            e.printStackTrace();
        }
    }

    // =====================================================================
    // TAB PRODUK: ALERT & DIALOG
    // =====================================================================

    // TextInputDialog + Custom Exception (ProdukTidakDitemukanException)
    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Produk", "Pencarian Nama Tepat",
                "Masukkan nama lengkap produk:", "");

        hasil.ifPresent(namaCari -> {
            try {
                ProdukKopi ditemukan = kedai.cariProduk(namaCari);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Produk Ditemukan",
                        ditemukan.getNama(), detailLengkap(ditemukan));
            } catch (ProdukTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan",
                        "Custom Exception Tertangkap", e.getMessage());
            }
        });
    }

    // ChoiceDialog<Integer> + pengecekan interface DapatDinilai
    @FXML
    private void handleBeriRating(ActionEvent event) {
        ProdukKopi terpilih = getProdukTerpilih();
        if (terpilih == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan",
                    "Pilih satu produk dari daftar terlebih dahulu.");
            return;
        }
        if (!(terpilih instanceof DapatDinilai)) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Didukung",
                    "Produk \"" + terpilih.getNama() + "\" tidak dapat diberi rating.");
            return;
        }

        List<Integer> bintang = List.of(1, 2, 3, 4, 5);
        Optional<Integer> hasil = DialogHelper.tampilkanPilihan(
                "Beri Rating", "Ulasan untuk: " + terpilih.getNama(),
                "Pilih jumlah bintang (1 - 5):", 5, bintang);

        hasil.ifPresent(nilai -> {
            ((DapatDinilai) terpilih).beriRating();
            lblStatus.setText("Rating " + nilai + "/5 diberikan untuk \"" + terpilih.getNama() + "\".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Rating Tersimpan",
                    "Terima kasih! Rating " + nilai + "/5 untuk \"" + terpilih.getNama() + "\".");
        });
    }

    // Alert CONFIRMATION untuk memesan (mengurangi stok)
    @FXML
    private void handlePesan(ActionEvent event) {
        ProdukKopi terpilih = getProdukTerpilih();
        if (terpilih == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan",
                    "Pilih satu produk dari daftar terlebih dahulu.");
            return;
        }
        if (terpilih.getStok() <= 0) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Stok Habis",
                    "Stok \"" + terpilih.getNama() + "\" sudah habis.");
            return;
        }

        boolean setuju = DialogHelper.tampilkanKonfirmasi("Konfirmasi Pesanan",
                "Pesan: " + terpilih.getNama(),
                "Pesan 1 item? Stok saat ini: " + terpilih.getStok());

        if (setuju) {
            terpilih.setStok(terpilih.getStok() - 1);
            if (terpilih instanceof DapatDipesan) {
                ((DapatDipesan) terpilih).prosesPesanan();
            }
            refreshSemuaTampilan();
            lblStatus.setText("Pesanan \"" + terpilih.getNama() + "\" diproses. Sisa stok: " + terpilih.getStok());
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pesanan Diproses",
                    "Sisa stok: " + terpilih.getStok());
        }
    }

    // Alert CONFIRMATION untuk hapus data
    @FXML
    private void handleHapusProduk(ActionEvent event) {
        int idxList = lvProduk.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih produk yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        ProdukKopi target = kedai.getProduk(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi("Konfirmasi Penghapusan",
                "Hapus Produk: " + target.getNama(),
                "Apakah Anda yakin ingin menghapus produk ini secara permanen?");

        if (setuju) {
            try {
                kedai.hapusProduk(idxAsli);
                refreshSemuaTampilan();
                lblStatus.setText("Produk \"" + target.getNama() + "\" telah dihapus.");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus",
                        "Produk berhasil dihapus.");
            } catch (IndexOutOfBoundsException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menghapus", e.getMessage());
            }
        }
    }

    // =====================================================================
    // TAB PELANGGAN: VALIDASI (Regex, Length, Uniqueness)
    // =====================================================================

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetPelanggan".equals(sumber.getId())) {
            resetFormPelanggan();
            return;
        }

        bersihkanErrorPelanggan();
        boolean valid = true;

        String id = tfIdPelanggan.getText().trim().toUpperCase();
        String nama = tfNamaPelanggan.getText().trim();

        if (id.isEmpty()) {
            setError(tfIdPelanggan, lblErrorIdPelanggan, "ID pelanggan wajib diisi.");
            valid = false;
        } else if (!id.matches("PLG\\d{3}")) {
            setError(tfIdPelanggan, lblErrorIdPelanggan, "Format ID harus PLG diikuti 3 angka (contoh: PLG001).");
            valid = false;
        } else if (kedai.cariPelanggan(id) != null) {
            setError(tfIdPelanggan, lblErrorIdPelanggan, "ID " + id + " sudah terdaftar (duplikasi ditolak).");
            valid = false;
        }

        if (nama.isEmpty()) {
            setError(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama wajib diisi.");
            valid = false;
        } else if (nama.length() < 3) {
            setError(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama minimal 3 karakter.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Pelanggan Gagal",
                    "Periksa kembali kolom ID dan Nama.");
            return;
        }

        kedai.tambahPelanggan(new Pelanggan(id, nama));
        resetFormPelanggan();
        refreshSemuaTampilan();
        lblStatus.setText("Pelanggan baru terdaftar: " + nama + " (" + id + ")");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                "Pelanggan " + nama + " berhasil didaftarkan.");
    }

    // =====================================================================
    // TOOLBAR: SIMPAN & LOGOUT
    // =====================================================================

    @FXML
    private void handleSimpan() {
        kedai.simpanData(KedaiKopiApp.FILE_DATA);
        lblStatus.setText("Data berhasil disimpan ke " + KedaiKopiApp.FILE_DATA);
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                "Seluruh data produk dan pelanggan telah disimpan ke " + KedaiKopiApp.FILE_DATA + ".");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi("Konfirmasi Logout",
                "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            kedai.simpanData(KedaiKopiApp.FILE_DATA);
            onLogoutCallback.run();
        }
    }

    // =====================================================================
    // HELPER INTERNAL
    // =====================================================================

    private void isiPilihanJenis() {
        if (rbKopi.isSelected()) {
            setPilihan("Ukuran:", List.of("Small", "Medium", "Large"),
                    "Jenis Biji:", List.of("Arabika", "Robusta", "Liberika"));
        } else if (rbNonKopi.isSelected()) {
            setPilihan("Jenis Minuman:", List.of("Teh", "Coklat", "Susu", "Jus"),
                    "Level Manis:", List.of("Normal", "Less Sugar", "No Sugar"));
        } else {
            setPilihan("Jenis Makanan:", List.of("Snack", "Roti", "Makanan Berat"),
                    "Ukuran Porsi:", List.of("Kecil", "Sedang", "Besar"));
        }
    }

    private void setPilihan(String label1, List<String> opsi1, String label2, List<String> opsi2) {
        lblAtr1.setText(label1);
        cbAtr1.getItems().setAll(opsi1);
        cbAtr1.setValue(null);
        lblAtr2.setText(label2);
        cbAtr2.getItems().setAll(opsi2);
        cbAtr2.setValue(null);
    }

    private ProdukKopi getProdukTerpilih() {
        int idxList = lvProduk.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            return null;
        }
        return kedai.getProduk(indeksTampil.get(idxList));
    }

    private boolean namaSudahAda(String nama) {
        for (ProdukKopi p : kedai.getDaftarProduk()) {
            if (p.getNama().equalsIgnoreCase(nama)) {
                return true;
            }
        }
        return false;
    }

    private String jenisProduk(ProdukKopi p) {
        if (p instanceof Kopi) {
            return "KOPI";
        } else if (p instanceof NonKopi) {
            return "NON-KOPI";
        }
        return "MAKANAN";
    }

    private String infoTeks(ProdukKopi p) {
        return String.format("[%s] %s - Rp%,.0f - stok %d",
                jenisProduk(p), p.getNama(), p.getHarga(), p.getStok());
    }

    private String detailLengkap(ProdukKopi p) {
        String dasar = "Jenis  : " + jenisProduk(p)
                + "\nNama   : " + p.getNama()
                + "\nHarga  : " + String.format("Rp%,.0f", p.getHarga())
                + "\nStok   : " + p.getStok();

        if (p instanceof Kopi) {
            Kopi k = (Kopi) p;
            return dasar + "\nUkuran : " + k.getUkuran() + "\nBiji   : " + k.getJenisBiji();
        } else if (p instanceof NonKopi) {
            NonKopi n = (NonKopi) p;
            return dasar + "\nMinuman: " + n.getJenisMinuman() + "\nManis  : " + n.getLevelManis();
        } else if (p instanceof Makanan) {
            Makanan m = (Makanan) p;
            return dasar + "\nMakanan: " + m.getJenisMakanan() + "\nPorsi  : " + m.getUkuranPorsi();
        }
        return dasar;
    }

    private void muatListProduk(String filter) {
        lvProduk.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        ArrayList<ProdukKopi> semua = kedai.getDaftarProduk();

        for (int i = 0; i < semua.size(); i++) {
            ProdukKopi p = semua.get(i);
            if (kunci.isEmpty() || p.getNama().toLowerCase().contains(kunci)) {
                lvProduk.getItems().add((indeksTampil.size() + 1) + ". " + infoTeks(p));
                indeksTampil.add(i);
            }
        }
    }

    private void refreshSemuaTampilan() {
        muatListProduk(tfCari.getText());

        lvPelanggan.getItems().clear();
        for (Pelanggan p : kedai.getDaftarPelanggan()) {
            lvPelanggan.getItems().add(p.getIdPelanggan() + " - " + p.getNama());
        }

        lblStatistik.setText("Produk: " + kedai.getJumlahProduk()
                + " | Pelanggan: " + kedai.getDaftarPelanggan().size());
    }

    private void setError(Control field, Label labelError, String pesan) {
        field.setStyle(STYLE_ERROR);
        labelError.setText(pesan);
    }

    private void bersihkanErrorProduk() {
        tfNama.setStyle("");
        tfHarga.setStyle("");
        tfStok.setStyle("");
        cbAtr1.setStyle("");
        cbAtr2.setStyle("");
        lblErrorNama.setText("");
        lblErrorHarga.setText("");
        lblErrorStok.setText("");
        lblErrorAtr1.setText("");
        lblErrorAtr2.setText("");
        lblErrorVerifikasi.setText("");
    }

    private void resetFormProduk() {
        tfNama.clear();
        tfHarga.clear();
        tfStok.clear();
        cbAtr1.setValue(null);
        cbAtr2.setValue(null);
        chkVerifikasi.setSelected(false);
        bersihkanErrorProduk();
    }

    private void bersihkanErrorPelanggan() {
        tfIdPelanggan.setStyle("");
        tfNamaPelanggan.setStyle("");
        lblErrorIdPelanggan.setText("");
        lblErrorNamaPelanggan.setText("");
    }

    private void resetFormPelanggan() {
        tfIdPelanggan.clear();
        tfNamaPelanggan.clear();
        bersihkanErrorPelanggan();
    }
}


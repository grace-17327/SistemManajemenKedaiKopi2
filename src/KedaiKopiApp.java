
import java.io.File;
import java.util.ArrayList;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class KedaiKopiApp extends Application {

    public static final String FILE_DATA = "kedai.dat";

    private static final String COKLAT =
            "-fx-background-color: #6f4e37; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String COKLAT_HOVER =
            "-fx-background-color: #4b3425; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String JUDUL =
            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #4b3425;";

    private final ManajemenKedai kedai = new ManajemenKedai();
    private final TransaksiKedai transaksi = new TransaksiKedai();

    private Stage stage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private TextArea areaProduk;
    private TextField fieldCari;
    private Label labelStatus;
    private Label labelStatistik;
    private ComboBox<String> comboPelanggan;
    private ComboBox<String> comboProduk;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        siapkanData();

        sceneDashboard = buatSceneDashboard();
        sceneLogin = buatSceneLogin();
        perbaruiTampilan();

        tampilkanLogin();

        stage.setOnCloseRequest(e -> kedai.simpanData(FILE_DATA));
        stage.show();
        stage.centerOnScreen();
    }

    private void tampilkanLogin() {
        stage.setTitle("Kedai Kopi - Login");
        stage.setScene(sceneLogin);
        stage.setMinWidth(420);
        stage.setMinHeight(340);
        stage.setWidth(440);
        stage.setHeight(360);
        stage.centerOnScreen();
    }

    private void tampilkanDashboard() {
        stage.setTitle("Kedai Kopi - Dashboard");
        stage.setScene(sceneDashboard);
        stage.setMinWidth(900);
        stage.setMinHeight(620);
        stage.setWidth(960);
        stage.setHeight(660);
        stage.centerOnScreen();
    }

    // ================= INTEGRASI DATA =================

    private void siapkanData() {
        if (new File(FILE_DATA).exists()) {
            kedai.muatData(FILE_DATA);
        }

        if (kedai.getJumlahProduk() == 0) {
            kedai.tambahProduk(new Kopi("Kopi Latte", 25000, 10, "Large", "Arabica"));
            kedai.tambahProduk(new Kopi("Americano", 20000, 15, "Medium", "Robusta"));
            kedai.tambahProduk(new NonKopi("Matcha Latte", 22000, 8, "Latte", "Sedang"));
            kedai.tambahProduk(new NonKopi("Chocolate", 18000, 12, "Cokelat", "Manis"));
            kedai.tambahProduk(new Makanan("Croissant", 18000, 7, "Pastry", "Sedang"));
        }

        if (daftarPelanggan().isEmpty()) {
            kedai.tambahPelanggan(new Pelanggan("PL001", "Andi"));
            kedai.tambahPelanggan(new Pelanggan("PL002", "Siti"));
            kedai.tambahPelanggan(new Pelanggan("PL003", "Budi"));
        }
    }

    // Mengambil pelanggan PL001 sampai PL999
    private ArrayList<Pelanggan> daftarPelanggan() {
        ArrayList<Pelanggan> daftar = new ArrayList<>();

        for (int i = 1; i <= 999; i++) {
            Pelanggan p = kedai.cariPelanggan(
                    String.format("PL%03d", i)
            );

            if (p != null) {
                daftar.add(p);
            }
        }

        return daftar;
    }

    // Teks satu baris untuk setiap produk
    private String infoTeks(ProdukKopi p) {
        String jenis = p instanceof Kopi ? "Kopi"
                : p instanceof NonKopi ? "Non Kopi" : "Makanan";

        return String.format("[%s] %s | Rp%.0f | Stok: %d",
                jenis, p.getNama(), p.getHarga(), p.getStok());
    }

    // ================= SCENE 1: LOGIN =================

    private Scene buatSceneLogin() {
        Label judul = new Label("SISTEM MANAJEMEN KEDAI KOPI");
        judul.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #4b3425;");

        TextField fieldUser = new TextField();
        fieldUser.setPromptText("admin");

        PasswordField fieldPassword = new PasswordField();
        fieldPassword.setPromptText("1234");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);

        form.add(new Label("Username:"), 0, 0);
        form.add(fieldUser, 1, 0);
        form.add(new Label("Password:"), 0, 1);
        form.add(fieldPassword, 1, 1);

        Button tombolMasuk = new Button("Masuk");
        tombolMasuk.setStyle(COKLAT);

        Button tombolReset = new Button("Reset");

        HBox barisTombol = new HBox(10, tombolMasuk, tombolReset);
        barisTombol.setAlignment(Pos.CENTER);

        Label info = new Label("Enter untuk masuk, ESC untuk mengosongkan form.");

        VBox root = new VBox(15, judul, form, barisTombol, info);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #f7f1ea;");

        Scene scene = new Scene(root, 420, 320);

        Runnable login = () -> {
            if (fieldUser.getText().trim().equals("admin")
                    && fieldPassword.getText().equals("1234")) {

                fieldUser.clear();
                fieldPassword.clear();

                info.setText("Enter untuk masuk, ESC untuk mengosongkan form.");
                labelStatus.setText("Login berhasil. Selamat datang, admin.");

                tampilkanDashboard();

            } else {
                info.setText("Login gagal! Gunakan admin / 1234.");
            }
        };

        tombolMasuk.setOnAction(e -> login.run());
        fieldPassword.setOnAction(e -> login.run());

        tombolReset.setOnAction(e -> {
            fieldUser.clear();
            fieldPassword.clear();
            info.setText("Form dikosongkan.");
        });

        tombolMasuk.setOnMouseEntered(e -> tombolMasuk.setStyle(COKLAT_HOVER));
        tombolMasuk.setOnMouseExited(e -> tombolMasuk.setStyle(COKLAT));

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                fieldUser.clear();
                fieldPassword.clear();
                info.setText("ESC ditekan: form dikosongkan.");
            }
        });

        return scene;
    }

    // ================= SCENE 2: DASHBOARD =================

    private Scene buatSceneDashboard() {
        BorderPane root = new BorderPane();

        // TOP
        Label judul = new Label("DASHBOARD KEDAI KOPI");
        judul.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spasi = new Region();
        HBox.setHgrow(spasi, Priority.ALWAYS);

        Button tombolLogout = new Button("Logout");

        HBox navbar = new HBox(10, judul, spasi, tombolLogout);
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setPadding(new Insets(12, 15, 12, 15));
        navbar.setStyle("-fx-background-color: #4b3425;");

        root.setTop(navbar);

        // LEFT: TRANSAKSI
        Label judulTransaksi = new Label("Transaksi");
        judulTransaksi.setStyle(JUDUL);

        comboPelanggan = new ComboBox<>();
        comboPelanggan.setPromptText("Pilih pelanggan");
        comboPelanggan.setMaxWidth(Double.MAX_VALUE);

        comboProduk = new ComboBox<>();
        comboProduk.setPromptText("Pilih produk");
        comboProduk.setMaxWidth(Double.MAX_VALUE);

        Button tombolPesan = new Button("Proses Pesanan");
        tombolPesan.setMaxWidth(Double.MAX_VALUE);

        Button tombolSimpan = new Button("Simpan Data");
        tombolSimpan.setMaxWidth(Double.MAX_VALUE);

        labelStatistik = new Label();

        VBox sidebar = new VBox(10,
                judulTransaksi,
                comboPelanggan,
                comboProduk,
                tombolPesan,
                tombolSimpan,
                labelStatistik
        );

        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(230);
        sidebar.setStyle("-fx-background-color: #efe5da;");

        root.setLeft(sidebar);

        // CENTER: FORM TAMBAH PRODUK
        Label judulForm = new Label("Tambah Produk");
        judulForm.setStyle(JUDUL);

        ComboBox<String> comboJenis = new ComboBox<>();
        comboJenis.getItems().addAll("Kopi", "Non Kopi", "Makanan");
        comboJenis.setValue("Kopi");

        TextField fieldNama = new TextField();
        TextField fieldHarga = new TextField();
        TextField fieldStok = new TextField();
        TextField fieldDetail1 = new TextField();
        TextField fieldDetail2 = new TextField();

        Label labelDetail1 = new Label("Ukuran:");
        Label labelDetail2 = new Label("Jenis Biji:");

        Button tombolTambah = new Button("Tambah Produk");
        tombolTambah.setStyle(COKLAT);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);

        form.add(new Label("Jenis:"), 0, 0);
        form.add(comboJenis, 1, 0);
        form.add(new Label("Nama:"), 2, 0);
        form.add(fieldNama, 3, 0);

        form.add(new Label("Harga:"), 0, 1);
        form.add(fieldHarga, 1, 1);
        form.add(new Label("Stok:"), 2, 1);
        form.add(fieldStok, 3, 1);

        form.add(labelDetail1, 0, 2);
        form.add(fieldDetail1, 1, 2);
        form.add(labelDetail2, 2, 2);
        form.add(fieldDetail2, 3, 2);

        form.add(tombolTambah, 1, 3);

        fieldCari = new TextField();
        fieldCari.setPromptText("Ketik nama produk...");
        HBox.setHgrow(fieldCari, Priority.ALWAYS);

        HBox barisCari = new HBox(10, new Label("Cari:"), fieldCari);
        barisCari.setAlignment(Pos.CENTER_LEFT);

        areaProduk = new TextArea();
        areaProduk.setEditable(false);
        areaProduk.setStyle("-fx-font-family: 'Monospaced';");
        VBox.setVgrow(areaProduk, Priority.ALWAYS);

        VBox tengah = new VBox(10,
                judulForm,
                form,
                barisCari,
                areaProduk
        );

        tengah.setPadding(new Insets(15));
        root.setCenter(tengah);

        // BOTTOM
        labelStatus = new Label("Siap digunakan.");

        HBox statusBar = new HBox(labelStatus);
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #e5d8c9;");

        root.setBottom(statusBar);

        // EVENT COMBO JENIS
        comboJenis.setOnAction(e -> {
            String jenis = comboJenis.getValue();

            if (jenis.equals("Kopi")) {
                labelDetail1.setText("Ukuran:");
                labelDetail2.setText("Jenis Biji:");
            } else if (jenis.equals("Non Kopi")) {
                labelDetail1.setText("Jenis Minuman:");
                labelDetail2.setText("Level Manis:");
            } else {
                labelDetail1.setText("Jenis Makanan:");
                labelDetail2.setText("Ukuran Porsi:");
            }
        });

        // EVENT TAMBAH PRODUK
        tombolTambah.setOnAction(e -> {
            try {
                String nama = fieldNama.getText().trim();
                String detail1 = fieldDetail1.getText().trim();
                String detail2 = fieldDetail2.getText().trim();

                ProdukKopi.validasiProduk(nama);

                double harga = Double.parseDouble(fieldHarga.getText().trim());
                int stok = Integer.parseInt(fieldStok.getText().trim());

                if (!(harga > 0) || stok < 0
                        || detail1.isEmpty() || detail2.isEmpty()) {
                    labelStatus.setText(
                            "Gagal: lengkapi form, harga > 0, stok tidak negatif."
                    );
                    return;
                }

                if (comboJenis.getValue().equals("Kopi")) {
                    kedai.tambahProduk(
                            new Kopi(nama, harga, stok, detail1, detail2)
                    );
                } else if (comboJenis.getValue().equals("Non Kopi")) {
                    kedai.tambahProduk(
                            new NonKopi(nama, harga, stok, detail1, detail2)
                    );
                } else {
                    kedai.tambahProduk(
                            new Makanan(nama, harga, stok, detail1, detail2)
                    );
                }

                fieldNama.clear();
                fieldHarga.clear();
                fieldStok.clear();
                fieldDetail1.clear();
                fieldDetail2.clear();
                fieldCari.clear();

                perbaruiTampilan();

                labelStatus.setText(
                        "Produk " + nama + " berhasil ditambahkan."
                );

            } catch (NumberFormatException ex) {
                labelStatus.setText("Error: harga dan stok harus berupa angka.");
            } catch (ProdukTidakDitemukanException ex) {
                labelStatus.setText("Error: " + ex.getMessage());
            }
        });

        // EVENT PROSES PESANAN
        tombolPesan.setOnAction(e -> {
            String pilihan = comboPelanggan.getValue();
            int index = comboProduk.getSelectionModel().getSelectedIndex();

            if (pilihan == null || index < 0) {
                labelStatus.setText(
                        "Pilih pelanggan dan produk terlebih dahulu."
                );
                return;
            }

            Pelanggan pembeli = kedai.cariPelanggan(
                    pilihan.split(" - ")[0]
            );

            ProdukKopi produk = kedai.getProduk(index);

            if (produk.getStok() <= 0) {
                labelStatus.setText("Stok " + produk.getNama() + " habis.");
                return;
            }

            transaksi.prosesTransaksi(pembeli, produk);
            produk.setStok(produk.getStok() - 1);

            Main.catatLog(
                    "Transaksi diproses oleh " + pembeli.getNama()
                    + " untuk produk " + produk.getNama()
            );

            fieldCari.clear();
            perbaruiTampilan();

            labelStatus.setText(
                    "Pesanan " + produk.getNama() + " untuk "
                    + pembeli.getNama() + " berhasil."
            );
        });

        // EVENT SIMPAN DATA
        tombolSimpan.setOnAction(e -> {
            kedai.simpanData(FILE_DATA);
            labelStatus.setText("Data disimpan ke " + FILE_DATA);
        });

        // EVENT LOGOUT
        tombolLogout.setOnAction(e -> {
            kedai.simpanData(FILE_DATA);
            tampilkanLogin();
        });

        // EVENT PENCARIAN
        fieldCari.setOnKeyReleased(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                fieldCari.clear();
            }

            tampilkanProduk(fieldCari.getText());
            labelStatus.setText("Pencarian: " + fieldCari.getText());
        });

        // EVENT HOVER TOMBOL TAMBAH
        tombolTambah.setOnMouseEntered(e -> {
            tombolTambah.setStyle(COKLAT_HOVER);
            labelStatus.setText("Klik untuk menambahkan produk baru.");
        });

        tombolTambah.setOnMouseExited(e -> tombolTambah.setStyle(COKLAT));

        // EVENT KLIK GANDA
        areaProduk.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                fieldCari.clear();
                perbaruiTampilan();
                labelStatus.setText(
                        "Klik ganda: daftar produk disegarkan."
                );
            }
        });

        return new Scene(root, 940, 620);
    }

    // ================= TAMPILAN DATA =================

    private void tampilkanProduk(String kataKunci) {
        StringBuilder teks = new StringBuilder();
        int nomor = 1;

        for (ProdukKopi produk : kedai.getDaftarProduk()) {
            if (produk.getNama().toLowerCase()
                    .contains(kataKunci.trim().toLowerCase())) {

                teks.append(nomor++)
                        .append(". ")
                        .append(infoTeks(produk))
                        .append("\n");
            }
        }

        areaProduk.setText(
                teks.length() == 0
                ? "Produk tidak ditemukan."
                : teks.toString()
        );
    }

    private void perbaruiTampilan() {
        tampilkanProduk(fieldCari.getText());

        comboProduk.getItems().clear();

        for (ProdukKopi produk : kedai.getDaftarProduk()) {
            comboProduk.getItems().add(produk.getNama());
        }

        comboPelanggan.getItems().clear();

        for (Pelanggan p : daftarPelanggan()) {
            comboPelanggan.getItems().add(
                    p.getIdPelanggan() + " - " + p.getNama()
            );
        }

        labelStatistik.setText(
                "Total produk: " + kedai.getJumlahProduk()
                + "\nTotal pelanggan: " + daftarPelanggan().size()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}

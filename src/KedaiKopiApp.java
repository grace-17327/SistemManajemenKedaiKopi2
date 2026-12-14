
import sistemmanajemenkedaikopi2.model.ManajemenKedai;
import sistemmanajemenkedaikopi2.model.Pelanggan;
import sistemmanajemenkedaikopi2.model.Kopi;
import sistemmanajemenkedaikopi2.model.NonKopi;
import sistemmanajemenkedaikopi2.model.Makanan;
import sistemmanajemenkedaikopi2.controller.DashboardController;

import java.io.File;
import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class KedaiKopiApp extends Application {

    public static final String FILE_DATA = "kedai_mvc.dat";

    private final ManajemenKedai kedai = new ManajemenKedai();

    private Stage stage;
    private Scene sceneLogin;

    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;

        siapkanData();

        sceneLogin = buatSceneLogin();

        tampilkanLogin();

        stage.setOnCloseRequest(event -> {
            try {
                kedai.simpanData(FILE_DATA);
            } catch (IOException e) {
                tampilkanError("Gagal menyimpan data", e);
            }
        });

        stage.show();
        stage.centerOnScreen();
    }

    // =====================================
    // PERSIAPAN DATA
    // =====================================

    private void siapkanData() {

        if (new File(FILE_DATA).exists()) {
            try {
                kedai.muatData(FILE_DATA);
            } catch (IOException | ClassNotFoundException e) {
                tampilkanError("Gagal memuat data lama", e);
            }
        }

        if (kedai.getJumlahProduk() == 0) {

            kedai.tambahProduk(
                new Kopi("Kopi Latte", 25000, 10, "Large", "Arabica")
            );

            kedai.tambahProduk(
                new Kopi("Americano", 20000, 15, "Medium", "Robusta")
            );

            kedai.tambahProduk(
                new NonKopi("Matcha Latte", 22000, 8, "Latte", "Sedang")
            );

            kedai.tambahProduk(
                new NonKopi("Chocolate", 18000, 12, "Cokelat", "Manis")
            );

            kedai.tambahProduk(
                new Makanan("Croissant", 18000, 7, "Pastry", "Sedang")
            );
        }

        if (kedai.getDaftarPelanggan().isEmpty()) {

            kedai.tambahPelanggan(
                new Pelanggan("PLG001", "Andi")
            );

            kedai.tambahPelanggan(
                new Pelanggan("PLG002", "Siti")
            );

            kedai.tambahPelanggan(
                new Pelanggan("PLG003", "Budi")
            );
        }
    }

    // =====================================
    // HALAMAN LOGIN
    // =====================================

    private Scene buatSceneLogin() {

        Label judul = new Label("SISTEM MANAJEMEN KEDAI KOPI");

        judul.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #4b3425;"
        );

        Label labelUser = new Label("Username:");

        TextField fieldUser = new TextField();
        fieldUser.setPromptText("Masukkan username");

        Label labelPassword = new Label("Password:");

        PasswordField fieldPassword = new PasswordField();
        fieldPassword.setPromptText("Masukkan password");

        GridPane form = new GridPane();

        form.setHgap(10);
        form.setVgap(12);
        form.setAlignment(Pos.CENTER);

        form.add(labelUser, 0, 0);
        form.add(fieldUser, 1, 0);

        form.add(labelPassword, 0, 1);
        form.add(fieldPassword, 1, 1);

        Button tombolMasuk = new Button("Masuk");
        Button tombolReset = new Button("Reset");

        tombolMasuk.setStyle(
            "-fx-background-color: #6f4e37;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;"
        );

        HBox tombol = new HBox(10, tombolMasuk, tombolReset);
        tombol.setAlignment(Pos.CENTER);

        Label info = new Label(
            "Silakan login menggunakan akun admin."
        );

        VBox root = new VBox(
            18,
            judul,
            form,
            tombol,
            info
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        root.setStyle("-fx-background-color: #f7f1ea;");

        Scene scene = new Scene(root, 440, 360);

        // Proses login
        Runnable prosesLogin = () -> {

            String username = fieldUser.getText().trim();
            String password = fieldPassword.getText();

            if (username.equals("admin") && password.equals("1234")) {

                fieldUser.clear();
                fieldPassword.clear();

                tampilkanDashboard();

            } else {

                info.setText("Login gagal! Gunakan admin / 1234.");
            }
        };

        tombolMasuk.setOnAction(event -> prosesLogin.run());

        fieldPassword.setOnAction(event -> prosesLogin.run());

        tombolReset.setOnAction(event -> {
            fieldUser.clear();
            fieldPassword.clear();
            info.setText("Form berhasil dikosongkan.");
        });

        return scene;
    }

    // =====================================
    // MEMUAT DASHBOARD DENGAN FXML
    // =====================================

    private void tampilkanDashboard() {

        try {

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                    "/sistemmanajemenkedaikopi2/view/DashboardView.fxml"
                )
            );

            Parent root = loader.load();

            DashboardController controller = loader.getController();

            controller.initData(
                kedai,
                "Admin",
                this::tampilkanLogin
            );

            Scene sceneDashboard = new Scene(root);

            stage.setTitle("Kedai Kopi - Dashboard");
            stage.setScene(sceneDashboard);

            stage.setMinWidth(900);
            stage.setMinHeight(620);

            stage.setWidth(960);
            stage.setHeight(660);

            stage.centerOnScreen();

        } catch (IOException | RuntimeException e) {

            tampilkanError("Gagal membuka DashboardView.fxml", e);
        }
    }

    // =====================================
    // KEMBALI KE LOGIN
    // =====================================

    private void tampilkanLogin() {

        stage.setTitle("Kedai Kopi - Login");

        stage.setScene(sceneLogin);

        stage.setMinWidth(420);
        stage.setMinHeight(340);

        stage.setWidth(440);
        stage.setHeight(360);

        stage.centerOnScreen();
    }

    // =====================================
    // MENAMPILKAN ERROR
    // =====================================

    private void tampilkanError(String judul, Exception e) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Kesalahan Aplikasi");
        alert.setHeaderText(judul);
        alert.setContentText(e.getMessage());

        alert.showAndWait();

        e.printStackTrace();
    }

    // =====================================
    // MAIN
    // =====================================

    public static void main(String[] args) {
        launch(args);
    }
}

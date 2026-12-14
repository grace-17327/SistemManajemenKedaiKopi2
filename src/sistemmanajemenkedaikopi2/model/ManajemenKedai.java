
package sistemmanajemenkedaikopi2.model;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class ManajemenKedai implements Serializable {

    private static final long serialVersionUID = 1L;

    private FasilitasKedai fasilitas;
    private ArrayList<ProdukKopi> daftarProduk;
    private HashMap<String, Pelanggan> dataPelanggan;

    public ManajemenKedai() {
        fasilitas = new FasilitasKedai("Ruang Kedai Kopi", 30);
        daftarProduk = new ArrayList<>();
        dataPelanggan = new HashMap<>();
    }

    /**
     * Menampilkan informasi fasilitas kedai.
     */
    public void tampilkanFasilitas() {
        System.out.println("\n=== FASILITAS KEDAI ===");
        fasilitas.tampilkanInfo();
    }

    /**
     * Menambahkan produk ke daftar.
     *
     * @param produk produk yang akan ditambahkan
     * @throws IllegalArgumentException jika produk null
     */
    public void tambahProduk(ProdukKopi produk) {
        if (produk == null) {
            throw new IllegalArgumentException(
                "Produk tidak boleh kosong."
            );
        }

        daftarProduk.add(produk);
    }

    /**
     * Menghapus produk berdasarkan indeks.
     *
     * @param index indeks produk
     * @throws IndexOutOfBoundsException jika indeks tidak valid
     */
    public void hapusProduk(int index) {
        if (index < 0 || index >= daftarProduk.size()) {
            throw new IndexOutOfBoundsException(
                "Index produk tidak valid."
            );
        }

        ProdukKopi produk = daftarProduk.remove(index);

        System.out.println(
            "Produk berhasil dihapus: " + produk.getNama()
        );
    }

    /**
     * Menampilkan seluruh produk.
     */
    public void tampilkanProduk() {
        System.out.println("\n=== DAFTAR PRODUK ===");

        for (ProdukKopi produk : daftarProduk) {
            produk.tampilkanInfo();
        }

        System.out.println("Total produk: " + daftarProduk.size());
    }

    /**
     * Mengambil daftar produk yang tidak dapat dimodifikasi langsung.
     *
     * @return daftar produk yang bersifat unmodifiable
     */
    public List<ProdukKopi> getDaftarProduk() {
        return Collections.unmodifiableList(daftarProduk);
    }

    /**
     * Mengambil produk berdasarkan indeks.
     *
     * @param index indeks produk
     * @return produk atau null jika indeks tidak valid
     */
    public ProdukKopi getProduk(int index) {
        if (index >= 0 && index < daftarProduk.size()) {
            return daftarProduk.get(index);
        }

        return null;
    }

    /**
     * Mengambil jumlah produk.
     *
     * @return jumlah produk
     */
    public int getJumlahProduk() {
        return daftarProduk.size();
    }

    /**
     * Mencari produk berdasarkan nama.
     *
     * @param nama nama produk
     * @return produk yang ditemukan
     * @throws ProdukTidakDitemukanException jika produk tidak ditemukan
     */
    public ProdukKopi cariProduk(String nama)
            throws ProdukTidakDitemukanException {

        ProdukKopi.validasiProduk(nama);

        for (ProdukKopi produk : daftarProduk) {
            if (produk.cariProduk(nama)) {
                return produk;
            }
        }

        throw new ProdukTidakDitemukanException(
            "Produk dengan nama " + nama + " tidak ditemukan."
        );
    }

    /**
     * Menambahkan pelanggan.
     *
     * @param pelanggan pelanggan yang akan ditambahkan
     * @throws IllegalArgumentException jika pelanggan null
     */
    public void tambahPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException(
                "Pelanggan tidak boleh kosong."
            );
        }

        dataPelanggan.put(
            pelanggan.getIdPelanggan(),
            pelanggan
        );
    }

    /**
     * Mencari pelanggan berdasarkan ID.
     *
     * @param id ID pelanggan
     * @return pelanggan atau null jika tidak ditemukan
     */
    public Pelanggan cariPelanggan(String id) {
        return dataPelanggan.get(id);
    }

    /**
     * Menampilkan seluruh pelanggan.
     */
    public void tampilkanPelanggan() {
        System.out.println("\n=== DATA PELANGGAN ===");

        for (Pelanggan pelanggan : dataPelanggan.values()) {
            pelanggan.tampilkanInfo();
        }

        System.out.println(
            "Total pelanggan: " + dataPelanggan.size()
        );
    }

    /**
     * Mengambil daftar pelanggan.
     *
     * @return salinan daftar pelanggan
     */
    public ArrayList<Pelanggan> getDaftarPelanggan() {
        return new ArrayList<>(dataPelanggan.values());
    }

    /**
     * Menyimpan data produk dan pelanggan ke file.
     *
     * @param namaFile nama file penyimpanan
     * @throws IOException jika penyimpanan gagal
     */
    public void simpanData(String namaFile) throws IOException {
        try (ObjectOutputStream output =
                new ObjectOutputStream(
                    new FileOutputStream(namaFile))) {

            ArrayList<Object> data = new ArrayList<>();

            data.add(daftarProduk);
            data.add(dataPelanggan);

            output.writeObject(data);
        }
    }

    /**
     * Memuat data produk dan pelanggan dari file.
     *
     * @param namaFile nama file sumber
     * @throws IOException jika pembacaan file gagal
     * @throws ClassNotFoundException jika class data tidak ditemukan
     */
    @SuppressWarnings("unchecked")
    public void muatData(String namaFile)
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream input =
                new ObjectInputStream(
                    new FileInputStream(namaFile))) {

            ArrayList<Object> data =
                (ArrayList<Object>) input.readObject();

            daftarProduk =
                (ArrayList<ProdukKopi>) data.get(0);

            dataPelanggan =
                (HashMap<String, Pelanggan>) data.get(1);
        }
    }
}

package Menu;

import java.io.IOException;
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);
    static menu menu = new menu();

    public static void main(String[] args) {
        // memuat dari file data_menu.txt
        try {
            menu.muatDariFile("data_menu.txt");
        } catch (IOException e) {
            System.out.println("Gagal memuat menu: " + e.getMessage());
        }

        menu.tambahMenu(new Diskon("Promo DEDEGANTENG", 0, "DEDEGANTENG", 35));
        menu.tambahMenu(new Diskon("Promo IJAZAHJOKOWI", 0, "IJAZAHJOKOWI", 20));

        boolean running = true;
        while (running) {
            System.out.println("\n=== APLIKASI RESTORAN ===");
            System.out.println("1. Tambah item menu");
            System.out.println("2. Tampilkan menu restoran");
            System.out.println("3. Terima pesanan");
            System.out.println("4. Simpan menu ke file");
            System.out.println("5. Muat menu dari file");
            System.out.println("6. Keluar");
            System.out.print("Pilih: ");
            String pilih = sc.nextLine().trim();
            switch (pilih) {
                case "1": tambahItemMenu(); break;
                case "2": menu.printMenu(); break;
                case "3": terimaPesanan(); break;
                case "4": {
                    try { menu.simpanKeFile("data_menu.txt"); System.out.println("Tersimpan ke data_menu.txt"); }
                    catch (IOException e) { System.out.println("Gagal simpan: " + e.getMessage()); }
                } break;
                case "5": {
                    try { menu.muatDariFile("data_menu.txt"); System.out.println("Muat selesai."); }
                    catch (IOException e) { System.out.println("Gagal muat: " + e.getMessage()); }
                } break;
                case "6": running = false; break;
                default: System.out.println("Pilihan tidak valid.");
            }
        }

        // sebelum keluar, simpan menu otomatis (opsional)
        try { menu.simpanKeFile("data_menu.txt"); } catch (IOException ignored) {}
        System.out.println("Keluar. Sampai jumpa!");
    }

    private static void tambahItemMenu() {
        System.out.println("\nTambah item: ");
        System.out.println("a. Makanan");
        System.out.println("b. Minuman");
        System.out.println("c. Diskon (item dengan potongan)");
        System.out.print("Pilih jenis: ");
        String k = sc.nextLine().trim().toLowerCase();
        try {
            switch (k) {
                case "a": {
                    System.out.print("Nama makanan: "); String nama = sc.nextLine();
                    System.out.print("Harga: "); double harga = Double.parseDouble(sc.nextLine());
                    System.out.print("Jenis makanan (contoh: Berat/Snack): "); String jenis = sc.nextLine();
                    menu.tambahMenu(new Makanan(nama, harga, jenis));
                    System.out.println("Makanan ditambahkan.");
                } break;
                case "b": {
                    System.out.print("Nama minuman: "); String nama = sc.nextLine();
                    System.out.print("Harga: "); double harga = Double.parseDouble(sc.nextLine());
                    System.out.print("Jenis minuman (panas/dingin): "); String jenis = sc.nextLine();
                    menu.tambahMenu(new Minuman(nama, harga, jenis));
                    System.out.println("Minuman ditambahkan.");
                } break;
                case "c": {
                    System.out.print("Nama item (promo): "); String nama = sc.nextLine();
                    System.out.print("Harga asli: "); double harga = Double.parseDouble(sc.nextLine());
                    System.out.print("Kode promo: "); String kode = sc.nextLine();
                    System.out.print("Diskon persen (misal 10): "); double persen = Double.parseDouble(sc.nextLine());
                    menu.tambahMenu(new Diskon(nama, harga, kode, persen));
                    System.out.println("Promo/diskon ditambahkan.");
                } break;
                default: System.out.println("Pilihan tidak valid.");
            }
        } catch (NumberFormatException ex) {
            System.out.println("Input angka salah: " + ex.getMessage());
        }
    }

    private static void terimaPesanan() {
    Pesanan pesanan = new Pesanan();
    while (true) {
        menu.printMenu();
        System.out.print("Pilih nomor menu (0 selesai): ");
        String s = sc.nextLine();
        int no;
        try {
            no = Integer.parseInt(s);
        } catch (NumberFormatException ex) {
            System.out.println("Masukkan angka yang valid.");
            continue;
        }
        if (no == 0) break;
        try {
            MenuItem mi = menu.ambilMenuByIndex(no - 1);
            System.out.print("Jumlah: ");
            int qty = Integer.parseInt(sc.nextLine());
            pesanan.tambahPesanan(mi, qty);
            System.out.println("Ditambahkan: " + mi.getNama() + " x" + qty);
        } catch (IndexOutOfBoundsException ex) {
            System.out.println("Pilihan tidak ada di menu.");
        } catch (NumberFormatException ex2) {
            System.out.println("Jumlah harus angka bulat.");
        }
    }

    // tampilkan struk sementara (subtotal)
    pesanan.printStruk();

    // tanyakan kode promo opsional (tidak muncul pada daftar menu)
    System.out.print("Masukkan kode promo (tekan ENTER jika tidak ada): ");
    String kode = sc.nextLine().trim();
    double potongan = 0.0;
    Diskon diskonDitemukan = null;
    if (!kode.isEmpty()) {
        diskonDitemukan = menu.cariDiskonByKode(kode);
        if (diskonDitemukan == null) {
            System.out.println("Kode promo tidak ditemukan atau tidak berlaku.");
        } else {
            double persen = diskonDitemukan.getDiskonPersen();
            double subtotal = pesanan.hitungTotal();
            potongan = subtotal * persen / 100.0;
            System.out.printf("Promo '%s' ditemukan: %.2f%% -> Potongan Rp. %.2f\n", diskonDitemukan.getKodePromo(), persen, potongan);
        }
    }

    double subtotal = pesanan.hitungTotal();
    double totalAkhir = Math.max(0.0, subtotal - potongan);

    System.out.println("-------------------------");
    System.out.printf("SUBTOTAL: Rp. %.2f\n", subtotal);
    if (potongan > 0) {
        System.out.printf("POTONGAN: Rp. %.2f\n", potongan);
    }
    System.out.printf("TOTAL BAYAR: Rp. %.2f\n", totalAkhir);
    System.out.println("-------------------------");

    System.out.print("Simpan struk ke file? (y/n): ");
    String yn = sc.nextLine().trim().toLowerCase();
    if (yn.equals("y") || yn.equals("yes")) {
        try {
            if (kode.isEmpty()) pesanan.simpanStrukKeFile("struk");
            else pesanan.simpanStrukKeFile("struk", kode, potongan);
            System.out.println("Struk tersimpan di folder ./struk");
        } catch (IOException e) {
            System.out.println("Gagal menyimpan struk: " + e.getMessage());
        }
    }
}

}

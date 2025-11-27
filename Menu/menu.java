package Menu;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class menu {
    private ArrayList<MenuItem> daftarMenu;

    public menu() {
        daftarMenu = new ArrayList<>();
    }

    public void tambahMenu(MenuItem item) {
        daftarMenu.add(item);
    }

    public List<MenuItem> getDaftarMenu() {
        return daftarMenu;
    }

    // Print menu : SKIP items of type Diskon
    public void printMenu() {
        boolean ada = false;
        int i = 1;
        for (MenuItem m : daftarMenu) {
            if (m instanceof Diskon) continue; // jangan tampilkan diskon
            System.out.print(i++ + ". ");
            m.tampilMenu();
            ada = true;
        }
        if (!ada) {
            System.out.println("[Tidak ada menu selain promo]");
        }
    }

    public MenuItem ambilMenuByIndex(int index) throws IndexOutOfBoundsException {
        // Note: index diharapkan sesuai dengan daftar yang ditampilkan (tanpa Diskon)
        // Untuk kenyamanan, kita bangun daftar sementara yang hanya berisi item non-diskon
        ArrayList<MenuItem> visible = new ArrayList<>();
        for (MenuItem m : daftarMenu) {
            if (m instanceof Diskon) continue;
            visible.add(m);
        }
        return visible.get(index);
    }

    // Cari diskon berdasarkan kode (case-insensitive). Kembalikan null jika tidak ditemukan
    public Diskon cariDiskonByKode(String kode) {
        if (kode == null) return null;
        for (MenuItem m : daftarMenu) {
            if (m instanceof Diskon) {
                Diskon d = (Diskon) m;
                if (d.getKodePromo() != null && d.getKodePromo().equalsIgnoreCase(kode.trim())) {
                    return d;
                }
            }
        }
        return null;
    }

    // Tipe|nama|harga|kategori|Ekstra.
    public void simpanKeFile(String path) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path))) {
            for (MenuItem m : daftarMenu) {
                if (m instanceof Makanan) {
                    Makanan mk = (Makanan) m;
                    bw.write("Makanan|" + escape(mk.getNama()) + "|" + mk.getHargaAsli() + "|" + mk.getKategori() + "|" + escape(mk.getJenisMakanan()));
                } else if (m instanceof Minuman) {
                    Minuman mn = (Minuman) m;
                    bw.write("Minuman|" + escape(mn.getNama()) + "|" + mn.getHargaAsli() + "|" + mn.getKategori() + "|" + escape(mn.getJenisMinuman()));
                } else if (m instanceof Diskon) {
                    Diskon d = (Diskon) m;
                    bw.write("Diskon|" + escape(d.getNama()) + "|" + d.getHargaAsli() + "|" + d.getKategori() + "|" + escape(d.getKodePromo()) + "|" + d.getDiskonPersen());
                } else {
                    bw.write("MenuItem|" + escape(m.getNama()) + "|" + m.getHargaAsli() + "|" + m.getKategori());
                }
                bw.newLine();
            }
        }
    }

    // Muat dari file
    public void muatDariFile(String path) throws IOException {
        daftarMenu.clear();
        File f = new File(path);
        if (!f.exists()) return; // jika file tidak ada, kosongkan saja

        try (Scanner sc = new Scanner(f)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if (line.trim().isEmpty()) continue;
                String[] parts = splitEscaped(line, '|');
                String tipe = parts[0];
                switch (tipe) {
                    case "Makanan":
                        // Makanan|nama|harga|kategori|jenisMakanan
                        if (parts.length >= 5) {
                            String nama = unescape(parts[1]);
                            double harga = Double.parseDouble(parts[2]);
                            String jenis = unescape(parts[4]);
                            tambahMenu(new Makanan(nama, harga, jenis));
                        }
                        break;
                    case "Minuman":
                        if (parts.length >= 5) {
                            String nama = unescape(parts[1]);
                            double harga = Double.parseDouble(parts[2]);
                            String jenis = unescape(parts[4]);
                            tambahMenu(new Minuman(nama, harga, jenis));
                        }
                        break;
                    case "Diskon":
                        if (parts.length >= 6) {
                            String nama = unescape(parts[1]);
                            double harga = Double.parseDouble(parts[2]);
                            String kode = unescape(parts[4]);
                            double persen = Double.parseDouble(parts[5]);
                            tambahMenu(new Diskon(nama, harga, kode, persen));
                        }
                        break;
                    default:
                        // generic
                        if (parts.length >= 4) {
                            String nama = unescape(parts[1]);
                            double harga = Double.parseDouble(parts[2]);
                            String kategori = parts[3];
                            tambahMenu(new MenuItem(nama, harga, kategori) {
                                @Override
                                public void tampilMenu() {
                                    System.out.println(getNama() + " | Rp. " + getHarga());
                                }
                            });
                        }
                }
            }
        } catch (NumberFormatException ex) {
            throw new IOException("Format file menu salah: " + ex.getMessage(), ex);
        }
    }

    
    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("|", "\\|").replace("\n", "\\n");
    }
    private String unescape(String s) {
        return s.replace("\\n", "\n").replace("\\|", "|").replace("\\\\", "\\");
    }

    
    private String[] splitEscaped(String s, char delim) {
        ArrayList<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean esc = false;
        for (int i=0;i<s.length();i++) {
            char c = s.charAt(i);
            if (esc) { cur.append(c); esc = false; continue; }
            if (c == '\\') { esc = true; continue; }
            if (c == delim) { parts.add(cur.toString()); cur.setLength(0); continue; }
            cur.append(c);
        }
        parts.add(cur.toString());
        return parts.toArray(new String[0]);
    }
}

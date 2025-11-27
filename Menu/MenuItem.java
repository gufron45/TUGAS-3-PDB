package Menu;

public abstract class MenuItem {
    private String nama;
    private double harga;
    private String kategori;

    public MenuItem(String nama, double harga, String kategori) {
        this.nama = nama;
        this.harga = harga;
        this.kategori = kategori;
    }

    // Encapsulation
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public double getHarga() { return harga; } // default: kembalikan harga asli
    protected double getHargaAsli() { return harga; } // berguna untuk override
    public void setHarga(double harga) { this.harga = harga; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    
    public abstract void tampilMenu();

    @Override
    public String toString() {
        return nama + " (" + kategori + ") - Rp. " + getHarga();
    }
}

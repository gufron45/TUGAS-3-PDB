package Menu;

public class Minuman extends MenuItem {
    private String jenisMinuman;

    public Minuman(String nama, double harga, String jenisMinuman) {
        super(nama, harga, "Minuman");
        this.jenisMinuman = jenisMinuman;
    }

    public String getJenisMinuman() { return jenisMinuman; }
    public void setJenisMinuman(String jenis) { this.jenisMinuman = jenis; }

    @Override
    public void tampilMenu() {
        System.out.println(getNama() + " - " + jenisMinuman + " | Rp. " + getHarga());
    }
}

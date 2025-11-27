package Menu;

public class Diskon extends MenuItem {
    private String kodePromo;
    private double diskonPersen; // misal 10 untuk 10%

    public Diskon(String nama, double hargaAsli, String kodePromo, double diskonPersen) {
        super(nama, hargaAsli, "Diskon");
        this.kodePromo = kodePromo;
        this.diskonPersen = diskonPersen;
    }

    public String getKodePromo() { return kodePromo; }
    public void setKodePromo(String kodePromo) { this.kodePromo = kodePromo; }

    public double getDiskonPersen() { return diskonPersen; }
    public void setDiskonPersen(double diskonPersen) { this.diskonPersen = diskonPersen; }

    // override: kembalikan harga setelah diskon
    @Override
    public double getHarga() {
        double asli = getHargaAsli();
        double akhir = asli * (1 - diskonPersen / 100.0);
        if (akhir < 0) return 0;
        return akhir;
    }

    @Override
    public void tampilMenu() {
        System.out.println(getNama() + " (Promo: " + kodePromo + ") - Harga asli: Rp. "
            + getHargaAsli() + " | Diskon: " + diskonPersen + "% -> Rp. " + getHarga());
    }
}

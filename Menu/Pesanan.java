package Menu;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

class OrderItem {
    private MenuItem item;
    private int qty;

    public OrderItem(MenuItem item, int qty) {
        this.item = item;
        this.qty = Math.max(1, qty);
    }
    public MenuItem getItem() { return item; }
    public int getQty() { return qty; }
    public double getTotal() { return item.getHarga() * qty; }
}

public class Pesanan {
    private ArrayList<OrderItem> items;

    public Pesanan() {
        items = new ArrayList<>();
    }

    public void tambahPesanan(MenuItem item, int qty) {
        items.add(new OrderItem(item, qty));
    }

    public double hitungTotal() {
        double total = 0;
        for (OrderItem oi : items) total += oi.getTotal();
        return total;
    }

    public void printStruk() {
        System.out.println("===== STRUK PESANAN =====");
        if (items.isEmpty()) {
            System.out.println("[Pesanan kosong]");
            return;
        }
        for (OrderItem oi : items) {
            System.out.printf("%s x%d -> Rp. %.2f\n", oi.getItem().getNama(), oi.getQty(), oi.getTotal());
        }
        System.out.println("-------------------------");
        System.out.printf("SUBTOTAL: Rp. %.2f\n", hitungTotal());
        System.out.println("=========================");
    }

    // simpan struk ke file teks (tanpa promo)
    public void simpanStrukKeFile(String folderPath) throws IOException {
        simpanStrukKeFile(folderPath, null, 0.0);
    }

    // simpan struk ke file teks dengan info promo
    public void simpanStrukKeFile(String folderPath, String kodePromo, double potongan) throws IOException {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        String fname = "struk_" + LocalDateTime.now().format(fmt) + ".txt";
        File dir = new File(folderPath);
        if (!dir.exists()) dir.mkdirs();
        File f = new File(dir, fname);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {
            bw.write("STRUK PESANAN\n");
            bw.write("-------------------------\n");
            for (OrderItem oi : items) {
                bw.write(String.format("%s x%d -> Rp. %.2f\n", oi.getItem().getNama(), oi.getQty(), oi.getTotal()));
            }
            bw.write("-------------------------\n");
            bw.write(String.format("SUBTOTAL: Rp. %.2f\n", hitungTotal()));
            if (kodePromo != null && !kodePromo.trim().isEmpty()) {
                bw.write(String.format("KODE PROMO: %s\n", kodePromo));
                bw.write(String.format("POTONGAN: Rp. %.2f\n", potongan));
                bw.write(String.format("TOTAL SETELAH POTONGAN: Rp. %.2f\n", hitungTotal() - potongan));
            } else {
                bw.write(String.format("TOTAL: Rp. %.2f\n", hitungTotal()));
            }
        }
    }
}

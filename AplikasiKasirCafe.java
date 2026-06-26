import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

class Produk {
    private String kode;
    private String nama;
    private int harga;

    public Produk(String kode, String nama, int harga) {
        this.kode = kode;
        this.nama = nama;
        this.harga = harga;
    }

    public String getKode() { return kode; }
    public void setKode(String kode) { this.kode = kode; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public int getHarga() { return harga; }
    public void setHarga(int harga) { this.harga = harga; }

    @Override
    public String toString() {
        return nama + " (Rp " + harga + ")";
    }
}
public class AplikasiKasirCafe extends javax.swing.JFrame {
    // Komponen Object Swing (RPS Minggu 7)
    private JComboBox<Produk> cbProduk;
    private JTextField txtJumlah, txtTotalKotor, txtDiskon, txtTotalBersih, txtBayar, txtKembali;
    private JButton btnTambah, btnHitung, btnReset;
    private JTable tabelKeranjang;
    private DefaultTableModel tableModel;

    // DATA MASTER: Array Dimensi I menampung Objek (RPS Minggu 4)
    private Produk[] daftarProduk = {
        new Produk("P001", "Espresso", 15000),
        new Produk("P002", "Caffe Latte", 22000),
        new Produk("P003", "Macchiato", 25000),
        new Produk("P004", "Croissant", 18000),
        new Produk("P005", "Club Sandwich", 24000)
    };

    // STORAGE MEMORI: Array Dimensi II menampung data baris transaksi (RPS Minggu 4)
    private String[][] dataKeranjang = new String[100][5];
    private int jumlahItemDiKeranjang = 0;
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AplikasiKasirCafe.class.getName());

    /**
     * Creates new form app
     */
    public AplikasiKasirCafe() {
        initComponents();
        
        // Setup Dasar JFrame
        setTitle("Aplikasi Point of Sale (POS) Cafe - Project Akhir Kelompok");
        setSize(750, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- PANEL INPUT DATA (BAGIAN ATAS) ---
        JPanel panelInput = new JPanel(new GridLayout(3, 2, 8, 8));
        panelInput.setBorder(BorderFactory.createTitledBorder(" Form Input Transaksi "));

        panelInput.add(new JLabel("  Pilih Menu Kasir:"));
        cbProduk = new JComboBox<>(daftarProduk); 
        panelInput.add(cbProduk);

        panelInput.add(new JLabel("  Jumlah Item:"));
        txtJumlah = new JTextField();
        panelInput.add(txtJumlah);

        btnTambah = new JButton("Tambah Ke Keranjang");
        panelInput.add(btnTambah);

        btnReset = new JButton("Reset Form");
        panelInput.add(btnReset);
        add(panelInput, BorderLayout.NORTH);

        // --- PANEL TABEL KERANJANG (BAGIAN TENGAH) ---
        String[] kolomTabel = {"Kode", "Nama Menu", "Harga Satuan", "Jumlah", "Subtotal"};
        tableModel = new DefaultTableModel(kolomTabel, 0);
        tabelKeranjang = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tabelKeranjang);
        scrollPane.setBorder(BorderFactory.createTitledBorder(" Ringkasan Belanjaan (In-Memory Array) "));
        add(scrollPane, BorderLayout.CENTER);

        // --- PANEL KALKULASI & PEMBAYARAN (BAGIAN BAWAH) ---
        JPanel panelBawah = new JPanel(new GridLayout(1, 2, 10, 10));

        JPanel panelHitung = new JPanel(new GridLayout(5, 2, 5, 5));
        panelHitung.setBorder(BorderFactory.createTitledBorder(" Finansial & Kas "));

        panelHitung.add(new JLabel("Total Gross (Kotor):"));
        txtTotalKotor = new JTextField("0");
        txtTotalKotor.setEditable(false);
        panelHitung.add(txtTotalKotor);

        panelHitung.add(new JLabel("Diskon (10%):"));
        txtDiskon = new JTextField("0");
        txtDiskon.setEditable(false);
        panelHitung.add(txtDiskon);

        panelHitung.add(new JLabel("Net Total (Bersih):"));
        txtTotalBersih = new JTextField("0");
        txtTotalBersih.setEditable(false);
        panelHitung.add(txtTotalBersih);

        panelHitung.add(new JLabel("Jumlah Uang Bayar:"));
        txtBayar = new JTextField();
        panelHitung.add(txtBayar);

        panelHitung.add(new JLabel("Uang Kembalian:"));
        txtKembali = new JTextField("0");
        txtKembali.setEditable(false);
        panelHitung.add(txtKembali);

        JPanel panelAksi = new JPanel(new GridBagLayout());
        btnHitung = new JButton("PROSES TRANSAKSI");
        btnHitung.setFont(new Font("Arial", Font.BOLD, 14));
        btnHitung.setPreferredSize(new Dimension(220, 50));
        panelAksi.add(btnHitung);

        panelBawah.add(panelHitung);
        panelBawah.add(panelAksi);
        add(panelBawah, BorderLayout.SOUTH);

        // --- EVENTS HANDLING ---
        btnTambah.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Produk produkTerpilih = (Produk) cbProduk.getSelectedItem();
                    int qty = Integer.parseInt(txtJumlah.getText().trim());

                    if (qty <= 0) {
                        JOptionPane.showMessageDialog(null, "Kuantitas pembelian minimal 1 item!");
                        return;
                    }

                    int subtotal = produkTerpilih.getHarga() * qty;

                    dataKeranjang[jumlahItemDiKeranjang][0] = produkTerpilih.getKode();
                    dataKeranjang[jumlahItemDiKeranjang][1] = produkTerpilih.getNama();
                    dataKeranjang[jumlahItemDiKeranjang][2] = String.valueOf(produkTerpilih.getHarga());
                    dataKeranjang[jumlahItemDiKeranjang][3] = String.valueOf(qty);
                    dataKeranjang[jumlahItemDiKeranjang][4] = String.valueOf(subtotal);

                    tableModel.addRow(dataKeranjang[jumlahItemDiKeranjang]);
                    jumlahItemDiKeranjang++;

                    kalkulasiKeuangan();
                    txtJumlah.setText("");

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Peringatan: Kolom Jumlah harus diisi angka bulat!");
                }
            }
        });

        btnHitung.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int totalBersih = Integer.parseInt(txtTotalBersih.getText().replace(".", "" )); //replace untuk ganti titik idr jadi normal
                    java.text.NumberFormat formatter = java.text.NumberFormat.getInstance(new java.util.Locale("id", "ID"));
                    if (totalBersih == 0) {
                        JOptionPane.showMessageDialog(null, "Transaksi batal, keranjang masih kosong!");
                        return;
                    }

                    int uangBayar = Integer.parseInt(txtBayar.getText().trim());

                    if (uangBayar < totalBersih) {
                        JOptionPane.showMessageDialog(null, "Uang tunai tidak cukup untuk melakukan pembayaran!");
                    } else {
                        int kembalian = uangBayar - totalBersih;
                        txtKembali.setText(formatter.format(kembalian));
                        JOptionPane.showMessageDialog(null, "Pembayaran Berhasil!\nTotal: Rp " + formatter.format(totalBersih) + "\nJumlah Bayar: Rp " +formatter.format(uangBayar)+ "\nKembalian: Rp " + formatter.format(kembalian) + "\nTerima kasih.");
                        clearSesi();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Masukkan nominal uang bayar yang valid!");
                }
            }
        });

        btnReset.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearSesi();
            }
        });
    }
    private void kalkulasiKeuangan() {
        int totalKotor = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            totalKotor += Integer.parseInt(tableModel.getValueAt(i, 4).toString());
        }

        int diskon = 0;
        if (totalKotor >= 100000) {
            diskon = (int) (0.10 * totalKotor);
        }

        int totalBersih = totalKotor - diskon;
        
        //update agar ada titik (format mata uang IDR)
        java.text.NumberFormat formatter = java.text.NumberFormat.getInstance(new java.util.Locale("id", "ID"));
        txtTotalKotor.setText(formatter.format(totalKotor));
        txtDiskon.setText(formatter.format(diskon));
        txtTotalBersih.setText(formatter.format(totalBersih));
    }

    private void clearSesi() {
        tableModel.setRowCount(0);
        jumlahItemDiKeranjang = 0;
        dataKeranjang = new String[100][5];
        txtJumlah.setText("");
        txtTotalKotor.setText("0");
        txtDiskon.setText("0");
        txtTotalBersih.setText("0");
        txtBayar.setText("");
        txtKembali.setText("0");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 621, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 456, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>                        

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new AplikasiKasirCafe().setVisible(true));
    }

    // Variables declaration - do not modify                     
    // End of variables declaration                   
}

import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class FormTransaksi extends JFrame {
    private JTextField txtNoFaktur, txtTgl, txtIdCust, txtNamaCust, txtIdBarang, txtNamaBarang, txtHarga, txtJumlah, txtTotal, txtBayar, txtKembali;
    private JTable tabelKeranjang;
    private DefaultTableModel modelKeranjang;
    private JButton btnPilihCust, btnPilihBarang, btnTambah, btnSimpan;
    private int idUser;
    private String namaUser, levelUser;

    public FormTransaksi(int idUser, String namaUser, String levelUser) {
        this.idUser = idUser;
        this.namaUser = namaUser;
        this.levelUser = levelUser;

        setSize(1100, 650);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(Color.WHITE);

        // --- PANEL ATAS (Info Faktur & Customer) ---
        JPanel panelAtas = new JPanel(new GridLayout(1, 2, 20, 0));
        panelAtas.setBackground(Color.WHITE);
        panelAtas.setBorder(BorderFactory.createTitledBorder("Informasi Transaksi"));

        JPanel pFaktur = new JPanel(new GridLayout(3, 2, 5, 5));
        pFaktur.setBackground(Color.WHITE);
        pFaktur.add(new JLabel("No. Faktur :")); txtNoFaktur = new JTextField(); txtNoFaktur.setEditable(false); pFaktur.add(txtNoFaktur);
        pFaktur.add(new JLabel("Tanggal :")); txtTgl = new JTextField(); txtTgl.setEditable(false); pFaktur.add(txtTgl);
        pFaktur.add(new JLabel("Kasir :")); JTextField txtKasir = new JTextField(namaUser); txtKasir.setEditable(false); pFaktur.add(txtKasir);

        JPanel pCust = new JPanel(new GridBagLayout());
        pCust.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(3, 5, 3, 5);

        gbc.gridx = 0; gbc.gridy = 0; pCust.add(new JLabel("ID Customer :"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0; txtIdCust = new JTextField(); pCust.add(txtIdCust, gbc);
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0; btnPilihCust = new JButton("👁 Cari"); btnPilihCust.setBackground(new Color(244, 63, 94)); btnPilihCust.setForeground(Color.WHITE); pCust.add(btnPilihCust, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; pCust.add(new JLabel("Nama Customer :"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 2; txtNamaCust = new JTextField(); txtNamaCust.setEditable(false); pCust.add(txtNamaCust, gbc);

        panelAtas.add(pFaktur);
        panelAtas.add(pCust);
        add(panelAtas, BorderLayout.NORTH);

        // --- PANEL TENGAH (Input Barang & Tabel Keranjang) ---
        JPanel panelTengah = new JPanel(new BorderLayout(10, 10));
        panelTengah.setBackground(Color.WHITE);

        // Baris Input Barang
        JPanel pInputBarang = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pInputBarang.setBackground(Color.WHITE);
        pInputBarang.setBorder(BorderFactory.createTitledBorder("Pilih Produk"));

        txtIdBarang = new JTextField(8); pInputBarang.add(new JLabel("ID:")); pInputBarang.add(txtIdBarang);
        btnPilihBarang = new JButton("📦 Pilih"); btnPilihBarang.setBackground(new Color(244, 63, 94)); btnPilihBarang.setForeground(Color.WHITE); pInputBarang.add(btnPilihBarang);
        txtNamaBarang = new JTextField(15); txtNamaBarang.setEditable(false); pInputBarang.add(new JLabel("Nama:")); pInputBarang.add(txtNamaBarang);
        txtHarga = new JTextField(10); txtHarga.setEditable(false); pInputBarang.add(new JLabel("Harga:")); pInputBarang.add(txtHarga);
        txtJumlah = new JTextField(5); pInputBarang.add(new JLabel("Qty:")); pInputBarang.add(txtJumlah);
        
        btnTambah = new JButton("Tambah Ke Keranjang"); btnTambah.setBackground(new Color(159, 18, 57)); btnTambah.setForeground(Color.WHITE);
        pInputBarang.add(btnTambah);
        panelTengah.add(pInputBarang, BorderLayout.NORTH);

        // Tabel Keranjang Belanja
        modelKeranjang = new DefaultTableModel(new Object[]{"ID Barang", "Nama Barang", "Harga", "Jumlah", "Subtotal"}, 0);
        tabelKeranjang = new JTable(modelKeranjang);
        panelTengah.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);
        add(panelTengah, BorderLayout.CENTER);

        // --- PANEL BAWAH (Pembayaran & Hitung Total) ---
        JPanel panelBawah = new JPanel(new BorderLayout(10, 10));
        panelBawah.setBackground(Color.WHITE);
        panelBawah.setBorder(new EmptyBorder(0, 0, 10, 10));

        JPanel pHitung = new JPanel(new GridLayout(4, 2, 5, 5));
        pHitung.setBackground(Color.WHITE);
        pHitung.setPreferredSize(new Dimension(350, 120));
        pHitung.add(new JLabel("TOTAL BELANJA :")); txtTotal = new JTextField("0"); txtTotal.setEditable(false); txtTotal.setFont(new Font("Segoe UI", Font.BOLD, 14)); pHitung.add(txtTotal);
        pHitung.add(new JLabel("Bayar (Rp) :")); txtBayar = new JTextField(); txtBayar.setFont(new Font("Segoe UI", Font.BOLD, 14)); pHitung.add(txtBayar);
        pHitung.add(new JLabel("Kembalian :")); txtKembali = new JTextField("0"); txtKembali.setEditable(false); pHitung.add(txtKembali);
        
        btnSimpan = new JButton("💳 Selesaikan Transaksi"); btnSimpan.setBackground(new Color(244, 63, 94)); btnSimpan.setForeground(Color.WHITE); btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pHitung.add(new JLabel("")); pHitung.add(btnSimpan);
        panelBawah.add(pHitung, BorderLayout.EAST);
        add(panelBawah, BorderLayout.SOUTH);

        // --- ACTION LISTENERS ---
        
        // 1. Cari Customer berdasarkan ID yang diketik langsung
        btnPilihCust.addActionListener(e -> cariCustomer());
        
        // 2. Cari Barang berdasarkan ID yang diketik langsung
        btnPilihBarang.addActionListener(e -> cariBarang());

        // 3. Tambah Ke Keranjang Belanja Sementara
        btnTambah.addActionListener(e -> tambahKeKeranjang());

        // 4. Deteksi nominal bayar untuk hitung kembalian secara real-time
        txtBayar.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                hitungKembalian();
            }
        });

        // 5. Simpan transaksi final ke Database
        btnSimpan.addActionListener(e -> simpanTransaksiKeDatabase());

        buatNomorFakturOtomatis();
    }

    private void cariCustomer() {
        String sql = "SELECT nama_customer FROM tb_customer WHERE id_customer = ?";
        try (Connection c = Koneksi.getKoneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtIdCust.getText().trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    txtNamaCust.setText(rs.getString("nama_customer"));
                } else {
                    JOptionPane.showMessageDialog(this, "ID Customer tidak ditemukan di database!");
                    txtNamaCust.setText("");
                }
            }
        } catch (SQLException e) { 
            JOptionPane.showMessageDialog(this, "Error Cari Customer: " + e.getMessage()); 
        }
    }

    private void cariBarang() {
        String sql = "SELECT nama_barang, harga_jual FROM tb_barang WHERE id_barang = ?";
        try (Connection c = Koneksi.getKoneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtIdBarang.getText().trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    txtNamaBarang.setText(rs.getString("nama_barang"));
                    txtHarga.setText(String.valueOf(rs.getDouble("harga_jual")));
                    txtJumlah.requestFocus(); // Pindahkan kursor ke kolom jumlah (Qty)
                } else {
                    JOptionPane.showMessageDialog(this, "ID Barang tidak ditemukan di database!");
                    txtNamaBarang.setText(""); txtHarga.setText("");
                }
            }
        } catch (SQLException e) { 
            JOptionPane.showMessageDialog(this, "Error Cari Barang: " + e.getMessage()); 
        }
    }

    private void tambahKeKeranjang() {
        try {
            double harga = Double.parseDouble(txtHarga.getText());
            int qty = Integer.parseInt(txtJumlah.getText());
            double subtotal = harga * qty;
            
            modelKeranjang.addRow(new Object[]{ txtIdBarang.getText(), txtNamaBarang.getText(), harga, qty, subtotal });
            hitungTotalBelanja();
            
            // Bersihkan field produk setelah dimasukkan ke keranjang belanja
            txtIdBarang.setText(""); txtNamaBarang.setText(""); txtHarga.setText(""); txtJumlah.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Pastikan ID produk valid dan Qty terisi angka!");
        }
    }

    private void hitungTotalBelanja() {
        double total = 0;
        for (int i = 0; i < modelKeranjang.getRowCount(); i++) {
            total += Double.parseDouble(modelKeranjang.getValueAt(i, 4).toString());
        }
        txtTotal.setText(String.valueOf(total));
    }

    private void hitungKembalian() {
        try {
            double total = Double.parseDouble(txtTotal.getText());
            double bayar = Double.parseDouble(txtBayar.getText());
            txtKembali.setText(String.valueOf(bayar - total));
        } catch (Exception e) { txtKembali.setText("0"); }
    }

    private void buatNomorFakturOtomatis() {
        Date d = new Date();
        SimpleDateFormat s = new SimpleDateFormat("yyMMdd");
        txtTgl.setText(new SimpleDateFormat("yyyy-MM-dd").format(d));
        
        // PERBAIKAN: Menembak tabel tb_penjualan & kolom id_jual
        String sql = "SELECT id_jual FROM tb_penjualan ORDER BY id_jual DESC LIMIT 1";
        try (Connection c = Koneksi.getKoneksi(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                int urut = rs.getInt("id_jual") + 1;
                txtNoFaktur.setText("TRX" + s.format(d) + String.format("%03d", urut));
            } else {
                txtNoFaktur.setText("TRX" + s.format(d) + "001");
            }
        } catch (Exception e) { txtNoFaktur.setText("TRX" + s.format(d) + "001"); }
    }

    private void simpanTransaksiKeDatabase() {
        if(txtNamaCust.getText().equals("") || modelKeranjang.getRowCount() == 0 || txtBayar.getText().equals("")) {
            JOptionPane.showMessageDialog(this, "Lengkapi data customer, keranjang belanja, dan nominal pembayaran!");
            return;
        }

        // PERBAIKAN: Disesuaikan dengan tabel tunggal 'tb_penjualan' di database baru
        String sqlTrans = "INSERT INTO tb_penjualan (tgl_transaksi, id_customer, id_barang, jumlah_beli, total_bayar, id_user) VALUES (?,?,?,?,?,?)";
        
        try (Connection c = Koneksi.getKoneksi()) {
            c.setAutoCommit(false); // Mengaktifkan mode transaksi data aman
            
            try (PreparedStatement psT = c.prepareStatement(sqlTrans)) {
                // Iterasi looping memasukkan setiap baris data keranjang ke tb_penjualan
                for (int i = 0; i < modelKeranjang.getRowCount(); i++) {
                    psT.setString(1, txtTgl.getText());
                    psT.setString(2, txtIdCust.getText().trim());
                    psT.setString(3, modelKeranjang.getValueAt(i, 0).toString()); // id_barang
                    psT.setInt(4, Integer.parseInt(modelKeranjang.getValueAt(i, 3).toString())); // jumlah_beli
                    psT.setDouble(5, Double.parseDouble(txtTotal.getText())); // total_bayar
                    psT.setInt(6, idUser);
                    psT.addBatch();
                }
                psT.executeBatch();
            }
            
            c.commit(); // Eksekusi masuk database permanen
            JOptionPane.showMessageDialog(this, "Transaksi Sukses Tersimpan Ke Database!");
            
            // Reset Tampilan Form Kasir Setelah Sukses
            txtIdCust.setText(""); txtNamaCust.setText("");
            modelKeranjang.setRowCount(0);
            txtTotal.setText("0"); txtBayar.setText(""); txtKembali.setText("0");
            buatNomorFakturOtomatis();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal Menyimpan Transaksi: " + e.getMessage());
        }
    }
}
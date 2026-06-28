import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class FormLaporan extends JFrame {
    private JTable tabel;
    private DefaultTableModel model;
    private JLabel lblTotal;

    public FormLaporan() {
        setTitle("Laporan Omset Penjualan - Berkah Jaya Toko Online");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(Color.WHITE);

        // --- PANEL HEADER GRAFIS ---
        JPanel panelHeader = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(251, 113, 133), getWidth(), 0, new Color(190, 24, 74));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 22));
                g2d.drawString("LAPORAN OMSET PENJUALAN", 50, 45);
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2d.drawString("Data riwayat pendapatan kotor hasil akumulasi transaksi kasir Pink Boutique.", 50, 68);
            }
        };
        panelHeader.setPreferredSize(new Dimension(950, 100));
        add(panelHeader, BorderLayout.NORTH);

        // --- PANEL TENGAH (TABEL LAPORAN) ---
        JPanel panelTengah = new JPanel(new BorderLayout());
        panelTengah.setBackground(Color.WHITE);
        panelTengah.setBorder(new EmptyBorder(0, 15, 0, 15));

        // Kolom JTable rekap data transaksi
        model = new DefaultTableModel(new Object[]{"No. Faktur", "Tanggal", "Customer", "Nama Barang", "Harga Jual", "Qty", "Subtotal"}, 0);
        tabel = new JTable(model);
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabel.setRowHeight(25);
        panelTengah.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(panelTengah, BorderLayout.CENTER);

        // --- PANEL BAWAH (TOTAL REKAPITULASI OMSET) ---
        JPanel pFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 12));
        pFooter.setBackground(new Color(255, 241, 242));
        pFooter.setBorder(BorderFactory.createLineBorder(new Color(251, 207, 232), 1));
        
        lblTotal = new JLabel("Total Pendapatan (Omset Butik): Rp 0,00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotal.setForeground(new Color(190, 24, 74));
        pFooter.add(lblTotal);
        add(pFooter, BorderLayout.SOUTH);

        // Jalankan fungsi load data saat form dibuka
        hitungLaporan();
    }

    // Fungsi mengambil data dengan QUERY JOIN dari tabel tb_penjualan baru
    public void hitungLaporan() {
        model.setRowCount(0);
        double totalOmset = 0;
        
        // Query disesuaikan dengan struktur tabel tb_penjualan di laptop temanmu
        String sql = "SELECT p.id_jual, p.tgl_transaksi, c.nama_customer, b.nama_barang, b.harga_jual, p.jumlah_beli, (b.harga_jual * p.jumlah_beli) AS subtotal " +
                     "FROM tb_penjualan p " +
                     "JOIN tb_customer c ON p.id_customer = c.id_customer " +
                     "JOIN tb_barang b ON p.id_barang = b.id_barang " +
                     "ORDER BY p.id_jual DESC";

        try (Connection c = Koneksi.getKoneksi(); 
             Statement s = c.createStatement(); 
             ResultSet rs = s.executeQuery(sql)) {
            
            while(rs.next()) {
                // p.id_jual diubah formatnya menjadi tanda No Faktur yang rapi
                String noFaktur = "TRX-" + rs.getString("id_jual");
                Date tgl = rs.getDate("tgl_transaksi");
                String customer = rs.getString("nama_customer");
                String barang = rs.getString("nama_barang");
                double harga = rs.getDouble("harga_jual");
                int qty = rs.getInt("jumlah_beli");
                double subtotal = rs.getDouble("subtotal");
                
                totalOmset += subtotal;
                
                // Masukkan baris data ke dalam model tabel JTable
                model.addRow(new Object[]{noFaktur, tgl, customer, barang, harga, qty, subtotal});
            }
            
            // Tampilkan total omset dengan format rupiah Indonesia yang rapi
            lblTotal.setText("Total Pendapatan (Omset Butik): Rp " + String.format("%,.2f", totalOmset));
            
        } catch (Exception e) { 
            System.out.println("Gagal memuat laporan omset: " + e.getMessage()); 
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan omset: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FormLaporan().setVisible(true);
        });
    }
}
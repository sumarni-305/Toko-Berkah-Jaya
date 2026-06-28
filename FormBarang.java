import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class FormBarang extends JFrame {
    private JTextField txtId, txtKat, txtNama, txtSatuan, txtHarga, txtStok, txtCari;
    private JTable tabel;
    private DefaultTableModel model;
    private JComboBox<String> cbSort;

    public FormBarang() {
        setSize(950, 600);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(Color.WHITE);

        // --- PANEL KIRI (INPUT DATA) ---
        JPanel panelKiri = new JPanel(new BorderLayout(10, 10));
        panelKiri.setPreferredSize(new Dimension(340, 600));
        panelKiri.setBackground(Color.WHITE);

        // Banner Atas Form Input
        JPanel panelGambar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(251, 113, 133), 0, getHeight(), new Color(244, 63, 94));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panelGambar.setPreferredSize(new Dimension(340, 140));
        panelKiri.add(panelGambar, BorderLayout.NORTH);

        // Komponen Input Form
        JPanel pForm = new JPanel(new GridLayout(7, 2, 8, 8));
        pForm.setBackground(Color.WHITE);
        pForm.setBorder(BorderFactory.createTitledBorder("Input Data Barang"));
        
        pForm.add(new JLabel("ID Barang :")); txtId = new JTextField(); pForm.add(txtId);
        pForm.add(new JLabel("ID Kategori :")); txtKat = new JTextField(); pForm.add(txtKat);
        pForm.add(new JLabel("Nama Barang :")); txtNama = new JTextField(); pForm.add(txtNama);
        pForm.add(new JLabel("Satuan :")); txtSatuan = new JTextField(); pForm.add(txtSatuan);
        pForm.add(new JLabel("Harga Jual :")); txtHarga = new JTextField(); pForm.add(txtHarga);
        pForm.add(new JLabel("Stok :")); txtStok = new JTextField(); pForm.add(txtStok);
        
        // Tombol Aksi CRUD
        JPanel pBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        pBtn.setBackground(Color.WHITE);
        JButton btnAdd = new JButton("Simpan"); btnAdd.setBackground(new Color(244, 63, 94)); btnAdd.setForeground(Color.WHITE);
        JButton btnUp = new JButton("Edit"); btnUp.setBackground(new Color(251, 113, 133)); btnUp.setForeground(Color.WHITE);
        JButton btnDel = new JButton("Hapus"); btnDel.setBackground(new Color(159, 18, 57)); btnDel.setForeground(Color.WHITE);
        pBtn.add(btnAdd); pBtn.add(btnUp); pBtn.add(btnDel);
        pForm.add(pBtn); 
        
        panelKiri.add(pForm, BorderLayout.CENTER);
        add(panelKiri, BorderLayout.WEST);

        // --- PANEL KANAN (TABEL & PENCARIAN) ---
        JPanel pKanan = new JPanel(new BorderLayout(10, 10));
        pKanan.setBackground(Color.WHITE);
        pKanan.setBorder(new EmptyBorder(10, 0, 10, 10));

        JPanel pToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pToolbar.setBackground(Color.WHITE);
        pToolbar.add(new JLabel("Cari Produk:")); txtCari = new JTextField(12); pToolbar.add(txtCari);
        JButton btnCari = new JButton("Cari"); btnCari.setBackground(new Color(100, 116, 139)); btnCari.setForeground(Color.WHITE); pToolbar.add(btnCari);
        
        cbSort = new JComboBox<>(new String[]{"Default", "Harga Tertinggi", "Harga Terendah"});
        pToolbar.add(cbSort);
        pKanan.add(pToolbar, BorderLayout.NORTH);

        // Tabel Penampil Data
        model = new DefaultTableModel(new Object[]{"ID Barang", "Kategori", "Nama Barang", "Satuan", "Harga Jual", "Stok"}, 0);
        tabel = new JTable(model);
        pKanan.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(pKanan, BorderLayout.CENTER);

        // --- EVENT LISTENER BUTTONS ---
        
        // 1. Aksi Simpan Data (Sudah Dikunci Nama Kolomnya agar Tidak Terbalik)
        btnAdd.addActionListener(e -> aksi(
            "INSERT INTO tb_barang (id_barang, id_kategori, nama_barang, satuan, harga_jual, stok) VALUES(?,?,?,?,?,?)", 
            new String[]{txtId.getText(), txtKat.getText(), txtNama.getText(), txtSatuan.getText(), txtHarga.getText(), txtStok.getText()}
        ));

        // 2. Aksi Edit Data
        btnUp.addActionListener(e -> aksi(
            "UPDATE tb_barang SET id_kategori=?, nama_barang=?, satuan=?, harga_jual=?, stok=? WHERE id_barang=?", 
            new String[]{txtKat.getText(), txtNama.getText(), txtSatuan.getText(), txtHarga.getText(), txtStok.getText(), txtId.getText()}
        ));

        // 3. Aksi Hapus Data
        btnDel.addActionListener(e -> aksi("DELETE FROM tb_barang WHERE id_barang=?", new String[]{txtId.getText()}));
        
        // Pencarian & Pengurutan
        btnCari.addActionListener(e -> filterBarang());
        cbSort.addActionListener(e -> filterBarang());

        // Mengisi Form otomatis saat baris tabel diklik
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if(tabel.getSelectedRow() >= 0){
                int r = tabel.getSelectedRow();
                txtId.setText(model.getValueAt(r, 0).toString());
                txtKat.setText(model.getValueAt(r, 1).toString());
                txtNama.setText(model.getValueAt(r, 2).toString());
                txtSatuan.setText(model.getValueAt(r, 3).toString());
                txtHarga.setText(model.getValueAt(r, 4).toString());
                txtStok.setText(model.getValueAt(r, 5).toString());
            }
        });

        filterBarang();
    }

    // Fungsi mengambil dan memfilter data dari Database MySQL ke JTable Java
    private void filterBarang() {
        model.setRowCount(0);
        String sql = "SELECT * FROM tb_barang WHERE nama_barang LIKE '%" + txtCari.getText() + "%'";
        if (cbSort.getSelectedIndex() == 1) sql += " ORDER BY harga_jual DESC";
        else if (cbSort.getSelectedIndex() == 2) sql += " ORDER BY harga_jual ASC";
        
        try (Connection c = Koneksi.getKoneksi(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while(rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_barang"), 
                    rs.getInt("id_kategori"), 
                    rs.getString("nama_barang"), 
                    rs.getString("satuan"), 
                    rs.getDouble("harga_jual"), 
                    rs.getInt("stok")
                });
            }
        } catch (SQLException e) { System.out.println("Gagal Ambil Data: " + e.getMessage()); }
    }

    // Fungsi Jembatan Eksekusi Query ke Database
    private void aksi(String query, String[] data) {
        try (Connection c = Koneksi.getKoneksi(); PreparedStatement ps = c.prepareStatement(query)) {
            for(int i=0; i<data.length; i++) {
                ps.setString(i+1, data[i]);
            }
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data Barang Berhasil Diperbarui!");
            filterBarang(); // Refresh tabel setelah manipulasi data sukses
            
            // Bersihkan textfield setelah simpan/edit/hapus
            txtId.setText(""); txtKat.setText(""); txtNama.setText(""); 
            txtSatuan.setText(""); txtHarga.setText(""); txtStok.setText("");
        } catch (SQLException e) { 
            JOptionPane.showMessageDialog(this, "Gagal Manajemen Data: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE); 
        }
    }
}
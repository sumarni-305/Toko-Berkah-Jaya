import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class FormCustomer extends JFrame {
    private JTextField txtId, txtNama, txtTelp, txtCari;
    private JTextArea txtAlamat;
    private JTable tabel;
    private DefaultTableModel model;
    private JButton btnTambah, btnEdit, btnHapus;

    public FormCustomer() {
        setSize(950, 600);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(Color.WHITE);

        JPanel panelKiri = new JPanel(new BorderLayout(10, 10));
        panelKiri.setPreferredSize(new Dimension(340, 600));
        panelKiri.setBackground(Color.WHITE);

        JPanel panelGambar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(251, 113, 133), getWidth(), 0, new Color(244, 63, 94));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panelGambar.setPreferredSize(new Dimension(340, 140));
        panelKiri.add(panelGambar, BorderLayout.NORTH);

        JPanel pForm = new JPanel(new GridLayout(5, 2, 8, 8));
        pForm.setBackground(Color.WHITE);
        pForm.setBorder(BorderFactory.createTitledBorder("Input Data Customer"));
        
        pForm.add(new JLabel("ID Customer :")); txtId = new JTextField(); pForm.add(txtId);
        pForm.add(new JLabel("Nama Customer :")); txtNama = new JTextField(); pForm.add(txtNama);
        pForm.add(new JLabel("No Telepon :")); txtTelp = new JTextField(); pForm.add(txtTelp);
        pForm.add(new JLabel("Alamat :")); txtAlamat = new JTextArea(2, 10); pForm.add(new JScrollPane(txtAlamat));
        
        JPanel pBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        pBtn.setBackground(Color.WHITE);
        btnTambah = new JButton("Simpan"); btnTambah.setBackground(new Color(244, 63, 94)); btnTambah.setForeground(Color.WHITE);
        btnEdit = new JButton("Edit"); btnEdit.setBackground(new Color(251, 113, 133)); btnEdit.setForeground(Color.WHITE);
        btnHapus = new JButton("Hapus"); btnHapus.setBackground(new Color(159, 18, 57)); btnHapus.setForeground(Color.WHITE);
        pBtn.add(btnTambah); pBtn.add(btnEdit); pBtn.add(btnHapus);
        pForm.add(pBtn);
        panelKiri.add(pForm, BorderLayout.CENTER);
        add(panelKiri, BorderLayout.WEST);

        JPanel pKanan = new JPanel(new BorderLayout(10, 10));
        pKanan.setBackground(Color.WHITE);
        pKanan.setBorder(new EmptyBorder(10, 0, 10, 10));

        JPanel pCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pCari.setBackground(Color.WHITE);
        pCari.add(new JLabel("Cari Customer: ")); txtCari = new JTextField(15); pCari.add(txtCari);
        JButton btnCari = new JButton("Cari"); btnCari.setBackground(new Color(100, 116, 139)); btnCari.setForeground(Color.WHITE);
        pCari.add(btnCari);
        pKanan.add(pCari, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID Customer", "Nama Customer", "Alamat", "No Telepon"}, 0);
        tabel = new JTable(model);
        pKanan.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(pKanan, BorderLayout.CENTER);

        // FIX: Pengurutan array normal untuk parameter query SQL
        btnTambah.addActionListener(e -> eksekusi("INSERT INTO tb_customer VALUES(?,?,?,?)", new String[]{txtId.getText(), txtNama.getText(), txtAlamat.getText(), txtTelp.getText()}));
        btnEdit.addActionListener(e -> eksekusi("UPDATE tb_customer SET nama_customer=?, alamat=?, telepon=? WHERE id_customer=?", new String[]{txtNama.getText(), txtAlamat.getText(), txtTelp.getText(), txtId.getText()}));
        btnHapus.addActionListener(e -> eksekusi("DELETE FROM tb_customer WHERE id_customer=?", new String[]{txtId.getText()}));
        btnCari.addActionListener(e -> muatData("SELECT * FROM tb_customer WHERE nama_customer LIKE '%"+txtCari.getText()+"%'"));

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if(tabel.getSelectedRow() >= 0){
                int r = tabel.getSelectedRow();
                txtId.setText(model.getValueAt(r, 0).toString());
                txtNama.setText(model.getValueAt(r, 1).toString());
                txtAlamat.setText(model.getValueAt(r, 2).toString());
                txtTelp.setText(model.getValueAt(r, 3).toString());
            }
        });

        muatData("SELECT * FROM tb_customer");
    }

    private void muatData(String sql) {
        model.setRowCount(0);
        try (Connection c = Koneksi.getKoneksi(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while(rs.next()) model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)});
        } catch (SQLException e) { System.out.println(e.getMessage()); }
    }

    private void eksekusi(String sql, String[] p) {
        try (Connection c = Koneksi.getKoneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            // FIX: Mengirim dengan urutan normal dari depan ke belakang
            for(int i=0; i<p.length; i++) {
                ps.setString(i+1, p[i]);
            }
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data Customer Berhasil Diperbarui!");
            muatData("SELECT * FROM tb_customer");
        } catch (SQLException e) { JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage()); }
    }
}
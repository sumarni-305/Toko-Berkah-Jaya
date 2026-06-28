import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class FormMenu extends JFrame {
    private JPanel panelKonten;
    private CardLayout cardLayout;
    private int idUser;
    private String namaUser, levelUser;

    public FormMenu(int idUser, String namaUser, String levelUser) {
        this.idUser = idUser;
        this.namaUser = namaUser;
        this.levelUser = levelUser;

        setTitle("Dashboard - Berkah Jaya Toko Online");
        setSize(1250, 720);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar Kiri
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g; // Perbaikan typo dari Graphics22D ke Graphics2D
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(244, 63, 94), 0, getHeight(), new Color(190, 24, 74));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sidebar.setPreferredSize(new Dimension(260, 720));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(30, 20, 30, 20));

        JLabel lblBrand = new JLabel("BERKAH JAYA");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblRole = new JLabel("Role: " + levelUser);
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRole.setForeground(new Color(255, 228, 230));
        lblRole.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(lblBrand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(lblRole);
        sidebar.add(Box.createRigidArea(new Dimension(0, 40)));

        JButton btnBarang = buatTombolMenu("📦 Data Barang");
        JButton btnCust = buatTombolMenu("👤 Data Customer");
        JButton btnTrans = buatTombolMenu("🛍️ Data Transaksi");
        JButton btnLap = buatTombolMenu("📊 Laporan");
        JButton btnLogout = buatTombolMenu("🚪 Logout");
        btnLogout.setBackground(new Color(159, 18, 57));

        sidebar.add(btnBarang); sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnCust); sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnTrans); sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnLap); sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnLogout);

        add(sidebar, BorderLayout.WEST);

        // Panel Konten Utama
        cardLayout = new CardLayout();
        panelKonten = new JPanel(cardLayout);

        JPanel panelHome = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(255, 245, 245));
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        
        JLabel lblWelcome = new JLabel("Selamat Datang, " + namaUser);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblWelcome.setForeground(new Color(159, 18, 57));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        panelHome.add(lblWelcome, gbc);

        panelKonten.add(panelHome, "home");
        panelKonten.add(new FormBarang().getContentPane(), "barang");
        panelKonten.add(new FormCustomer().getContentPane(), "cust");
        panelKonten.add(new FormTransaksi(idUser, namaUser, levelUser).getContentPane(), "trans");
        panelKonten.add(new FormLaporan().getContentPane(), "lap");

        add(panelKonten, BorderLayout.CENTER);

        btnBarang.addActionListener(e -> cardLayout.show(panelKonten, "barang"));
        btnCust.addActionListener(e -> cardLayout.show(panelKonten, "cust"));
        btnTrans.addActionListener(e -> cardLayout.show(panelKonten, "trans"));
        btnLap.addActionListener(e -> cardLayout.show(panelKonten, "lap"));
        btnLogout.addActionListener(e -> {
            int konfirm = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin logout?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (konfirm == JOptionPane.YES_OPTION) {
                new FormLogin().setVisible(true);
                this.dispose();
            }
        });
    }

    private JButton buatTombolMenu(String teks) {
        JButton btn = new JButton(teks);
        btn.setMaximumSize(new Dimension(220, 45));
        btn.setBackground(new Color(255, 255, 255, 30));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(0, 15, 0, 0));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        return btn;
    }
}
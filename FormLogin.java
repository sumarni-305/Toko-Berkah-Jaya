import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class FormLogin extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public FormLogin() {
        setTitle("Sign In - Berkah Jaya Pink Boutique");
        setSize(850, 550); 
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        // Panel Kiri: Banner Grafis
        JPanel panelBanner = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(255, 182, 193), 0, getHeight(), new Color(255, 105, 180));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                g2d.setColor(new Color(255, 255, 255, 40));
                g2d.fillOval(-50, -50, 250, 250);
                g2d.fillOval(getWidth() - 150, getHeight() - 150, 300, 300);

                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2d.drawRect(150, 150, 120, 130); 
                g2d.drawArc(180, 110, 60, 80, 0, 180); 

                g2d.setFont(new Font("Segoe UI", Font.BOLD, 26));
                g2d.drawString("Berkah Jaya", 40, 360);
                g2d.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                g2d.drawString("E-Commerce Platform & Smart Cashier System", 40, 390);
            }
        };
        add(panelBanner);

        // Panel Kanan: Form Input
        JPanel panelFormUtama = new JPanel(new GridBagLayout());
        panelFormUtama.setBackground(Color.WHITE); 

        JPanel cardForm = new JPanel();
        cardForm.setBackground(Color.WHITE);
        cardForm.setLayout(new BoxLayout(cardForm, BoxLayout.Y_AXIS));
        cardForm.setBorder(new EmptyBorder(10, 40, 10, 40));

        JLabel lblLoginHeader = new JLabel("Welcome Back!");
        lblLoginHeader.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblLoginHeader.setForeground(new Color(219, 39, 119));
        lblLoginHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubHeader = new JLabel("Silakan masuk menggunakan akun administrator Anda.");
        lblSubHeader.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSubHeader.setForeground(new Color(107, 114, 128));
        lblSubHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(new Color(75, 85, 99));
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUsername = new JTextField();
        txtUsername.setMaximumSize(new Dimension(320, 38));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setForeground(new Color(75, 85, 99));
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPassword = new JPasswordField();
        txtPassword.setMaximumSize(new Dimension(320, 38));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnLogin = new JButton("Sign In Ke Dashboard");
        btnLogin.setMaximumSize(new Dimension(320, 42));
        btnLogin.setBackground(new Color(236, 72, 153)); 
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        cardForm.add(lblLoginHeader);
        cardForm.add(Box.createRigidArea(new Dimension(0, 4)));
        cardForm.add(lblSubHeader);
        cardForm.add(Box.createRigidArea(new Dimension(0, 35)));
        cardForm.add(lblUser);
        cardForm.add(Box.createRigidArea(new Dimension(0, 5)));
        cardForm.add(txtUsername);
        cardForm.add(Box.createRigidArea(new Dimension(0, 18)));
        cardForm.add(lblPass);
        cardForm.add(Box.createRigidArea(new Dimension(0, 5)));
        cardForm.add(txtPassword);
        cardForm.add(Box.createRigidArea(new Dimension(0, 25)));
        cardForm.add(btnLogin);

        panelFormUtama.add(cardForm);
        add(panelFormUtama);

        btnLogin.addActionListener(e -> prosesLoginMurni());
    }

    private void prosesLoginMurni() {
        String user = txtUsername.getText();
        String pass = new String(txtPassword.getPassword());
        
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kolom login tidak boleh kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            Connection c = Koneksi.getKoneksi();
            PreparedStatement ps = c.prepareStatement("SELECT * FROM tb_user WHERE username=? AND password=?");
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login Berhasil!\nSelamat Datang, " + rs.getString("nama_lengkap"));
                new FormMenu(rs.getInt("id_user"), rs.getString("nama_lengkap"), rs.getString("level")).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Username atau Password salah.", "Akses Ditolak", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Koneksi Bermasalah: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        try { 
            UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf()); 
            UIManager.put("Component.focusColor", new Color(247, 131, 172));
            UIManager.put("Button.arc", 12); 
            UIManager.put("TextComponent.arc", 12); 
        } catch(Exception e){}
        SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
    }
}
//GANTI
package gui;

import java.awt.*;
import javax.swing.*;
import model.*;
import service.AuthService;

public class LoginFrame extends JFrame {
    private AuthService authService = new AuthService();
    private JTextField txtEmail = new JTextField(20);
    private JPasswordField txtPassword = new JPasswordField(20);

    public LoginFrame() {
        setTitle("SDAMS - Login");
        setSize(400, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel title = new JLabel("Self Defence Academy", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Email:"));
        form.add(txtEmail);
        form.add(new JLabel("Password:"));
        form.add(txtPassword);

        JButton btnLogin = new JButton("Login");
        JPanel bottom = new JPanel();
        bottom.add(btnLogin);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        content.add(title, BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        add(content);

        btnLogin.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(btnLogin);   // tekan Enter = klik Login
    }

    private void doLogin() {
        try {
            User user = authService.login(txtEmail.getText(), new String(txtPassword.getPassword()));
            openDashboard(user);
            dispose();   // tutup jendela login
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
        }
    }

    // Tiap role hanya dapat dashboard miliknya sendiri
    private void openDashboard(User user) {
        if (user.getRole() == Role.MANAGER) {
            new ManagerDashboard((Manager) user).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(null, user.getMenu() + "\n(Dashboard belum dibuat)");
            new LoginFrame().setVisible(true);
        }
    }
}

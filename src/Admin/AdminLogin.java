
package Admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Arrays;

public class AdminLogin extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public AdminLogin() {
        super("Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Admin Login", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        content.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.add(new JLabel("Username:", SwingConstants.RIGHT));
        usernameField = new JTextField();
        form.add(usernameField);

        form.add(new JLabel("Password:", SwingConstants.RIGHT));
        passwordField = new JPasswordField();
        form.add(passwordField);

        form.add(new JLabel());
        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(this::handleLogin);
        form.add(loginButton);

        content.add(form, BorderLayout.CENTER);
        setContentPane(content);
        getRootPane().setDefaultButton(loginButton);
        pack();
    }

    private void handleLogin(ActionEvent e) {
        String username = usernameField.getText();
        char[] password = passwordField.getPassword();

        boolean ok = "admin".equals(username) && Arrays.equals(password, "1234".toCharArray());
        Arrays.fill(password, '\0');

        if (ok) {
            SwingUtilities.invokeLater(() -> new ParkingDashboard().setVisible(true));
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.");
        }
    }
}

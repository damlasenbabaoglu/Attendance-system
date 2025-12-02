
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private AttendanceService service;

    // Acik lacivert + gri tema
    private static final Color LIGHT_NAVY = new Color(80, 120, 180);
    private static final Color LIGHT_GRAY = new Color(235, 235, 235);

    public LoginFrame(AttendanceService service) {
        super("Login");
        this.service = service;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(LIGHT_GRAY);
        content.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel header = new JPanel();
        header.setBackground(LIGHT_NAVY);

        JLabel lbl = new JLabel("Student Attendance Login");
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.add(lbl);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(LIGHT_GRAY);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(10, 10, 10, 10);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();

        userField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        Dimension bigSize = new Dimension(260, 45);
        userField.setPreferredSize(bigSize);
        passField.setPreferredSize(bigSize);

        JButton loginButton = new JButton("Login");
        loginButton.setBackground(Color.GRAY);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 16));

        gc.gridx = 0; gc.gridy = 0;
        form.add(new JLabel("User ID:"), gc);
        gc.gridx = 1;
        form.add(userField, gc);

        gc.gridx = 0; gc.gridy = 1;
        form.add(new JLabel("Password:"), gc);
        gc.gridx = 1;
        form.add(passField, gc);

        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2;
        form.add(loginButton, gc);

        content.add(header, BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);

        setContentPane(content);

        final String correctUser = "damla";
        final String correctPass = "1234";

        loginButton.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());
            if (correctUser.equals(user) && correctPass.equals(pass)) {
                MainFrame main = new MainFrame(service);
                main.setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Wrong ID or password.");
            }
        });
    }
}

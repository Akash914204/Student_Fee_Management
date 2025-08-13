import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginPage extends JFrame implements ActionListener {
    JTextField userField;
    JPasswordField passField;
    JButton loginButton;

    public LoginPage() {
        setTitle("Login Page");

        userField = new JTextField(15);
        passField = new JPasswordField(15);
        loginButton = new JButton("Login");

        loginButton.addActionListener(this);

        setLayout(new GridLayout(3, 2));
        add(new JLabel("Username:"));
        add(userField);
        add(new JLabel("Password:"));
        add(passField);
        add(new JLabel());
        add(loginButton);

        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    public void actionPerformed(ActionEvent e) {
        String username = userField.getText();
        String password = new String(passField.getPassword());

        if (authenticate(username, password)) {
            new FeeManagement().setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid login. Please try again.");
        }
    }

    private boolean authenticate(String username, String password) {
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/student_fees", "root", "College@552");
             PreparedStatement pst = con.prepareStatement("SELECT * FROM users WHERE username=? AND password=?")) {
            pst.setString(1, username);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();
            return rs.next();
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public static void main(String[] args) {
        new LoginPage().setVisible(true);
    }
}

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.sql.*;

public class StudentFeeSystem extends JFrame {
    private static final String url = "jdbc:mysql://localhost:3306/student_fee";
    private static final String userName = "root";
    private static final String password = "College@552";

    private JTextField studentNameField;
    private JTextField feePaidField;
    private JTextArea displayArea;

    public StudentFeeSystem() {
        setTitle("Student Fee Management System");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(6, 2));
        JLabel studentNameLabel = new JLabel("Student Name:");
        studentNameField = new JTextField();
        JLabel feePaidLabel = new JLabel("Fee Paid:");
        feePaidField = new JTextField();
        JButton submitFeeButton = new JButton("Submit Fee");
        JButton checkFeeButton = new JButton("Check Fee");
        JButton viewDetailsButton = new JButton("View Student Details");
        JButton exitButton = new JButton("Exit");

        displayArea = new JTextArea();
        displayArea.setEditable(false);

        panel.add(studentNameLabel);
        panel.add(studentNameField);
        panel.add(feePaidLabel);
        panel.add(feePaidField);
        panel.add(submitFeeButton);
        panel.add(checkFeeButton);
        panel.add(viewDetailsButton);
        panel.add(exitButton);
        panel.add(new JScrollPane(displayArea));

        add(panel);

        submitFeeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                submitFee();
            }
        });

        checkFeeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                checkFee();
            }
        });

        viewDetailsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                viewStudentDetails();
            }
        });

        exitButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
    }

    private void submitFee() {
        String name = studentNameField.getText();
        String feePaid = feePaidField.getText();

        try (Connection conn = DriverManager.getConnection(url, userName, password);
             PreparedStatement ps = conn.prepareStatement("INSERT INTO students (name, fee_paid) VALUES (?, ?)")) {
            ps.setString(1, name);
            ps.setBigDecimal(2, new BigDecimal(feePaid));
            ps.executeUpdate();
            displayArea.setText("Fee submitted successfully for " + name + ".");
        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.setText("Error submitting fee: " + e.getMessage());
        } catch (NumberFormatException e) {
            e.printStackTrace();
            displayArea.setText("Invalid fee amount: " + e.getMessage());
        }
    }

    private void checkFee() {
        String name = studentNameField.getText();

        try (Connection conn = DriverManager.getConnection(url, userName, password);
             PreparedStatement ps = conn.prepareStatement("SELECT fee_paid FROM students WHERE name = ?")) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                BigDecimal feePaid = rs.getBigDecimal("fee_paid");
                if (feePaid.compareTo(new BigDecimal(70000)) > 0) {
                    displayArea.setText("Fee is paid for " + name + ".");
                } else {
                    displayArea.setText("Fee is not fully paid for " + name + ".");
                }
            } else {
                displayArea.setText("No record found for student: " + name);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.setText("Error checking fee: " + e.getMessage());
        }
    }

    private void viewStudentDetails() {
        try (Connection conn = DriverManager.getConnection(url, userName, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM students")) {

            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append("ID: ").append(rs.getInt("id")).append(", ");
                sb.append("Name: ").append(rs.getString("name")).append(", ");
                sb.append("Fee Paid: ").append(rs.getBigDecimal("fee_paid")).append("\n");
            }
            displayArea.setText(sb.toString());
        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.setText("Error viewing student details: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new StudentFeeSystem().setVisible(true);
            }
        });
    }
}

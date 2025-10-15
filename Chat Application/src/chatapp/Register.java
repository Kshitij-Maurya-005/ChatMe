package chatapp;

import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class Register extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JRadioButton serverRadio;
    private JRadioButton clientRadio;
    private JButton registerButton;

    private final String jdbcUrl = "jdbc:mysql://localhost:3306/chatdb";
    private final String dbUser = "root";
    private final String dbPass = "abc"; // <-- your MySQL password

    public Register() {
        setTitle("Register");
        setSize(400, 300);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(30, 30, 100, 25);
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(140, 30, 200, 25);
        add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(30, 70, 100, 25);
        add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(140, 70, 200, 25);
        add(passwordField);

        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setBounds(30, 110, 100, 25);
        add(roleLabel);

        serverRadio = new JRadioButton("Server");
        serverRadio.setBounds(140, 110, 80, 25);
        clientRadio = new JRadioButton("Client");
        clientRadio.setBounds(230, 110, 80, 25);
        ButtonGroup group = new ButtonGroup();
        group.add(serverRadio);
        group.add(clientRadio);
        clientRadio.setSelected(true); // default
        add(serverRadio);
        add(clientRadio);

        registerButton = new JButton("Register");
        registerButton.setBounds(140, 160, 120, 30);
        add(registerButton);

        registerButton.addActionListener(e -> registerUser());

        setVisible(true);
    }

    private void registerUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = serverRadio.isSelected() ? "server" : "client";

        if(username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try(Connection con = DriverManager.getConnection(jdbcUrl, dbUser, dbPass)) {
                String q = "INSERT INTO users(username, password, role) VALUES(?, ?, ?)";
                try(PreparedStatement pst = con.prepareStatement(q)) {
                    pst.setString(1, username);
                    pst.setString(2, password);
                    pst.setString(3, role);
                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Registered successfully!");
                    dispose();
                }
            }
        } catch(SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "Username already exists!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch(Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Register::new);
    }
}

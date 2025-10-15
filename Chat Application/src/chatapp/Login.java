package chatapp;

import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class Login extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, registerButton;
    private JRadioButton serverRadio, clientRadio;

    private final String jdbcUrl = "jdbc:mysql://localhost:3306/chatdb";
    private final String dbUser = "root";
    private final String dbPass = "abc"; // <-- your MySQL password

    public Login() {
        setTitle("Login");
        setSize(460, 300);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 50, 100, 25);
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(160, 50, 200, 25);
        add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 90, 100, 25);
        add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(160, 90, 200, 25);
        add(passwordField);

        JLabel roleLabel = new JLabel("Login as:");
        roleLabel.setBounds(50, 130, 100, 25);
        add(roleLabel);

        serverRadio = new JRadioButton("Server");
        serverRadio.setBounds(160, 130, 90, 25);
        clientRadio = new JRadioButton("Client");
        clientRadio.setBounds(260, 130, 90, 25);
        ButtonGroup group = new ButtonGroup();
        group.add(serverRadio);
        group.add(clientRadio);
        clientRadio.setSelected(true);
        add(serverRadio);
        add(clientRadio);

        loginButton = new JButton("Login");
        loginButton.setBounds(160, 180, 90, 30);
        add(loginButton);

        registerButton = new JButton("Register");
        registerButton.setBounds(260, 180, 90, 30);
        add(registerButton);

        loginButton.addActionListener(e -> loginUser());
        registerButton.addActionListener(e -> new Register());

        setVisible(true);
    }

    private void loginUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String selectedRole = serverRadio.isSelected() ? "server" : "client";

        if(username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try(Connection con = DriverManager.getConnection(jdbcUrl, dbUser, dbPass)) {
                String q = "SELECT role FROM users WHERE username=? AND password=?";
                try(PreparedStatement pst = con.prepareStatement(q)) {
                    pst.setString(1, username);
                    pst.setString(2, password);
                    try(ResultSet rs = pst.executeQuery()) {
                        if(rs.next()) {
                            String storedRole = rs.getString("role");
                            if(!storedRole.equalsIgnoreCase(selectedRole)) {
                                JOptionPane.showMessageDialog(this, "Selected role does not match account role (" + storedRole + ")", "Role mismatch", JOptionPane.WARNING_MESSAGE);
                                return;
                            }

                            // Success -> open server or client window
                            if(storedRole.equalsIgnoreCase("server")) {
                                new Server(username);
                            } else {
                                new Client(username);
                            }
                            dispose();
                        } else {
                            JOptionPane.showMessageDialog(this, "Invalid username or password!", "Login failed", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }
        } catch(Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Login::new);
    }
}

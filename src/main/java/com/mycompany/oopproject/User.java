/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oopproject;

/**
 *
 * @author nat40
 */
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
public class User {

    private int userID;
    private String userName;
    private String email;
    private String password;
    private String role;
    
    // Integer is used because ManagerUserID can be NULL
// when a user does not have a manager.
    private Integer managerUserID;

    public User(int userID, String userName, String email,String password, String role, Integer managerUserID) {
        this.userID = userID;
        this.userName = userName;
        this.email = email;
        this.password = password;
        this.role = role;
        this.managerUserID = managerUserID;
    }

    public int getUserID() {return userID;}
    public String getUserName() {return userName;}
    public String getEmail() {return email;}
    public String getPassword() {return password;}
    public String getRole() {return role;}
    public Integer getManagerUserID() {return managerUserID; }

    public void setUserID(int userID) {this.userID = userID;}
    public void setUserName(String userName) {this.userName = userName;}
    public void setEmail(String email) {this.email = email;}
    public void setPassword(String password) {this.password = password;}
    public void setRole(String role) { this.role = role;}
    public void setManagerUserID(Integer managerUserID) {this.managerUserID = managerUserID;}

    
    public String getDashboardMessage() {
        return "Welcome to PalmGuard";
    }

    //QUERIES ----------------------------------------------------------------------------------
    public static class UserQueries {

        private Connection connection;

        public UserQueries() {
            try {
                connection = Database.getConnection();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,"Database connection error: " + e.getMessage());
            }
        }

        // Display all users
        //DefaultTableModel: from swing It organizes the data that appears inside a JTable, like the columns and rows.
        public DefaultTableModel getAllUsers() {

            DefaultTableModel model = new DefaultTableModel();

            model.addColumn("User ID");
            model.addColumn("User Name");
            model.addColumn("Email");
            model.addColumn("Role");
            model.addColumn("Manager ID");

            String query = "SELECT UserID, UserName, Email, Role, ManagerUserID "+ "FROM USER";

            try {                 
                PreparedStatement ps =connection.prepareStatement(query);

                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    model.addRow(new Object[] {
                        rs.getInt("UserID"),
                        rs.getString("UserName"),
                        rs.getString("Email"),
                        rs.getString("Role"),
                        rs.getObject("ManagerUserID")
                    });
                }

                rs.close();
                ps.close();

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,"Error displaying users: " + e.getMessage());
            }

            return model;
        }

        // Insert user
        public void addUser(String name, String email,String password, String role,Integer managerID) {

            String query = "INSERT INTO USER "+ "(UserName, Email, Password, Role, ManagerUserID) "+ "VALUES (?, ?, ?, ?, ?)";

            try {
                //PreparedStatement write an SQL statement and leave placeholders for the values using ?:
               PreparedStatement ps =connection.prepareStatement(query);

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, password);
                ps.setString(4, role);

                if (managerID == null) {
                    ps.setNull(5, Types.INTEGER);
                } else {
                    ps.setInt(5, managerID);
                }

                ps.executeUpdate();
                ps.close();

                JOptionPane.showMessageDialog(null,"User added successfully.");

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,"Error adding user: " + e.getMessage());
            }
        }

        // Update user
        public void updateUser(int id, String name, String email,String password, String role,Integer managerID) {

            String query = "UPDATE USER SET UserName=?, Email=?, "+ "Password=?, Role=?, ManagerUserID=? "+ "WHERE UserID=?";

            try {
                PreparedStatement ps =connection.prepareStatement(query);

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, password);
                ps.setString(4, role);
                
                //check whether the user has a manager (ManagerUserID) or not.
                if (managerID == null) { //If the user doesn't have a manager number, store NULL in the database.
                    //5: The fifth question mark ? in an SQL statement.
                    //Types.INTEGER: Specifies that the column type is Integer.
                    ps.setNull(5, Types.INTEGER);
                } else {
                    //if the user has a manager number, store this number in the database.
                    ps.setInt(5, managerID);
                }
                
               //put the user ID of the user whose data we want to update in the WHERE UserID=? condition
                ps.setInt(6, id);

                ps.executeUpdate();
                ps.close();

                JOptionPane.showMessageDialog(null,"User updated successfully.");

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,"Error updating user: " + e.getMessage());
            }
        }

        // Delete user
        public void deleteUser(int id) {

            String query = "DELETE FROM `USER` WHERE UserID=?";

            try {
                PreparedStatement ps =connection.prepareStatement(query);

                ps.setInt(1, id);
                ps.executeUpdate();
                ps.close();

                JOptionPane.showMessageDialog(null,"User deleted successfully.");

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,"Error deleting user: " + e.getMessage());
            }
        }

        // Check login information
        public User login(String email, String password) {

            String query = "SELECT * FROM `USER` WHERE Email=? AND Password=?";

            if (connection == null) {
                JOptionPane.showMessageDialog(null,"Database connection is unavailable."
                );
                return null;
            }

            try (PreparedStatement ps = connection.prepareStatement(query)) {

                ps.setString(1, email);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        String role = rs.getString("Role");
                        Integer managerID =(Integer) rs.getObject("ManagerUserID");

                        User user;

                        switch (role) {

                            case "Admin":
                                user = new Admin(
                                        rs.getInt("UserID"),
                                        rs.getString("UserName"),
                                        rs.getString("Email"),
                                        rs.getString("Password"),
                                        managerID
                                );
                                break;

                            case "Inspector":
                                user = new Inspector(
                                        rs.getInt("UserID"),
                                        rs.getString("UserName"),
                                        rs.getString("Email"),
                                        rs.getString("Password"),
                                        managerID
                                );
                                break;

                            case "Farm Owner":
                                user = new FarmOwner(
                                        rs.getInt("UserID"),
                                        rs.getString("UserName"),
                                        rs.getString("Email"),
                                        rs.getString("Password"),
                                        managerID
                                );
                                break;

                            default:
                                throw new SQLException("Unknown user role: " + role);
                        }
                        System.out.println(user.getDashboardMessage());
                        return user;
                        
                    }
                    
                     
                }

            } catch (SQLException e) {

                JOptionPane.showMessageDialog(null,"Login error: " + e.getMessage()
                );
            }

            return null;
        }


        public void close() {
            try {
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    //  USER GUI ----------------------------------

    public static class UserGUI extends JFrame {

        private JTextField idField;
        private JTextField nameField;
        private JTextField emailField;
        private JTextField passwordField;
        private JTextField roleField;
        private JTextField managerField;
        private JTable table;
        private UserQueries queries;

    public UserGUI() {

    queries = new UserQueries();

    setTitle("Manage Users");
    setSize(1000, 650);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout(10, 10));

    // Input Panel
    JPanel inputPanel = new JPanel(new GridLayout(6, 2, 10, 10));

    //it gives the elements some space between them and the edges of the panel.
    inputPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

    idField = new JTextField();
    nameField = new JTextField();
    emailField = new JTextField();
    passwordField = new JTextField();
    roleField = new JTextField();
    managerField = new JTextField();

    idField.setEditable(false);

    // Text Fields Size
    JTextField[] fields = {idField, nameField, emailField, passwordField, roleField, managerField};

    
    for (JTextField field : fields) {
        field.setPreferredSize(new Dimension(200, 30));
        field.setFont(new Font("Arial", Font.PLAIN, 14));
    }

    inputPanel.add(new JLabel("User ID:"));
    inputPanel.add(idField);

    inputPanel.add(new JLabel("User Name:"));
    inputPanel.add(nameField);

    inputPanel.add(new JLabel("Email:"));
    inputPanel.add(emailField);

    inputPanel.add(new JLabel("Password:"));
    inputPanel.add(passwordField);

    inputPanel.add(new JLabel("Role:"));
    inputPanel.add(roleField);

    inputPanel.add(new JLabel("Manager ID:"));
    inputPanel.add(managerField);

    add(inputPanel, BorderLayout.NORTH);

    // Table
    table = new JTable();

    table.setRowHeight(28);
    table.setFont(new Font("Arial", Font.PLAIN, 14));
    table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

    table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    
    //Make the table fill the full height available within the viewport.
    table.setFillsViewportHeight(true);

    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

    add(scrollPane, BorderLayout.CENTER);

    // Buttons
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

    JButton addButton = new JButton("Add");
    JButton updateButton = new JButton("Update");
    JButton deleteButton = new JButton("Delete");
    JButton displayButton = new JButton("Display");

    JButton[] buttons = {addButton, updateButton, deleteButton, displayButton};

    for (JButton button : buttons) {
        button.setPreferredSize(new Dimension(120, 35));
        button.setFont(new Font("Arial", Font.BOLD, 13));
    }

    buttonPanel.add(addButton);
    buttonPanel.add(updateButton);
    buttonPanel.add(deleteButton);
    buttonPanel.add(displayButton);

    add(buttonPanel, BorderLayout.SOUTH);

    // Button Actions
    //If the user presses the button, execute the addUser() function.
    addButton.addActionListener(e -> addUser());
    updateButton.addActionListener(e -> updateUser());
    deleteButton.addActionListener(e -> deleteUser());
    displayButton.addActionListener(e -> displayUsers());

    // Table Mouse Listener
    table.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
            //It takes the row number specified by the user and saves it in a variable called row.
            int row = table.getSelectedRow();
            if (row == -1) { //Was no row selected?
                return; 
            }

            idField.setText(table.getValueAt(row, 0).toString());
            nameField.setText(table.getValueAt(row, 1).toString());
            emailField.setText(table.getValueAt(row, 2).toString());
            roleField.setText(table.getValueAt(row, 3).toString());

            Object manager = table.getValueAt(row, 4);

            managerField.setText(manager == null ? "" : manager.toString());
        }
    });

    displayUsers();

    setLocationRelativeTo(null);
    setVisible(true);
    PalmGuardTheme.apply(this);
}

        private Integer getManagerID() {
            String value = managerField.getText().trim();

            if (value.isEmpty()) {
                return null;
            }

            return Integer.parseInt(value);
        }

        private void addUser() {
            try {
                queries.addUser(
                    nameField.getText(),
                    emailField.getText(),
                    passwordField.getText(),
                    roleField.getText(),
                    getManagerID()
                );

                displayUsers();

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,"Manager ID must be a number.");
            }
        }

        private void updateUser() {
            try {
                int id = Integer.parseInt(idField.getText());

                queries.updateUser(
                    id,
                    nameField.getText(),
                    emailField.getText(),
                    passwordField.getText(),
                    roleField.getText(),
                    getManagerID()
                );

                displayUsers();

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Select a user and enter a valid Manager ID.");
            }
        }

        private void deleteUser() {
            try {
                int id = Integer.parseInt(idField.getText());

                queries.deleteUser(id);
                displayUsers();

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,"Select a user first.");
            }
        }

        private void displayUsers() {
            table.setModel(queries.getAllUsers());
        }
    }

    //  LOGIN GUI --------------------------------------------------------------

public static class LoginGUI extends JFrame {


    private JTextField emailField;
    private JPasswordField passwordField;

    public LoginGUI() {

        setTitle("PalmGuard | Login");
        setSize(470, 570);
        setMinimumSize(new Dimension(430, 520));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Main panel
        JPanel root = new JPanel(new BorderLayout(0, 18));

        root.setBackground(Color.WHITE);

        root.setBorder(BorderFactory.createEmptyBorder(22, 38, 28, 38));

        add(root);

        //  LOGO HEADER --------------------------------------------------------

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel logoLabel = new JLabel();
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        java.net.URL logoUrl =getClass().getResource("/images/palmguard-logo.png");
        
        if (logoUrl != null) {
            ImageIcon originalIcon =new ImageIcon(logoUrl);
            Image scaledLogo =originalIcon.getImage().getScaledInstance( 142, 138, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaledLogo));
        } else {
            logoLabel.setFont(new Font("Arial", Font.BOLD, 22));
        }

        // Application name
        JLabel titleLabel = new JLabel("PalmGuard");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));

        // Subtitle
        JLabel subtitleLabel = new JLabel("Date Palm Pest Management System");
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 13));

       

        headerPanel.add(logoLabel);
        headerPanel.add(Box.createVerticalStrut(3));
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(subtitleLabel);
        root.add(headerPanel, BorderLayout.NORTH);

        //  LOGIN FORM 
        JPanel formPanel = new JPanel(new GridLayout(2, 1, 0, 13));
        formPanel.setBorder( BorderFactory.createEmptyBorder(8, 8, 0, 8));

        emailField = new JTextField();
        passwordField = new JPasswordField();

    
        // Email
        JPanel emailPanel = new JPanel(new BorderLayout(0, 6));
        JLabel emailLabel = new JLabel("Email");

        emailPanel.add(emailLabel, BorderLayout.NORTH);

        emailPanel.add(emailField, BorderLayout.CENTER);

        // Password
        JPanel passwordPanel = new JPanel(new BorderLayout(0, 6));
        JLabel passwordLabel =new JLabel("Password");

        passwordPanel.add(passwordLabel, BorderLayout.NORTH);
        passwordPanel.add(passwordField, BorderLayout.CENTER);
        formPanel.add(emailPanel);
        formPanel.add(passwordPanel);
        root.add(formPanel, BorderLayout.CENTER);

        //LOGIN BUTTON ---------------------------------------------------------

        JButton loginButton = new JButton("Login");

        loginButton.setFont(new Font("Arial", Font.BOLD, 15));
        loginButton.setForeground(Color.WHITE);

        loginButton.setBorder(BorderFactory.createEmptyBorder(11, 24, 11, 24));
        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        buttonPanel.add(loginButton, BorderLayout.CENTER);
        root.add(buttonPanel, BorderLayout.SOUTH);

        // Login action
        loginButton.addActionListener(e -> login());

        // Press Enter to login
        getRootPane().setDefaultButton(loginButton);

        //window center
        setLocationRelativeTo(null);

        setVisible(true);
        PalmGuardTheme.apply(this);
        
    }

   

    //  LOGIN METHOD -----------------------------------------------------------

    private void login() {

        String email = emailField.getText().trim();

        String password =new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter both email and password.",
                    "Missing information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        UserQueries queries = new UserQueries();

        try {
              User user = queries.login(email, password);

            if (user != null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Welcome " + user.getUserName());

                //outomatic close the window when it is done
                dispose();

                OopProject.openDashboard(user);

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Incorrect email or password.",
                        "Login failed",
                        JOptionPane.ERROR_MESSAGE);
            }

        } finally {

            queries.close();
        }
    }
}

    }


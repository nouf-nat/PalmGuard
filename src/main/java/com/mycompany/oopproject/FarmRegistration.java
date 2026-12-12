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

public class FarmRegistration {

    //  MODEL ------------------------------------------------------------------
    private int farmID;
    private String registrationNumber;
    private Date registrationDate;
    private String registrationStatus;

    public FarmRegistration(int farmID, String number,
                            Date date, String status) {
        this.farmID = farmID;
        this.registrationNumber = number;
        this.registrationDate = date;
        this.registrationStatus = status;
    }

    public int getFarmID() { return farmID; }
    public void setFarmID(int id) { farmID = id; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String number) { registrationNumber = number; }

    public Date getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(Date date) { registrationDate = date; }

    public String getRegistrationStatus() { return registrationStatus; }
    public void setRegistrationStatus(String status) { registrationStatus = status; }

    //  QUERIES ----------------------------------------------------------------
    public static class RegistrationQueries {
        private Connection connection;

        public RegistrationQueries() {
            try {
                connection = Database.getConnection();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        public DefaultTableModel getAll() {
            DefaultTableModel model = new DefaultTableModel(
                new String[]{"Farm ID", "Registration Number",
                    "Registration Date", "Status"}, 0);

            try {
                PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM FARM_REGISTRATION");
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("FarmID"),
                        rs.getString("RegistrationNumber"),
                        rs.getDate("RegistrationDate"),
                        rs.getString("RegistrationStatus")
                    });
                }
                rs.close();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
            return model;
        }

        //add
        public void add(int farmID, String number, String date, String status) {
            String sql = "INSERT INTO FARM_REGISTRATION "
                + "(FarmID, RegistrationNumber, RegistrationDate, RegistrationStatus) "
                + "VALUES (?, ?, ?, ?)";

            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setInt(1, farmID);
                ps.setString(2, number);
                ps.setDate(3, Date.valueOf(date));
                ps.setString(4, status);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException | IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        //update
        public void update(int farmID, String number, String date, String status) {
            String sql = "UPDATE FARM_REGISTRATION SET RegistrationNumber=?, "
                + "RegistrationDate=?, RegistrationStatus=? WHERE FarmID=?";

            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setString(1, number);
                ps.setDate(2, Date.valueOf(date));
                ps.setString(3, status);
                ps.setInt(4, farmID);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException | IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        //delete
        public void delete(int farmID) {
            try {
                PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM FARM_REGISTRATION WHERE FarmID=?");
                ps.setInt(1, farmID);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }
    }

    // GUI ---------------------------------------------------------------------
    public static class RegistrationGUI extends JFrame {
        private JTable table;
        private JTextField farmID, number, date, status;
        private RegistrationQueries queries;

        public RegistrationGUI() {
            queries = new RegistrationQueries();

            setTitle("Farm Registration");
            setSize(950, 600);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout());

            JPanel panel = new JPanel(new GridLayout(2, 4, 5, 5));
            farmID = new JTextField();
            number = new JTextField();
            date = new JTextField();
            status = new JTextField();

            panel.add(new JLabel("Farm ID:")); panel.add(farmID);
            panel.add(new JLabel("Registration Number:")); panel.add(number);
            panel.add(new JLabel("Date (YYYY-MM-DD):")); panel.add(date);
            panel.add(new JLabel("Status:")); panel.add(status);
            add(panel, BorderLayout.NORTH);

            table = new JTable();

            table.setRowHeight(28);
            table.setFont(new Font("Arial", Font.PLAIN, 14));
            table.getTableHeader().setFont(
                    new Font("Arial", Font.BOLD, 14)
            );
            table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
            table.setFillsViewportHeight(true);
            add(new JScrollPane(table), BorderLayout.CENTER);

            JPanel buttons = new JPanel();
            JButton add = new JButton("Add");
            JButton update = new JButton("Update");
            JButton delete = new JButton("Delete");
            JButton refresh = new JButton("Refresh");
            buttons.add(add); buttons.add(update);
            buttons.add(delete); buttons.add(refresh);
            add(buttons, BorderLayout.SOUTH);

            add.addActionListener(e -> save(false));
            update.addActionListener(e -> save(true));
            delete.addActionListener(e -> delete());
            refresh.addActionListener(e -> refreshTable());

            table.getSelectionModel().addListSelectionListener(e -> {
                int r = table.getSelectedRow();
                if (r >= 0) {
                    farmID.setText(table.getValueAt(r, 0).toString());
                    number.setText(table.getValueAt(r, 1).toString());
                    date.setText(table.getValueAt(r, 2).toString());
                    status.setText(table.getValueAt(r, 3).toString());
                }
            });

            refreshTable();
            setLocationRelativeTo(null);
            setVisible(true);
            PalmGuardTheme.apply(this);
        }

        private void save(boolean update) {
            try {
                int id = Integer.parseInt(farmID.getText());
                if (update)
                    queries.update(id, number.getText(), date.getText(), status.getText());
                else
                    queries.add(id, number.getText(), date.getText(), status.getText());
                refreshTable();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Farm ID must be a number.");
            }
        }

        private void delete() {
            try {
                queries.delete(Integer.parseInt(farmID.getText()));
                refreshTable();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Enter Farm ID.");
            }
        }

        private void refreshTable() {
            table.setModel(queries.getAll());
        }
    }
}

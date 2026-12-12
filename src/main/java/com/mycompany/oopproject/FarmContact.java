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

public class FarmContact {

    // MODEL --------------------------------------------------------------------
    private int farmID;
    private String contactNumber;

    public FarmContact(int farmID, String contactNumber) {
        this.farmID = farmID;
        this.contactNumber = contactNumber;
    }

    public int getFarmID() { return farmID; }
    public void setFarmID(int id) { farmID = id; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String number) { contactNumber = number; }

    //  QUERIES------------------------------------------------------------------
    public static class ContactQueries {
        private Connection connection;

        public ContactQueries() {
            try {
                connection = Database.getConnection();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        public DefaultTableModel getAll() {
            DefaultTableModel model = new DefaultTableModel(
                new String[]{"Farm ID", "Contact Number"}, 0);

            try {
                PreparedStatement ps = connection.prepareStatement("SELECT * FROM FARM_CONTACT");
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("FarmID"),
                        rs.getString("ContactNumber")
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
        public void add(int farmID, String number) {
            String sql = "INSERT INTO FARM_CONTACT (FarmID, ContactNumber) VALUES (?, ?)";
            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setInt(1, farmID);
                ps.setString(2, number);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        //update
        public void update(int oldFarmID, String oldNumber,int newFarmID, String newNumber) {
            String sql = "UPDATE FARM_CONTACT SET FarmID=?, ContactNumber=? "+ "WHERE FarmID=? AND ContactNumber=?";
            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setInt(1, newFarmID);
                ps.setString(2, newNumber);
                ps.setInt(3, oldFarmID);
                ps.setString(4, oldNumber);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        //delete
        public void delete(int farmID, String number) {
            String sql = "DELETE FROM FARM_CONTACT "+ "WHERE FarmID=? AND ContactNumber=?";
            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setInt(1, farmID);
                ps.setString(2, number);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }
        
        public void close() {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    //  GUI---------------------------------------------------------------------
    public static class ContactGUI extends JFrame {
        private JTable table;
        private JTextField farmID, number;
        private ContactQueries queries;

        public ContactGUI() {
            queries = new ContactQueries();

            setTitle("Farm Contacts");
            setSize(650, 600);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout());

            JPanel panel = new JPanel(new GridLayout(1, 4));
            farmID = new JTextField();
            number = new JTextField();

            panel.add(new JLabel("Farm ID:")); panel.add(farmID);
            panel.add(new JLabel("Contact Number:")); panel.add(number);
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
                if (update) {
                    int r = table.getSelectedRow();
                    if (r < 0) return;
                    int oldID = Integer.parseInt(table.getValueAt(r, 0).toString());
                    String oldNumber = table.getValueAt(r, 1).toString();
                    queries.update(oldID, oldNumber, id, number.getText());
                } else {
                    queries.add(id, number.getText());
                }
                refreshTable();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Farm ID must be a number.");
            }
        }

        private void delete() {
            int r = table.getSelectedRow();
            if (r >= 0) {
                int id = Integer.parseInt(table.getValueAt(r, 0).toString());
                String n = table.getValueAt(r, 1).toString();
                queries.delete(id, n);
                refreshTable();
            }
        }

        private void refreshTable() {
            table.setModel(queries.getAll());
        }
    }
}

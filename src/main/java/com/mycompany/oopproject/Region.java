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

public class Region {

    // MODEL --------------------------------------------------------------------
    private int regionID;
    private String regionName;

    public Region(int regionID, String regionName) {
        this.regionID = regionID;
        this.regionName = regionName;
    }

    public int getRegionID() { return regionID; }
    public void setRegionID(int id) { regionID = id; }

    public String getRegionName() { return regionName; }
    public void setRegionName(String name) { regionName = name; }

    //  QUERIES ------------------------------------------------------------------
    public static class RegionQueries {
        private Connection connection;

        public RegionQueries() {
            try {
                connection = Database.getConnection();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        public DefaultTableModel getAllRegions() {
            DefaultTableModel model = new DefaultTableModel(
                new String[]{"Region ID", "Region Name"}, 0);

            String sql = "SELECT * FROM REGION";

            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("RegionID"),
                        rs.getString("RegionName")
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
        public void addRegion(String name) {
            String sql = "INSERT INTO REGION (RegionName) VALUES (?)";
            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setString(1, name);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        //update
        public void updateRegion(int id, String name) {
            String sql = "UPDATE REGION SET RegionName=? WHERE RegionID=?";
            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setString(1, name);
                ps.setInt(2, id);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        //delete
        public void deleteRegion(int id) {
            String sql = "DELETE FROM REGION WHERE RegionID=?";
            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setInt(1, id);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                    "Cannot delete this region if farms use it.\n" + e.getMessage());
            }
        }

        public void close() {
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // GUI ---------------------------------------------------------------------
    public static class RegionGUI extends JFrame {
        private JTable table;
        private JTextField nameField;
        private RegionQueries queries;

        public RegionGUI() {
            queries = new RegionQueries();

            setTitle("Region Management");
            setSize(950, 600);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout());

            JPanel top = new JPanel(new GridLayout(1, 2));
            nameField = new JTextField();
            top.add(new JLabel("Region Name:"));
            top.add(nameField);
            add(top, BorderLayout.NORTH);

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

            buttons.add(add);
            buttons.add(update);
            buttons.add(delete);
            buttons.add(refresh);
            add(buttons, BorderLayout.SOUTH);

            add.addActionListener(e -> {
                if (!nameField.getText().trim().isEmpty()) {
                    queries.addRegion(nameField.getText().trim());
                    refreshTable();
                }
            });

            update.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    int id = (int) table.getValueAt(row, 0);
                    queries.updateRegion(id, nameField.getText().trim());
                    refreshTable();
                }
            });

            delete.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    int id = (int) table.getValueAt(row, 0);
                    queries.deleteRegion(id);
                    refreshTable();
                }
            });

            refresh.addActionListener(e -> refreshTable());

            table.getSelectionModel().addListSelectionListener(e -> {
                int row = table.getSelectedRow();
                if (row >= 0)
                    nameField.setText(table.getValueAt(row, 1).toString());
            });

            refreshTable();
            setLocationRelativeTo(null);
            setVisible(true);
            PalmGuardTheme.apply(this);
        }

        private void refreshTable() {
            table.setModel(queries.getAllRegions());
        }
    }
}

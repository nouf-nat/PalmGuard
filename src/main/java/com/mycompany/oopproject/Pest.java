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

public class Pest {

    //  MODEL ------------------------------------------------------------------
    private int pestID;
    private String pestName;
    private String pestType;

    public Pest(int pestID, String pestName, String pestType) {
        this.pestID = pestID;
        this.pestName = pestName;
        this.pestType = pestType;
    }

    public int getPestID() { return pestID; }
    public void setPestID(int id) { pestID = id; }

    public String getPestName() { return pestName; }
    public void setPestName(String name) { pestName = name; }

    public String getPestType() { return pestType; }
    public void setPestType(String type) { pestType = type; }

    // SUBCLASS EXAMPLE --------------------------------------------------------
    public static class SpecialPest extends Pest {
        private String description;

        public SpecialPest(int id, String name, String type, String description) {
            super(id, name, type);
            this.description = description;
        }

        public String getDescription() { return description; }
        public void setDescription(String description) {
            this.description = description;
        }
    }

    // QUERIES -----------------------------------------------------------------
    public static class PestQueries {
        private Connection connection;

        public PestQueries() {
            try {
                connection = Database.getConnection();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        public DefaultTableModel getAll() {
            DefaultTableModel model = new DefaultTableModel(
                new String[]{"Pest ID", "Pest Name", "Pest Type"}, 0);

            try {
                PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM PEST");
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("PestID"),
                        rs.getString("PestName"),
                        rs.getString("PestType")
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
        public void add(String name, String type) {
            try {
                PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO PEST (PestName, PestType) VALUES (?, ?)");
                ps.setString(1, name);
                ps.setString(2, type);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        //update
        public void update(int id, String name, String type) {
            try {
                PreparedStatement ps = connection.prepareStatement(
                    "UPDATE PEST SET PestName=?, PestType=? WHERE PestID=?");
                ps.setString(1, name);
                ps.setString(2, type);
                ps.setInt(3, id);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        //delete
        public void delete(int id) {
            try {
                PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM PEST WHERE PestID=?");
                ps.setInt(1, id);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                    "Cannot delete pest if damage reports refer to it.\n" + e.getMessage());
            }
        }
    }

    // GUI ---------------------------------------------------------------------
    public static class PestGUI extends JFrame {
        private JTable table;
        private JTextField name, type;
        private PestQueries queries;

        public PestGUI() {
            queries = new PestQueries();

            setTitle("Pest Management");
            setSize(950, 600);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout());

            JPanel panel = new JPanel(new GridLayout(1, 4));
            name = new JTextField();
            type = new JTextField();
            panel.add(new JLabel("Pest Name:")); panel.add(name);
            panel.add(new JLabel("Pest Type:")); panel.add(type);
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
                    name.setText(table.getValueAt(r, 1).toString());
                    type.setText(table.getValueAt(r, 2).toString());
                }
            });

            refreshTable();
            setLocationRelativeTo(null);
            setVisible(true);
            PalmGuardTheme.apply(this);
        }

        private void save(boolean update) {
            if (update) {
                int r = table.getSelectedRow();
                if (r < 0) return;
                int id = Integer.parseInt(table.getValueAt(r, 0).toString());
                queries.update(id, name.getText(), type.getText());
            } else {
                queries.add(name.getText(), type.getText());
            }
            refreshTable();
        }

        private void delete() {
            int r = table.getSelectedRow();
            if (r >= 0) {
                queries.delete(Integer.parseInt(table.getValueAt(r, 0).toString()));
                refreshTable();
            }
        }

        private void refreshTable() {
            table.setModel(queries.getAll());
        }
    }
}

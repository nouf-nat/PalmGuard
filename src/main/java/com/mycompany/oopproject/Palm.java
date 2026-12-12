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

public class Palm implements java.io.Serializable {

    //  MODEL ------------------------------------------------------------------
    private int palmID;
    private String varietyName;
    private int plantingYear;
    private int farmID;

    public Palm(int palmID, String varietyName, int plantingYear, int farmID) {
        this.palmID = palmID;
        this.varietyName = varietyName;
        this.plantingYear = plantingYear;
        this.farmID = farmID;
    }

    public int getPalmID() { return palmID; }
    public void setPalmID(int id) { palmID = id; }

    public String getVarietyName() { return varietyName; }
    public void setVarietyName(String name) { varietyName = name; }

    public int getPlantingYear() { return plantingYear; }
    public void setPlantingYear(int year) { plantingYear = year; }

    public int getFarmID() { return farmID; }
    public void setFarmID(int id) { farmID = id; }

    // QUERIES -----------------------------------------------------------------
    public static class PalmQueries {
        private Connection connection;

        public PalmQueries() {
            try {
                connection = Database.getConnection();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        public DefaultTableModel getAll() {
            DefaultTableModel model = new DefaultTableModel(
                new String[]{"Palm ID", "Variety", "Planting Year", "Farm ID"}, 0);

            try {
                PreparedStatement ps = connection.prepareStatement("SELECT * FROM PALM");
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("PalmID"),
                        rs.getString("VarietyName"),
                        rs.getInt("PlantingYear"),
                        rs.getInt("FarmID")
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
        public void add(String variety, int year, int farmID) {
            String sql = "INSERT INTO PALM (VarietyName, PlantingYear, FarmID) "+ "VALUES (?, ?, ?)";
            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setString(1, variety);
                ps.setInt(2, year);
                ps.setInt(3, farmID);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        //update
        public void update(int id, String variety, int year, int farmID) {
            String sql = "UPDATE PALM SET VarietyName=?, PlantingYear=?, "+ "FarmID=? WHERE PalmID=?";
            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setString(1, variety);
                ps.setInt(2, year);
                ps.setInt(3, farmID);
                ps.setInt(4, id);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        //delete
        public void delete(int id) {
            try {
                PreparedStatement ps = connection.prepareStatement("DELETE FROM PALM WHERE PalmID=?");
                ps.setInt(1, id);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                    "Cannot delete palm while it has related inspections.\n" + e.getMessage());
            }
        }

        public DefaultTableModel getPalmsWithAge() {
            DefaultTableModel model = new DefaultTableModel(
                new String[]{"Palm ID", "Variety", "Planting Year", "Age"}, 0);

            try {
                PreparedStatement ps = connection.prepareStatement("SELECT * FROM PALM_WITH_AGE");
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("PalmID"),
                        rs.getString("VarietyName"),
                        rs.getInt("PlantingYear"),
                        rs.getInt("PalmAge")
                    });
                }
                rs.close();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
            return model;
        }
    }

    // GUI-----------------------------------------------------------
    public static class PalmGUI extends JFrame {
        private JTable table;
        private JTextField variety, year, farmID;
        private PalmQueries queries;

        public PalmGUI() {
            queries = new PalmQueries();

            setTitle("Palm Management");
            setSize(950, 600);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout());

            JPanel panel = new JPanel(new GridLayout(1, 6));
            variety = new JTextField();
            year = new JTextField();
            farmID = new JTextField();

            panel.add(new JLabel("Variety:")); panel.add(variety);
            panel.add(new JLabel("Planting Year:")); panel.add(year);
            panel.add(new JLabel("Farm ID:")); panel.add(farmID);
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
            JButton age = new JButton("Show Age");

            buttons.add(add); buttons.add(update);
            buttons.add(delete); buttons.add(refresh); buttons.add(age);
            add(buttons, BorderLayout.SOUTH);

            JButton export = new JButton("Export");
            JButton importBtn = new JButton("Import");
            buttons.add(export);
            buttons.add(importBtn);
            export.addActionListener(e -> DataIO.exportPalms(this, table));
            
            importBtn.addActionListener(e -> {
                boolean imported = DataIO.importPalms(this);

                if (imported) {
                    refreshTable();
                }
            });

            add.addActionListener(e -> save(false));
            update.addActionListener(e -> save(true));
            delete.addActionListener(e -> delete());
            refresh.addActionListener(e -> refreshTable());
            age.addActionListener(e -> table.setModel(queries.getPalmsWithAge()));

            table.getSelectionModel().addListSelectionListener(e -> {
                int r = table.getSelectedRow();
                if (r >= 0 && table.getColumnCount() >= 4) {
                    variety.setText(table.getValueAt(r, 1).toString());
                    year.setText(table.getValueAt(r, 2).toString());
                    if (table.getColumnName(3).equals("Farm ID"))
                        farmID.setText(table.getValueAt(r, 3).toString());
                }
            });

            refreshTable();
            setLocationRelativeTo(null);
            setVisible(true);
            PalmGuardTheme.apply(this);
        }

        private void save(boolean update) {
            try {
                int y = Integer.parseInt(year.getText());
                int f = Integer.parseInt(farmID.getText());

                if (update) {
                    int r = table.getSelectedRow();
                    if (r < 0) return;
                    int id = Integer.parseInt(table.getValueAt(r, 0).toString());
                    queries.update(id, variety.getText(), y, f);
                } else {
                    queries.add(variety.getText(), y, f);
                }
                refreshTable();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Enter valid year and Farm ID.");
            }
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

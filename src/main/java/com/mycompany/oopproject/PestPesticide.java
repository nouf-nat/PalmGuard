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

public class PestPesticide {

    //  MODEL -------------------------------------------------------------
    private int pestID;
    private int pesticideID;

    public PestPesticide(int pestID, int pesticideID) {
        this.pestID = pestID;
        this.pesticideID = pesticideID;
    }

    public int getPestID() { return pestID; }
    public void setPestID(int id) { pestID = id; }

    public int getPesticideID() { return pesticideID; }
    public void setPesticideID(int id) { pesticideID = id; }

    // QUERIES -----------------------------------------------------------------
    public static class PestPesticideQueries {
        private Connection connection;

        public PestPesticideQueries() {
            try {
                connection = Database.getConnection();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        public DefaultTableModel getAll() {
            DefaultTableModel model = new DefaultTableModel(
                new String[]{"Pest ID", "Pesticide ID"}, 0);

            try {
                PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM PEST_PESTICIDE");
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("PestID"),
                        rs.getInt("PesticideID")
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

        public void add(int pestID, int pesticideID) {
            String sql = "INSERT INTO PEST_PESTICIDE (PestID, PesticideID) "
                       + "VALUES (?, ?)";
            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setInt(1, pestID);
                ps.setInt(2, pesticideID);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        //delete
        public void delete(int pestID, int pesticideID) {
            String sql = "DELETE FROM PEST_PESTICIDE "+ "WHERE PestID=? AND PesticideID=?";
            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setInt(1, pestID);
                ps.setInt(2, pesticideID);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }
    }

    // GUI ----------------------------------------------------------------
    public static class PestPesticideGUI extends JFrame {
        private JTable table;
        private JTextField pestID, pesticideID;
        private PestPesticideQueries queries;

        public PestPesticideGUI() {
            queries = new PestPesticideQueries();

            setTitle("Pest - Pesticide Relationship");
            setSize(950, 600);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout());

            JPanel panel = new JPanel(new GridLayout(1, 4));
            pestID = new JTextField();
            pesticideID = new JTextField();

            panel.add(new JLabel("Pest ID:")); panel.add(pestID);
            panel.add(new JLabel("Pesticide ID:")); panel.add(pesticideID);
            add(panel, BorderLayout.NORTH);

            table = new JTable();
            add(new JScrollPane(table), BorderLayout.CENTER);

            JPanel buttons = new JPanel();
            JButton add = new JButton("Add");
            JButton delete = new JButton("Delete");
            JButton refresh = new JButton("Refresh");
            buttons.add(add); buttons.add(delete); buttons.add(refresh);
            add(buttons, BorderLayout.SOUTH);

            add.addActionListener(e -> addLink());
            delete.addActionListener(e -> deleteLink());
            refresh.addActionListener(e -> refreshTable());

            table.getSelectionModel().addListSelectionListener(e -> {
                int r = table.getSelectedRow();
                if (r >= 0) {
                    pestID.setText(table.getValueAt(r, 0).toString());
                    pesticideID.setText(table.getValueAt(r, 1).toString());
                }
            });

            refreshTable();
            setLocationRelativeTo(null);
            setVisible(true);
            PalmGuardTheme.apply(this);
        }

        private void addLink() {
            try {
                queries.add(Integer.parseInt(pestID.getText()),Integer.parseInt(pesticideID.getText()));
                refreshTable();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Enter valid IDs.");
            }
        }

        private void deleteLink() {
            try {
                queries.delete(Integer.parseInt(pestID.getText()),Integer.parseInt(pesticideID.getText()));
                refreshTable();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Enter valid IDs.");
            }
        }

        private void refreshTable() {
            table.setModel(queries.getAll());
        }
    }
}

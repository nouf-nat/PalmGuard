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

public class Pesticide {

    //  MODEL ---------------------------------------------------------------------
    private int pesticideID;
    private String pesticideName;
    private String pesticideType;

    public Pesticide(int id, String name, String type) {
        pesticideID = id;
        pesticideName = name;
        pesticideType = type;
    }

    public int getPesticideID() { return pesticideID; }
    public void setPesticideID(int id) { pesticideID = id; }

    public String getPesticideName() { return pesticideName; }
    public void setPesticideName(String name) { pesticideName = name; }

    public String getPesticideType() { return pesticideType; }
    public void setPesticideType(String type) { pesticideType = type; }

    // SUBCLASS EXAMPLE --------------------------------------------------------
    public static class SpecialPesticide extends Pesticide {
        private String description;

        public SpecialPesticide(int id, String name, String type, String description) {
            super(id, name, type);
            this.description = description;
        }

        public String getDescription() { return description; }
        public void setDescription(String description) {
            this.description = description;
        }
    }

    //  QUERIES -----------------------------------------------------------------------------
    public static class PesticideQueries {
        private Connection connection;

        public PesticideQueries() {
            try {
                connection = Database.getConnection();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        public DefaultTableModel getAll() {
            DefaultTableModel model = new DefaultTableModel(
                new String[]{"Pesticide ID", "Pesticide Name", "Pesticide Type"}, 0);

            try {
                PreparedStatement ps = connection.prepareStatement("SELECT * FROM PESTICIDE");
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("PesticideID"),
                        rs.getString("PesticideName"),
                        rs.getString("PesticideType")
                    });
                }
                rs.close();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
            return model;
        }

        public void add(String name, String type) {
            try {
                PreparedStatement ps = connection.prepareStatement("INSERT INTO PESTICIDE (PesticideName, PesticideType) VALUES (?, ?)");
                ps.setString(1, name);
                ps.setString(2, type);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        public void update(int id, String name, String type) {
            try {
                PreparedStatement ps = connection.prepareStatement( "UPDATE PESTICIDE SET PesticideName=?, PesticideType=? "+ "WHERE PesticideID=?");
                ps.setString(1, name);
                ps.setString(2, type);
                ps.setInt(3, id);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        public void delete(int id) {
            try {
                PreparedStatement ps = connection.prepareStatement("DELETE FROM PESTICIDE WHERE PesticideID=?");
                ps.setInt(1, id);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,"Cannot delete pesticide while it is linked to pests.\n" + e.getMessage());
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

    //  GUI -----------------------------------------------------------------
    public static class PesticideGUI extends JFrame {
        private JTable table;
        private JTextField name, type;
        private PesticideQueries queries;

        public PesticideGUI() {
            queries = new PesticideQueries();

            setTitle("Pesticide Management");
            setSize(950, 600);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout());

            JPanel panel = new JPanel(new GridLayout(1, 4));
            name = new JTextField();
            type = new JTextField();
            panel.add(new JLabel("Pesticide Name:")); panel.add(name);
            panel.add(new JLabel("Pesticide Type:")); panel.add(type);
            add(panel, BorderLayout.NORTH);

            table = new JTable();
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

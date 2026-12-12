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

public class Inspection {

    // MODEL -------------------------------------------------------------------
    private int inspectionID;
    private Date inspectionDate;
    private String notes;
    private int userID;
    private int palmID;

    public Inspection(int id, Date date, String notes, int userID, int palmID) {
        inspectionID = id;
        inspectionDate = date;
        this.notes = notes;
        this.userID = userID;
        this.palmID = palmID;
    }

    public int getInspectionID() { return inspectionID; }
    public void setInspectionID(int id) { inspectionID = id; }

    public Date getInspectionDate() { return inspectionDate; }
    public void setInspectionDate(Date date) { inspectionDate = date; }

    public String getNotes() { return notes; }
    public void setNotes(String value) { notes = value; }

    public int getUserID() { return userID; }
    public void setUserID(int id) { userID = id; }

    public int getPalmID() { return palmID; }
    public void setPalmID(int id) { palmID = id; }

    // QUERIES -----------------------------------------------------------------
    public static class InspectionQueries {
        private Connection connection;

        public InspectionQueries() {
            try {
                connection = Database.getConnection();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        public DefaultTableModel getAll() {
            DefaultTableModel model = new DefaultTableModel(
                new String[]{"Inspection ID", "Date", "Notes", "User ID", "Palm ID"}, 0); //The number of rows in the table at the beginning is zero

            try {
                PreparedStatement ps = connection.prepareStatement("SELECT * FROM INSPECTION");
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("InspectionID"),
                        rs.getDate("InspectionDate"),
                        rs.getString("Notes"),
                        rs.getInt("UserID"),
                        rs.getInt("PalmID")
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
        public void add(String date, String notes, int userID, int palmID) {
            String sql = "INSERT INTO INSPECTION "+ "(InspectionDate, Notes, UserID, PalmID) VALUES (?, ?, ?, ?)";
            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setDate(1, Date.valueOf(date));
                ps.setString(2, notes);
                ps.setInt(3, userID);
                ps.setInt(4, palmID);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException | IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }
        
        //update
        public void update(int id, String date, String notes,int userID, int palmID) {
            String sql = "UPDATE INSPECTION SET InspectionDate=?, Notes=?,"+ "UserID=?, PalmID=? WHERE InspectionID=?";
            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setDate(1, Date.valueOf(date));
                ps.setString(2, notes);
                ps.setInt(3, userID);
                ps.setInt(4, palmID);
                ps.setInt(5, id);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException | IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }
        
        //delete
        public void delete(int id) {
            try {
                PreparedStatement ps = connection.prepareStatement("DELETE FROM INSPECTION WHERE InspectionID=?");
                ps.setInt(1, id);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,"Cannot delete inspection if damage reports refer to it.\n" + e.getMessage());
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

    //  GUI --------------------------------------------------------------------
    public static class InspectionGUI extends JFrame {
        private JTable table;
        private JTextField date, notes, userID, palmID;
        private InspectionQueries queries;

        public InspectionGUI() {
            queries = new InspectionQueries();

            setTitle("Inspection Management");
            setSize(950, 600);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout());

            JPanel panel = new JPanel(new GridLayout(2, 4, 5, 5));
            date = new JTextField();
            notes = new JTextField();
            userID = new JTextField();
            palmID = new JTextField();

            panel.add(new JLabel("Date (YYYY-MM-DD):")); panel.add(date);
            panel.add(new JLabel("Notes:")); panel.add(notes);
            panel.add(new JLabel("User ID:")); panel.add(userID);
            panel.add(new JLabel("Palm ID:")); panel.add(palmID);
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
                    date.setText(table.getValueAt(r, 1).toString());
                    notes.setText(table.getValueAt(r, 2) == null ? "" :table.getValueAt(r, 2).toString());
                    userID.setText(table.getValueAt(r, 3).toString());
                    palmID.setText(table.getValueAt(r, 4).toString());
                }
            });

            refreshTable();
            setLocationRelativeTo(null);
            setVisible(true);
            PalmGuardTheme.apply(this);
        }
        
        //save
        private void save(boolean update) {
            try {
                int u = Integer.parseInt(userID.getText());
                int p = Integer.parseInt(palmID.getText());

                if (update) {
                    int r = table.getSelectedRow();
                    if (r < 0) return;
                    int id = Integer.parseInt(table.getValueAt(r, 0).toString());
                    queries.update(id, date.getText(), notes.getText(), u, p);
                } else {
                    queries.add(date.getText(), notes.getText(), u, p);
                }
                refreshTable();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "User ID and Palm ID must be numbers.");
            }
        }
        
        //delete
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

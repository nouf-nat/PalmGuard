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

public class DamageReport {

    // MODEL ------------------------------------------------------------------
    private int reportID;
    private String damageName;
    private Date reportDate;
    private String severityLevel;
    private int palmID;
    private int pestID;
    private int inspectionID;

    public DamageReport(int id, String name, Date date, String severity,
                        int palmID, int pestID, int inspectionID) {
        reportID = id;
        damageName = name;
        reportDate = date;
        severityLevel = severity;
        this.palmID = palmID;
        this.pestID = pestID;
        this.inspectionID = inspectionID;
    }

    public int getReportID() { return reportID; }
    public void setReportID(int id) { reportID = id; }

    public String getDamageName() { return damageName; }
    public void setDamageName(String name) { damageName = name; }

    public Date getReportDate() { return reportDate; }
    public void setReportDate(Date date) { reportDate = date; }

    public String getSeverityLevel() { return severityLevel; }
    public void setSeverityLevel(String value) { severityLevel = value; }

    public int getPalmID() { return palmID; }
    public void setPalmID(int id) { palmID = id; }

    public int getPestID() { return pestID; }
    public void setPestID(int id) { pestID = id; }

    public int getInspectionID() { return inspectionID; }
    public void setInspectionID(int id) { inspectionID = id; }

    // QUERIES -----------------------------------------------------------------
    public static class DamageReportQueries {
        private Connection connection;

        public DamageReportQueries() {
            try {
                connection = Database.getConnection();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        public DefaultTableModel getAll() {
            DefaultTableModel model = new DefaultTableModel(
                new String[]{"Report ID", "Damage Name", "Date",
                    "Severity", "Palm ID", "Pest ID", "Inspection ID"}, 0);

            try {
                PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM DAMAGE_REPORT");
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("ReportID"),
                        rs.getString("DamageName"),
                        rs.getDate("ReportDate"),
                        rs.getString("SeverityLevel"),
                        rs.getInt("PalmID"),
                        rs.getInt("PestID"),
                        rs.getInt("InspectionID")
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
        public void add(String name, String date, String severity,
                        int palmID, int pestID, int inspectionID) {
            String sql = "INSERT INTO DAMAGE_REPORT "+ "(DamageName, ReportDate, SeverityLevel, PalmID, PestID, InspectionID) "+ "VALUES (?, ?, ?, ?, ?, ?)";

            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setString(1, name);
                ps.setDate(2, Date.valueOf(date));
                ps.setString(3, severity);
                ps.setInt(4, palmID);
                ps.setInt(5, pestID);
                ps.setInt(6, inspectionID);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException | IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null,
                    "Could not add report. Check IDs, date, severity and inspection palm.\n"
                    + e.getMessage());
            }
        }

        //update
        public void update(int id, String name, String date, String severity,
                           int palmID, int pestID, int inspectionID) {
            String sql = "UPDATE DAMAGE_REPORT SET DamageName=?, ReportDate=?, "
                + "SeverityLevel=?, PalmID=?, PestID=?, InspectionID=? "
                + "WHERE ReportID=?";

            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setString(1, name);
                ps.setDate(2, Date.valueOf(date));
                ps.setString(3, severity);
                ps.setInt(4, palmID);
                ps.setInt(5, pestID);
                ps.setInt(6, inspectionID);
                ps.setInt(7, id);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException | IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        //delete
        public void delete(int id) {
            try {
                PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM DAMAGE_REPORT WHERE ReportID=?");
                ps.setInt(1, id);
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

    //  GUI -------------------------------------------------------------------
    public static class DamageReportGUI extends JFrame {
        private JTable table;
        private JTextField name, date, severity, palmID, pestID, inspectionID;
        private DamageReportQueries queries;

        public DamageReportGUI() {
            queries = new DamageReportQueries();

            setTitle("Damage Report Management");
            setSize(1000, 650);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout());

            JPanel panel = new JPanel(new GridLayout(3, 4, 5, 5));

            name = new JTextField();
            date = new JTextField();
            severity = new JTextField();
            palmID = new JTextField();
            pestID = new JTextField();
            inspectionID = new JTextField();

            panel.add(new JLabel("Damage Name:")); panel.add(name);
            panel.add(new JLabel("Date (YYYY-MM-DD):")); panel.add(date);
            panel.add(new JLabel("Severity:")); panel.add(severity);
            panel.add(new JLabel("Palm ID:")); panel.add(palmID);
            panel.add(new JLabel("Pest ID:")); panel.add(pestID);
            panel.add(new JLabel("Inspection ID:")); panel.add(inspectionID);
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
                    date.setText(table.getValueAt(r, 2).toString());
                    severity.setText(table.getValueAt(r, 3).toString());
                    palmID.setText(table.getValueAt(r, 4).toString());
                    pestID.setText(table.getValueAt(r, 5).toString());
                    inspectionID.setText(table.getValueAt(r, 6).toString());
                }
            });

            refreshTable();
            setLocationRelativeTo(null);
            setVisible(true);
            PalmGuardTheme.apply(this);
        }

        private void save(boolean update) {
            try {
                int p = Integer.parseInt(palmID.getText());
                int pe = Integer.parseInt(pestID.getText());
                int i = Integer.parseInt(inspectionID.getText());

                if (update) {
                    int r = table.getSelectedRow();
                    if (r < 0) return;
                    int id = Integer.parseInt(table.getValueAt(r, 0).toString());

                    queries.update(id, name.getText(), date.getText(),
                        severity.getText(), p, pe, i);
                } else {
                    queries.add(name.getText(), date.getText(),
                        severity.getText(), p, pe, i);
                }
                refreshTable();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "IDs must be numbers.");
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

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

public class Treatment {

    //  MODEL------------------------------------------------------------------- 
    private int reportID;
    private int treatmentNo;
    private String treatmentMethod;
    private Date treatmentDate;
    private String treatmentStatus;

    public Treatment(int reportID, int treatmentNo, String method,
                     Date date, String status) {
        this.reportID = reportID;
        this.treatmentNo = treatmentNo;
        treatmentMethod = method;
        treatmentDate = date;
        treatmentStatus = status;
    }

    public int getReportID() { return reportID; }
    public void setReportID(int id) { reportID = id; }

    public int getTreatmentNo() { return treatmentNo; }
    public void setTreatmentNo(int no) { treatmentNo = no; }

    public String getTreatmentMethod() { return treatmentMethod; }
    public void setTreatmentMethod(String method) { treatmentMethod = method; }

    public Date getTreatmentDate() { return treatmentDate; }
    public void setTreatmentDate(Date date) { treatmentDate = date; }

    public String getTreatmentStatus() { return treatmentStatus; }
    public void setTreatmentStatus(String status) { treatmentStatus = status; }

    //  QUERIES ----------------------------------------------------------------
    public static class TreatmentQueries {
        private Connection connection;

        public TreatmentQueries() {
            try {
                connection = Database.getConnection();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        public DefaultTableModel getAll() {
            DefaultTableModel model = new DefaultTableModel(
                new String[]{"Report ID", "Treatment No", "Method","Date", "Status"}, 0);

            try {
                PreparedStatement ps = connection.prepareStatement("SELECT * FROM TREATMENT");
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("ReportID"),
                        rs.getInt("TreatmentNo"),
                        rs.getString("TreatmentMethod"),
                        rs.getDate("TreatmentDate"),
                        rs.getString("TreatmentStatus")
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
        public void add(int reportID, int no, String method,String date, String status) {
            String sql = "INSERT INTO TREATMENT "+ "(ReportID, TreatmentNo, TreatmentMethod, TreatmentDate, TreatmentStatus) "+ "VALUES (?, ?, ?, ?, ?)";

            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setInt(1, reportID);
                ps.setInt(2, no);
                ps.setString(3, method);
                ps.setDate(4, Date.valueOf(date));
                ps.setString(5, status);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException | IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        //update
        public void update(int oldReportID, int oldNo,int reportID, int no, String method,String date, String status) {
            String sql = "UPDATE TREATMENT SET ReportID=?, TreatmentNo=?, "+ "TreatmentMethod=?, TreatmentDate=?, TreatmentStatus=? "+ "WHERE ReportID=? AND TreatmentNo=?";

            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setInt(1, reportID);
                ps.setInt(2, no);
                ps.setString(3, method);
                ps.setDate(4, Date.valueOf(date));
                ps.setString(5, status);
                ps.setInt(6, oldReportID);
                ps.setInt(7, oldNo);
                ps.executeUpdate();
                ps.close();
            } catch (SQLException | IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        //delete
        public void delete(int reportID, int no) {
            String sql = "DELETE FROM TREATMENT WHERE ReportID=? AND TreatmentNo=?";
            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setInt(1, reportID);
                ps.setInt(2, no);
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

    //  GUI --------------------------------------------------------------------
    public static class TreatmentGUI extends JFrame {
        private JTable table;
        private JTextField reportID, treatmentNo, method, date, status;
        private TreatmentQueries queries;

        public TreatmentGUI() {
            queries = new TreatmentQueries();

            setTitle("Treatment Management");
            setSize(650, 600);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout());

            JPanel panel = new JPanel(new GridLayout(2, 5, 5, 5));
            reportID = new JTextField();
            treatmentNo = new JTextField();
            method = new JTextField();
            date = new JTextField();
            status = new JTextField();

            panel.add(new JLabel("Report ID:")); panel.add(reportID);
            panel.add(new JLabel("Treatment No:")); panel.add(treatmentNo);
            panel.add(new JLabel("Method:")); panel.add(method);
            panel.add(new JLabel("Date (YYYY-MM-DD):")); panel.add(date);
            panel.add(new JLabel("Status:")); panel.add(status);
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
                    reportID.setText(table.getValueAt(r, 0).toString());
                    treatmentNo.setText(table.getValueAt(r, 1).toString());
                    method.setText(table.getValueAt(r, 2).toString());
                    date.setText(table.getValueAt(r, 3).toString());
                    status.setText(table.getValueAt(r, 4).toString());
                }
            });

            refreshTable();
            setLocationRelativeTo(null);
            setVisible(true);
            PalmGuardTheme.apply(this);
        }

        private void save(boolean update) {
            try {
                int rid = Integer.parseInt(reportID.getText());
                int no = Integer.parseInt(treatmentNo.getText());

                if (update) {
                    int r = table.getSelectedRow();
                    if (r < 0) return;
                    int oldRID = Integer.parseInt(table.getValueAt(r, 0).toString());
                    int oldNo = Integer.parseInt(table.getValueAt(r, 1).toString());

                    queries.update(oldRID, oldNo, rid, no,
                        method.getText(), date.getText(), status.getText());
                } else {
                    queries.add(rid, no, method.getText(),
                        date.getText(), status.getText());
                }
                refreshTable();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "IDs must be numbers.");
            }
        }

        private void delete() {
            int r = table.getSelectedRow();
            if (r >= 0) {
                int rid = Integer.parseInt(table.getValueAt(r, 0).toString());
                int no = Integer.parseInt(table.getValueAt(r, 1).toString());
                queries.delete(rid, no);
                refreshTable();
            }
        }

        private void refreshTable() {
            table.setModel(queries.getAll());
        }
    }
}

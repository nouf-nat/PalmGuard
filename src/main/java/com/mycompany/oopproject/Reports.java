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

public class Reports {

    //  QUERIES ---------------------------------------------------------------
    public static class ReportQueries {

        private Connection connection;

        public ReportQueries() {
            try {
                connection = Database.getConnection();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        // Execute SELECT query and return its result as a table
        public DefaultTableModel executeQuery(String sql) {

            DefaultTableModel model = new DefaultTableModel();

            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();

                ResultSetMetaData meta = rs.getMetaData();
                int columns = meta.getColumnCount();

                for (int i = 1; i <= columns; i++) {
                    model.addColumn(meta.getColumnLabel(i));
                }

                while (rs.next()) {
                    Object[] row = new Object[columns];

                    for (int i = 1; i <= columns; i++) {
                        row[i - 1] = rs.getObject(i);
                    }

                    model.addRow(row);
                }

                rs.close();
                ps.close();

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                    "Report error: " + e.getMessage());
            }

            return model;
        }

        // 1. UNION
        public DefaultTableModel unionQuery() {
            String sql =
                "SELECT City AS LocationName FROM FARM "
                + "UNION SELECT RegionName FROM REGION";

            return executeQuery(sql);
        }

        // 2. INTERSECT equivalent using INNER JOIN
        public DefaultTableModel intersectQuery() {
            String sql =
                "SELECT DISTINCT p.PalmID "
                + "FROM PALM p INNER JOIN INSPECTION i "
                + "ON i.PalmID = p.PalmID";

            return executeQuery(sql);
        }

        // 3. EXCEPT equivalent using NOT EXISTS
        public DefaultTableModel exceptQuery() {
            String sql =
                "SELECT p.PalmID FROM PALM p "
                + "WHERE NOT EXISTS "
                + "(SELECT 1 FROM INSPECTION i WHERE i.PalmID=p.PalmID)";

            return executeQuery(sql);
        }

        // 4. Aggregate and HAVING
        public DefaultTableModel havingQuery() {
            String sql =
                "SELECT PestID, COUNT(*) AS ReportCount "
                + "FROM DAMAGE_REPORT GROUP BY PestID "
                + "HAVING COUNT(*) >= 1";

            return executeQuery(sql);
        }

        // 5. NATURAL JOIN
        public DefaultTableModel naturalJoinQuery() {
            String sql =
                "SELECT RegionID, RegionName, FarmID, FarmName "
                + "FROM REGION NATURAL JOIN FARM";

            return executeQuery(sql);
        }

        // 6. LEFT OUTER JOIN
        public DefaultTableModel leftJoinQuery() {
            String sql =
                "SELECT f.FarmID, f.FarmName, fr.RegistrationNumber "
                + "FROM FARM f LEFT OUTER JOIN FARM_REGISTRATION fr "
                + "ON f.FarmID=fr.FarmID";

            return executeQuery(sql);
        }

        // 7. EXISTS
        public DefaultTableModel existsQuery() {
            String sql =
                "SELECT p.PestID, p.PestName FROM PEST p "
                + "WHERE EXISTS (SELECT 1 FROM DAMAGE_REPORT d "
                + "WHERE d.PestID=p.PestID)";

            return executeQuery(sql);
        }

        // 8. Nested query
        public DefaultTableModel nestedQuery() {
            String sql =
                "SELECT FarmID, FarmName FROM FARM "
                + "WHERE FarmID IN "
                + "(SELECT FarmID FROM PALM "
                + "GROUP BY FarmID HAVING COUNT(*) > 0)";

            return executeQuery(sql);
        }

        // 9. Function
        public DefaultTableModel functionQuery() {
            String sql =
                "SELECT PalmID, GET_PALM_AGE(PalmID) AS CalculatedAge "
                + "FROM PALM";

            return executeQuery(sql);
        }

        // 10. View: Palm age
        public DefaultTableModel palmViewQuery() {
            return executeQuery("SELECT * FROM PALM_WITH_AGE");
        }

        // 11. View: Farm overview
        public DefaultTableModel farmViewQuery() {
            return executeQuery("SELECT * FROM FARM_OVERVIEW");
        }

        // 12. DISTINCT
        public DefaultTableModel distinctQuery() {
            String sql =
                "SELECT DISTINCT VarietyName FROM PALM";

            return executeQuery(sql);
        }

        // 13. NOT
        public DefaultTableModel notQuery() {
            String sql =
                "SELECT * FROM DAMAGE_REPORT "
                + "WHERE NOT (SeverityLevel='Low')";

            return executeQuery(sql);
        }

        // 14. ALL
        public DefaultTableModel allQuery() {
            String sql =
                "SELECT PalmID, PlantingYear FROM PALM "
                + "WHERE PlantingYear >= ALL "
                + "(SELECT PlantingYear FROM PALM)";

            return executeQuery(sql);
        }

        // 15. ANY
        public DefaultTableModel anyQuery() {
            String sql =
                "SELECT PalmID, PlantingYear FROM PALM "
                + "WHERE PlantingYear > ANY "
                + "(SELECT PlantingYear FROM PALM WHERE FarmID=1)";

            return executeQuery(sql);
        }

        // 16. CASE
        public DefaultTableModel caseQuery() {
            String sql =
                "SELECT ReportID, SeverityLevel, "
                + "CASE "
                + "WHEN SeverityLevel IN ('High','Critical') THEN 'Urgent' "
                + "WHEN SeverityLevel='Medium' THEN 'Monitor' "
                + "ELSE 'Routine' END AS PriorityLevel "
                + "FROM DAMAGE_REPORT";

            return executeQuery(sql);
        }

        // 17. Recursive relationship: user and manager
        public DefaultTableModel managerQuery() {
            String sql =
                "SELECT e.UserID, e.UserName, "
                + "m.UserID AS ManagerID, m.UserName AS ManagerName "
                + "FROM `USER` e LEFT JOIN `USER` m "
                + "ON e.ManagerUserID=m.UserID";

            return executeQuery(sql);
        }

        // 18. Reports per inspection
        public DefaultTableModel inspectionReportsQuery() {
            String sql =
                "SELECT i.InspectionID, i.PalmID, "
                + "COUNT(d.ReportID) AS NumberOfReports "
                + "FROM INSPECTION i LEFT JOIN DAMAGE_REPORT d "
                + "ON i.InspectionID=d.InspectionID "
                + "GROUP BY i.InspectionID, i.PalmID "
                + "ORDER BY i.InspectionID";

            return executeQuery(sql);
        }

        // 19. Stored procedure
        public DefaultTableModel userProfile(int userID) {
            DefaultTableModel model = new DefaultTableModel();

            try {
                CallableStatement cs =
                    connection.prepareCall("{CALL GET_USER_PROFILE(?)}");

                cs.setInt(1, userID);

                boolean hasResults = cs.execute();

                if (hasResults) {
                    ResultSet rs = cs.getResultSet();
                    ResultSetMetaData meta = rs.getMetaData();
                    int columns = meta.getColumnCount();

                    for (int i = 1; i <= columns; i++) {
                        model.addColumn(meta.getColumnLabel(i));
                    }

                    while (rs.next()) {
                        Object[] row = new Object[columns];

                        for (int i = 1; i <= columns; i++) {
                            row[i - 1] = rs.getObject(i);
                        }

                        model.addRow(row);
                    }

                    rs.close();
                }

                cs.close();

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }

            return model;
        }

        public void close() {
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    //  GUI --------------------------------------------------------------------
    public static class ReportsGUI extends JFrame {

        private JTable table;
        private JComboBox<String> reportList;
        private JTextField userID;
        private ReportQueries queries;

        public ReportsGUI() {

            queries = new ReportQueries();

            setTitle("PalmGuard Reports");
            setSize(1000, 650);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout());

            JPanel top = new JPanel(new FlowLayout());

            String[] reports = {
                "All Cities and Regions",
                "Inspected Palms",
                "Palms Never Inspected",
                "Damage Reports per Pest",
                "Farms by Region",
                "Farm Registration Numbers",
                "Pests with Damage Reports",
                "Farms That Have Palms",
                "Palm Ages",
                "Palm Details with Age",
                "Farm Overview",
                "Palm Varieties",
                "Damage Reports Above Low Severity",
                "Most Recently Planted Palms",
                "Palms Newer Than Farm 1's Oldest",
                "Damage Report Priority",
                "Users and Their Managers",
                "Number of Reports per Inspection",
                "User Profile (enter User ID)"
            };

            reportList = new JComboBox<>(reports);
            userID = new JTextField(5);

            JButton show = new JButton("Show Report");

            top.add(new JLabel("Select Report:"));
            top.add(reportList);
            top.add(new JLabel("User ID:"));
            top.add(userID);
            top.add(show);
             JButton export = new JButton("Export");
            top.add(export);
            export.addActionListener(e -> DataIO.exportTable(this, table));

            add(top, BorderLayout.NORTH);

            table = new JTable();
            add(new JScrollPane(table), BorderLayout.CENTER);

            show.addActionListener(e -> showSelectedReport());

            setLocationRelativeTo(null);
            setVisible(true);
            PalmGuardTheme.apply(this);
        }

        private void showSelectedReport() {

            int selected = reportList.getSelectedIndex();
            DefaultTableModel model = null;

            switch (selected) {

                case 0:
                    model = queries.unionQuery();
                    break;

                case 1:
                    model = queries.intersectQuery();
                    break;

                case 2:
                    model = queries.exceptQuery();
                    break;

                case 3:
                    model = queries.havingQuery();
                    break;

                case 4:
                    model = queries.naturalJoinQuery();
                    break;

                case 5:
                    model = queries.leftJoinQuery();
                    break;

                case 6:
                    model = queries.existsQuery();
                    break;

                case 7:
                    model = queries.nestedQuery();
                    break;

                case 8:
                    model = queries.functionQuery();
                    break;

                case 9:
                    model = queries.palmViewQuery();
                    break;

                case 10:
                    model = queries.farmViewQuery();
                    break;

                case 11:
                    model = queries.distinctQuery();
                    break;

                case 12:
                    model = queries.notQuery();
                    break;

                case 13:
                    model = queries.allQuery();
                    break;

                case 14:
                    model = queries.anyQuery();
                    break;

                case 15:
                    model = queries.caseQuery();
                    break;

                case 16:
                    model = queries.managerQuery();
                    break;

                case 17:
                    model = queries.inspectionReportsQuery();
                    break;

                case 18:
                    try {
                        int id = Integer.parseInt(userID.getText());
                        model = queries.userProfile(id);
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(this,
                            "Enter a valid User ID.");
                        return;
                    }
                    break;
            }

            if (model != null) {
                table.setModel(model);
            }
        }
    }
}

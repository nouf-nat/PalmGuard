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

public class Farm {

    // MODEL -------------------------------------------------------------------
    private int farmID;
    private String farmName;
    private String city;
    private String district;
    private String street;
    private int regionID;
    private int userID;
    private double farmSizeHectares;

    public Farm(int farmID, String farmName, String city,String district, String street, int regionID,int userID, double farmSizeHectares) {
        this.farmID = farmID;
        this.farmName = farmName;
        this.city = city;
        this.district = district;
        this.street = street;
        this.regionID = regionID;
        this.userID = userID;
        this.farmSizeHectares = farmSizeHectares;
    }

    public int getFarmID() { return farmID; }
    public void setFarmID(int id) { farmID = id; }

    public String getFarmName() { return farmName; }
    public void setFarmName(String name) { farmName = name; }

    public String getCity() { return city; }
    public void setCity(String value) { city = value; }

    public String getDistrict() { return district; }
    public void setDistrict(String value) { district = value; }

    public String getStreet() { return street; }
    public void setStreet(String value) { street = value; }

    public int getRegionID() { return regionID; }
    public void setRegionID(int id) { regionID = id; }

    public int getUserID() { return userID; }
    public void setUserID(int id) { userID = id; }

    public double getFarmSizeHectares() { return farmSizeHectares; }
    public void setFarmSizeHectares(double size) { farmSizeHectares = size; }

    //  QUERIES ---------------------------------------------------------------
   public static class FarmQueries {

       private Connection connection;
       private Integer ownerID;

       public FarmQueries() {
           this(null);
       }

       public FarmQueries(Integer ownerID) {
           this.ownerID = ownerID;

           try {
               connection = Database.getConnection();
           } catch (SQLException e) {
               JOptionPane.showMessageDialog(
                       null,
                       "Database connection error: " + e.getMessage()
               );
           }
       }

       public DefaultTableModel getAllFarms() {

           DefaultTableModel model = new DefaultTableModel( new String[]{
                       "Farm ID", "Name", "City", "District","Street", "Region ID", "User ID", "Size (Hectares)"}, 0
           );

           String sql;

           if (ownerID == null) {
               sql = "SELECT * FROM FARM";
           } else {
               sql = "SELECT * FROM FARM WHERE UserID = ?";
           }

           try (PreparedStatement ps = connection.prepareStatement(sql)) {

               if (ownerID != null) {
                   ps.setInt(1, ownerID);
               }

               try (ResultSet rs = ps.executeQuery()) {

                   while (rs.next()) {

                       model.addRow(new Object[]{
                           rs.getInt("FarmID"),
                           rs.getString("FarmName"),
                           rs.getString("City"),
                           rs.getString("District"),
                           rs.getString("Street"),
                           rs.getInt("RegionID"),
                           rs.getInt("UserID"),
                           rs.getObject("FarmSizeHectares")
                       });
                   }
               }

           } catch (SQLException e) {
               JOptionPane.showMessageDialog(null,"Error displaying farms: " + e.getMessage());
           }

           return model;
       }

       //add
       public void addFarm(String name, String city, String district,String street, int regionID, int userID,String size) {
            String sql = "INSERT INTO FARM " + "(FarmName, City, District, Street, RegionID, UserID, FarmSizeHectares) "+ "VALUES (?, ?, ?, ?, ?, ?, ?)";

            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setString(1, name);
                ps.setString(2, city);
                ps.setString(3, district);
                ps.setString(4, street);
                ps.setInt(5, regionID);
                ps.setInt(6, userID);

                if (size.trim().isEmpty())
                    ps.setNull(7, Types.DECIMAL);
                else
                    ps.setBigDecimal(7, new java.math.BigDecimal(size));

                ps.executeUpdate();
                ps.close();
            } catch (SQLException | NumberFormatException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }
        
        //update
        public void updateFarm(int id, String name, String city,String district, String street,
                               int regionID, int userID, String size) {
            String sql = "UPDATE FARM SET FarmName=?, City=?, District=?, "+ "Street=?, RegionID=?, UserID=?, FarmSizeHectares=? "+ "WHERE FarmID=?"+ 
                    (ownerID == null ? "" : " AND UserID=?");

            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setString(1, name);
                ps.setString(2, city);
                ps.setString(3, district);
                ps.setString(4, street);
                ps.setInt(5, regionID);
                ps.setInt(6, userID);

                if (size.trim().isEmpty())
                    ps.setNull(7, Types.DECIMAL);
                else
                    ps.setBigDecimal(7, new java.math.BigDecimal(size));

                ps.setInt(8, id);
                if (ownerID != null) {
                    ps.setInt(9, ownerID);
}
                ps.executeUpdate();
                ps.close();
            } catch (SQLException | NumberFormatException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }

        //delete
        public void deleteFarm(int id) {
            String sql = "DELETE FROM FARM WHERE FarmID=?"+ (ownerID == null ? "" : " AND UserID=?");
            try {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setInt(1, id);
                if (ownerID != null) {
                    ps.setInt(2, ownerID);
                }
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                    "Cannot delete farm while related records exist.\n" + e.getMessage());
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
    public static class FarmGUI extends JFrame {
        private JTable table;
        private JTextField name, city, district, street;
        private JTextField regionID, userID, size;
        private FarmQueries queries;

        public FarmGUI() {
            this(null);
        }

        public FarmGUI(User currentUser) {

            Integer ownerID = null;

            if (currentUser != null
                    && currentUser.getRole().equalsIgnoreCase("Farm Owner")) {

                ownerID = currentUser.getUserID();
            }

    queries = new FarmQueries(ownerID);

            setTitle("Farm Management");
            setSize(1000, 650);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout());

            JPanel fields = new JPanel(new GridLayout(4, 4, 5, 5));

            name = new JTextField();
            city = new JTextField();
            district = new JTextField();
            street = new JTextField();
            regionID = new JTextField();
            userID = new JTextField();
            
            if (ownerID != null) {
                userID.setText(String.valueOf(ownerID));
                userID.setEditable(false);
}
            size = new JTextField();

            fields.add(new JLabel("Farm Name:")); fields.add(name);
            fields.add(new JLabel("City:")); fields.add(city);
            fields.add(new JLabel("District:")); fields.add(district);
            fields.add(new JLabel("Street:")); fields.add(street);
            fields.add(new JLabel("Region ID:")); fields.add(regionID);
            fields.add(new JLabel("User ID:")); fields.add(userID);
            fields.add(new JLabel("Size Hectares:")); fields.add(size);

            add(fields, BorderLayout.NORTH);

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

            add.addActionListener(e -> saveFarm(false));
            update.addActionListener(e -> saveFarm(true));
            delete.addActionListener(e -> deleteFarm());
            refresh.addActionListener(e -> refreshTable());

            table.getSelectionModel().addListSelectionListener(e -> {
                int r = table.getSelectedRow();
                if (r >= 0) {
                    name.setText(value(r, 1));
                    city.setText(value(r, 2));
                    district.setText(value(r, 3));
                    street.setText(value(r, 4));
                    regionID.setText(value(r, 5));
                    userID.setText(value(r, 6));
                    size.setText(value(r, 7));
                }
            });

            refreshTable();
            setLocationRelativeTo(null);
            setVisible(true);
            PalmGuardTheme.apply(this);
        }

        private String value(int row, int col) {
            Object v = table.getValueAt(row, col);
            return v == null ? "" : v.toString();
        }

        private void saveFarm(boolean update) {
            try {
                int region = Integer.parseInt(regionID.getText());
                int user = Integer.parseInt(userID.getText());

                if (update) {
                    int row = table.getSelectedRow();
                    if (row < 0) throw new NumberFormatException();
                    int id = Integer.parseInt(value(row, 0));

                    queries.updateFarm(id, name.getText(), city.getText(),
                        district.getText(), street.getText(), region, user, size.getText());
                } else {
                    queries.addFarm(name.getText(), city.getText(),
                        district.getText(), street.getText(), region, user, size.getText());
                }
                refreshTable();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Enter valid Region ID and User ID, and select a farm for update.");
            }
        }

        private void deleteFarm() {
            int row = table.getSelectedRow();
            if (row >= 0) {
                queries.deleteFarm(Integer.parseInt(value(row, 0)));
                refreshTable();
            }
        }

        private void refreshTable() {
            table.setModel(queries.getAllFarms());
        }
    }
}

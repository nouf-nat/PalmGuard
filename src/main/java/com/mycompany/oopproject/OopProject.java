/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.oopproject;

/**
 *
 * @author nat40
 */
import javax.swing.*;
import java.awt.*;
public class OopProject {

    public static void main(String[] args) {
       
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new User.LoginGUI();
            }
        });
    }

    public static void openDashboard(User user) {
        new DashboardGUI(user);
    }

    public static class DashboardGUI extends JFrame {

        private User currentUser;

        public DashboardGUI(User user) {

            currentUser = user;

            setTitle("PalmGuard Dashboard - " + user.getRole());
            setSize(650, 600);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLayout(new BorderLayout());


            JLabel welcome = new JLabel("Welcome, " + user.getUserName()+ " | " + user.getDashboardMessage(),JLabel.CENTER);

            welcome.setFont(new Font("Arial", Font.BOLD, 18));
            add(welcome, BorderLayout.NORTH);

            JPanel buttons = new JPanel(new GridLayout(0, 2, 10, 10));

            String role = user.getRole();

            if (role.equalsIgnoreCase("Admin")) {

                addButton(buttons, "Users", () -> new User.UserGUI());
                addButton(buttons, "Regions", () -> new Region.RegionGUI());
                addButton(buttons, "Farms", () -> new Farm.FarmGUI());
                addButton(buttons, "Farm Registration",
                    () -> new FarmRegistration.RegistrationGUI());
                addButton(buttons, "Farm Contacts",
                    () -> new FarmContact.ContactGUI());
                addButton(buttons, "Palms", () -> new Palm.PalmGUI());
                addButton(buttons, "Pests", () -> new Pest.PestGUI());
                addButton(buttons, "Pesticides",
                    () -> new Pesticide.PesticideGUI());
                addButton(buttons, "Pest - Pesticide",
                    () -> new PestPesticide.PestPesticideGUI());
                addButton(buttons, "Inspections",
                    () -> new Inspection.InspectionGUI());
                addButton(buttons, "Damage Reports",
                    () -> new DamageReport.DamageReportGUI());
                addButton(buttons, "Treatments",
                    () -> new Treatment.TreatmentGUI());
                addButton(buttons, "Reports",
                    () -> new Reports.ReportsGUI());

            } else if (role.equalsIgnoreCase("Inspector")) {

                addButton(buttons, "Inspections",
                    () -> new Inspection.InspectionGUI());
                addButton(buttons, "Damage Reports",
                    () -> new DamageReport.DamageReportGUI());
                addButton(buttons, "Pests",
                    () -> new Pest.PestGUI());
                addButton(buttons, "Pesticides",
                    () -> new Pesticide.PesticideGUI());
                addButton(buttons, "Treatments",
                    () -> new Treatment.TreatmentGUI());
                addButton(buttons, "Reports",
                    () -> new Reports.ReportsGUI());

            } else if (role.equalsIgnoreCase("Farm Owner")) {

               addButton(buttons, "My Farms",() -> new Farm.FarmGUI(currentUser));
                addButton(buttons, "Farm Contacts",
                    () -> new FarmContact.ContactGUI());
                addButton(buttons, "Farm Registration",
                    () -> new FarmRegistration.RegistrationGUI());
                addButton(buttons, "Palms",
                    () -> new Palm.PalmGUI());
                addButton(buttons, "Reports",
                    () -> new Reports.ReportsGUI());

            } else {
                JOptionPane.showMessageDialog(this,
                    "Unknown user role.");
            }

            add(new JScrollPane(buttons), BorderLayout.CENTER);

            JButton logout = new JButton("Logout");

            logout.addActionListener(e -> {
                dispose();
                new User.LoginGUI();
            });

            add(logout, BorderLayout.SOUTH);

          //  PalmGuard colors
            PalmGuardTheme.apply(this);

            setLocationRelativeTo(null);
            setVisible(true);


          
        }

        private void addButton(JPanel panel, String title, Runnable action) {

            JButton button = new JButton(title);

            button.addActionListener(e -> action.run());

            panel.add(button);
        }
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oopproject;

/**
 *
 * @author nat40
 */

import java.awt.*;
import javax.swing.*;
import javax.swing.table.JTableHeader;

public class PalmGuardTheme {

    public static final Color DARK_GREEN =
            new Color(24, 86, 57);

    public static final Color DEEP_GREEN =
            new Color(17, 65, 44);

    public static final Color PALE_GREEN =
            new Color(239, 247, 241);

    public static final Color LIGHT_GREEN =
            new Color(220, 237, 224);

    public static final Color TEXT_COLOR =
            new Color(42, 55, 47);

    public static final Color WHITE =
            Color.WHITE;

    public static final Color DELETE_RED =
            new Color(170, 65, 65);


    public static void apply(JFrame frame) {

        frame.getContentPane().setBackground(WHITE);

        styleComponent(frame.getContentPane());

        frame.repaint();
    }


    private static void styleComponent(Component component) {

        // Panels
        if (component instanceof JPanel) {

            component.setBackground(WHITE);
        }

        // Labels
        if (component instanceof JLabel) {

            component.setForeground(DEEP_GREEN);

            component.setFont(
                    new Font("Arial", Font.BOLD, 13));
        }

        // Buttons
        if (component instanceof JButton) {

            JButton button = (JButton) component;

            String text = button.getText();

            button.setOpaque(true);

            button.setFocusPainted(false);

            button.setForeground(WHITE);

            button.setBackground(DARK_GREEN);

            button.setFont(
                    new Font("Arial", Font.BOLD, 13));

            button.setBorder(
                    BorderFactory.createEmptyBorder(
                            9, 15, 9, 15));

            button.setCursor(
                    new Cursor(Cursor.HAND_CURSOR));

            if (text != null &&
                    (text.toLowerCase().contains("delete")
                    || text.toLowerCase().contains("remove"))) {

                button.setBackground(DELETE_RED);
            }
        }

        // Text Fields
        if (component instanceof JTextField) {

            JTextField field = (JTextField) component;

            field.setBackground(PALE_GREEN);

            field.setForeground(TEXT_COLOR);

            field.setCaretColor(DARK_GREEN);

            field.setBorder(
                    BorderFactory.createCompoundBorder(

                        BorderFactory.createLineBorder(
                                new Color(190, 211, 196)),

                        BorderFactory.createEmptyBorder(
                                5, 8, 5, 8)
                    ));
        }

        // Combo Boxes
        if (component instanceof JComboBox) {

            component.setBackground(PALE_GREEN);

            component.setForeground(TEXT_COLOR);
        }

        // Tables
        if (component instanceof JTable) {

            JTable table = (JTable) component;

            table.setBackground(WHITE);

            table.setForeground(TEXT_COLOR);

            table.setSelectionBackground(LIGHT_GREEN);

            table.setSelectionForeground(DEEP_GREEN);

            table.setGridColor(
                    new Color(210, 225, 214));

            table.setRowHeight(25);

            JTableHeader header = table.getTableHeader();

            if (header != null) {

                header.setBackground(DARK_GREEN);

                header.setForeground(WHITE);

                header.setFont(
                        new Font("Arial", Font.BOLD, 13));
            }
        }

        // Scroll Panes
        if (component instanceof JScrollPane) {

            JScrollPane scroll =
                    (JScrollPane) component;

            scroll.getViewport().setBackground(WHITE);
        }

        // Apply recursively to child components
        if (component instanceof Container) {

            Container container = (Container) component;

            for (Component child :
                    container.getComponents()) {

                styleComponent(child);
            }
        }
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oopproject;

/**
 *
 * @author nat40
 */

import java.awt.Component;
import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import javax.swing.*;

public class DataIO {

    //  EXPORT -----------------------------------------------------------------

    // Palms: name ends with .ser -> objects, otherwise text file
    public static void exportPalms(Component parent, JTable table) {
        if (table.getRowCount() == 0 || !table.getColumnName(3).equals("Farm ID")) {
            JOptionPane.showMessageDialog(parent, "Press Refresh first, then export.");
            return;
        }
        Path path = choosePath(parent, true);
        if (path == null) return;

        List<Palm> palms = new ArrayList<>();
        for (int r = 0; r < table.getRowCount(); r++) {
            palms.add(new Palm((int) table.getValueAt(r, 0),
                    table.getValueAt(r, 1).toString(),
                    (int) table.getValueAt(r, 2),
                    (int) table.getValueAt(r, 3)));
        }

        try {
            if (path.toString().endsWith(".ser")) writeObjects(path, palms);
            else writeText(path, palms);
            JOptionPane.showMessageDialog(parent, "Export completed.");
        } catch (IOException | SecurityException e) {
            JOptionPane.showMessageDialog(parent, "Error writing file: " + e.getMessage());
        }
    }

    // Each line: plantingYear farmID varietyName
    static void writeText(Path path, List<Palm> palms) throws IOException {
        try (Formatter output = new Formatter(path.toFile(), "UTF-8")) {
            for (Palm p : palms) {
                output.format("%d %d %s%n",
                        p.getPlantingYear(), p.getFarmID(), p.getVarietyName());
            }
        }
    }

    // Object serialization
    static void writeObjects(Path path, List<Palm> palms) throws IOException {
        try (ObjectOutputStream output =
                new ObjectOutputStream(Files.newOutputStream(path))) {
            for (Palm p : palms) {
                output.writeObject(p);
            }
        }
    }

    // Any table (used by Reports) -> text file
    public static void exportTable(Component parent, JTable table) {
        if (table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent, "There is no data to export.");
            return;
        }
        Path path = choosePath(parent, true);
        if (path == null) return;

        try (Formatter output = new Formatter(path.toFile(), "UTF-8")) {
            for (int r = -1; r < table.getRowCount(); r++) { // -1 = header
                for (int c = 0; c < table.getColumnCount(); c++) {
                    Object value = (r < 0) ? table.getColumnName(c)
                                           : table.getValueAt(r, c);
                    output.format("%-25s", value);
                }
                output.format("%n");
            }
            JOptionPane.showMessageDialog(parent, "Export completed.");
        } catch (IOException | SecurityException | FormatterClosedException e) {
            JOptionPane.showMessageDialog(parent, "Error writing file: " + e.getMessage());
        }
    }

    //IMPORT -------------------------------------------------------------------
    public static boolean importPalms(Component parent) {

        Path path = choosePath(parent, false);

        if (path == null) {
            return false;
        }

        try {

            List<Palm> palms = path.toString().endsWith(".ser") ? readObjects(path) : readText(path);

            if (palms.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "The selected file contains no palm records.");
                return false;
            }

            insertPalms(palms);

            JOptionPane.showMessageDialog(parent, palms.size() + " palms imported successfully.");
            return true;

        } catch (NoSuchElementException e) {

            JOptionPane.showMessageDialog(parent, "File improperly formed.");

        } catch (ClassNotFoundException | ClassCastException e) {

            JOptionPane.showMessageDialog(parent, "Invalid object type.");

        } catch (IOException e) {

            JOptionPane.showMessageDialog(parent, "Error reading file: " + e.getMessage());

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState()) || e.getErrorCode() == 1452) {

                JOptionPane.showMessageDialog(parent, "Import failed: Farm ID does not exist.");

            } else {

                JOptionPane.showMessageDialog(parent, "Nothing was added.\n" + e.getMessage());
            }
        }

        return false;
    }


    static List<Palm> readText(Path path) throws IOException {
        List<Palm> palms = new ArrayList<>();
        try (Scanner input = new Scanner(path, "UTF-8")) {
            while (input.hasNext()) {
                int year = input.nextInt();
                int farmID = input.nextInt();
                String variety = input.nextLine().trim(); // may contain spaces
                if (variety.isEmpty()) throw new NoSuchElementException();
                palms.add(new Palm(0, variety, year, farmID));
            }
        }
        return palms;
    }

    static List<Palm> readObjects(Path path)throws IOException, ClassNotFoundException {
        List<Palm> palms = new ArrayList<>();
        try (ObjectInputStream input =new ObjectInputStream(Files.newInputStream(path))) {
            while (true) { // loop until EOFException
                palms.add((Palm) input.readObject());
            }
        } catch (EOFException e) {
            // end of file reached
        }
        return palms;
    }

    // All palms are saved, or none (transaction)
    static void insertPalms(List<Palm> palms) throws SQLException {
        String sql = "INSERT INTO PALM (VarietyName, PlantingYear, FarmID) VALUES (?, ?, ?)";
        // closing the connection without commit cancels all inserts
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            con.setAutoCommit(false);
            try {
                for (Palm p : palms) {
                    ps.setString(1, p.getVarietyName());
                    ps.setInt(2, p.getPlantingYear());
                    ps.setInt(3, p.getFarmID());
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // JFileChooser ------------------------------------------------------------

    private static Path choosePath(Component parent, boolean save) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        int result = save ? fileChooser.showSaveDialog(parent)
                          : fileChooser.showOpenDialog(parent);
        if (result != JFileChooser.APPROVE_OPTION) return null;

        Path path = fileChooser.getSelectedFile().toPath();
        if (save && Files.exists(path) && JOptionPane.showConfirmDialog(parent,
                "Replace existing file?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return null;
        }
        return path;
    }
}

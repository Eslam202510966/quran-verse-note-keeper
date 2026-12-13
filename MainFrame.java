package com.student;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.ArrayList;

public class MainFrame extends JFrame implements ActionListener {
    private VerseManager manager = new VerseManager();

    private JTextField surahField, numberField, idField, searchField;
    private JTextArea verseArea, reflectionArea, displayArea;
    private JButton addBtn, showBtn, searchBtn, deleteBtn, reflectBtn, logoutBtn, exitBtn;

    public MainFrame() {
        setTitle("Quran Verse Note Keeper");
        setSize(800, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

      
        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Verse details"));
        surahField = new JTextField();
        numberField = new JTextField();
        verseArea = new JTextArea(2, 20);
        reflectionArea = new JTextArea(2, 20);
        idField = new JTextField();
        searchField = new JTextField();
        verseArea.setLineWrap(true);
        reflectionArea.setLineWrap(true);

        form.add(new JLabel("Surah name:"));            form.add(surahField);
        form.add(new JLabel("Verse number:"));          form.add(numberField);
        form.add(new JLabel("Verse text/translation:")); form.add(new JScrollPane(verseArea));
        form.add(new JLabel("Personal reflection:"));   form.add(new JScrollPane(reflectionArea));
        form.add(new JLabel("Verse ID (delete/reflect):")); form.add(idField);
        form.add(new JLabel("Search (Surah/keyword):")); form.add(searchField);
        add(form, BorderLayout.NORTH);

        // ---- Display area (center) ----
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("SansSerif", Font.PLAIN, 14)); // supports Arabic glyphs
        add(new JScrollPane(displayArea), BorderLayout.CENTER);

        // ---- Buttons (bottom) ----
        JPanel buttons = new JPanel(new FlowLayout());
        addBtn = new JButton("Add Verse");
        showBtn = new JButton("Show All");
        searchBtn = new JButton("Search");
        deleteBtn = new JButton("Delete");
        reflectBtn = new JButton("Save Reflection");
        logoutBtn = new JButton("Logout");
        exitBtn = new JButton("Exit");
        for (JButton b : new JButton[]{addBtn, showBtn, searchBtn, deleteBtn, reflectBtn, logoutBtn, exitBtn}) {
            b.addActionListener(this);
            buttons.add(b);
        }
        add(buttons, BorderLayout.SOUTH);

        showAll();
    }

    private void showList(ArrayList<QuranVerse> list) {
        displayArea.setText("");
        if (list.isEmpty()) {
            displayArea.setText("No verses found.");
            return;
        }
        for (QuranVerse v : list) {
            displayArea.append(v.displayDetails()); 
        }
    }

    private void showAll() {
        showList(manager.getAllVerses());
    }

    private void clearForm() {
        surahField.setText("");
        numberField.setText("");
        verseArea.setText("");
        reflectionArea.setText("");
        idField.setText("");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        try {
            if (src == addBtn) {
                String surah = surahField.getText().trim();
                String text = verseArea.getText().trim();
                if (surah.isEmpty() || text.isEmpty() || numberField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Surah, verse number and text are required.",
                            "Missing data", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int number = Integer.parseInt(numberField.getText().trim());
                manager.addVerse(surah, number, text, reflectionArea.getText().trim());
                clearForm();
                showAll();
                JOptionPane.showMessageDialog(this, "Verse saved.");
            } else if (src == showBtn) {
                showAll();
            } else if (src == searchBtn) {
                String k = searchField.getText().trim();
                if (k.isEmpty()) { showAll(); return; }
                showList(manager.search(k));
            } else if (src == deleteBtn) {
                int id = Integer.parseInt(idField.getText().trim());
                if (manager.findById(id) == null) {
                    JOptionPane.showMessageDialog(this, "No verse with ID " + id, "Not found", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                int ok = JOptionPane.showConfirmDialog(this, "Delete verse " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (ok == JOptionPane.YES_OPTION) {
                    manager.deleteFromFile(id);
                    clearForm();
                    showAll();
                }
            } else if (src == reflectBtn) {
                int id = Integer.parseInt(idField.getText().trim());
                if (manager.updateReflection(id, reflectionArea.getText().trim())) {
                    showAll();
                    JOptionPane.showMessageDialog(this, "Reflection saved.");
                } else {
                    JOptionPane.showMessageDialog(this, "No verse with ID " + id, "Not found", JOptionPane.ERROR_MESSAGE);
                }
            } else if (src == logoutBtn) {
                new LoginFrame().setVisible(true);
                dispose();
            } else if (src == exitBtn) {
                System.exit(0);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number.", "Invalid input", JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "File error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

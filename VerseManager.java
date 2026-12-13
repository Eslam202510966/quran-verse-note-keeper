package com.student;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class VerseManager implements FileOperations {
    private static final String FILE_NAME = "verses.txt";
    private ArrayList<QuranVerse> verses = new ArrayList<>();

    public VerseManager() {
        try {
            readFromFile(); 
        } catch (IOException e) {
            System.out.println("Could not load verses: " + e.getMessage());
        }
    }

  
    private String encode(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("|", "\\p").replace("\r", "").replace("\n", "\\n");
    }

    private String decode(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                if (n == 'p') sb.append('|');
                else if (n == 'n') sb.append('\n');
                else sb.append(n);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    @Override
    public void saveToFile() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, StandardCharsets.UTF_8))) {
            for (QuranVerse v : verses) {
                bw.write(v.getId() + "|" + encode(v.getSurahName()) + "|" + v.getVerseNumber() + "|"
                        + encode(v.getVerseText()) + "|" + encode(v.getReflection()));
                bw.newLine();
            }
        }
    }

    @Override
    public void readFromFile() throws IOException {
        verses.clear();
        File f = new File(FILE_NAME);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split("\\|", 5);
                if (p.length < 4) continue; 
                try {
                    int id = Integer.parseInt(p[0]);
                    int num = Integer.parseInt(p[2]);
                    String refl = p.length == 5 ? decode(p[4]) : "";
                    verses.add(new QuranVerse(id, decode(p[1]), num, decode(p[3]), refl));
                } catch (NumberFormatException e) {
                    
                }
            }
        }
    }

    @Override
    public void deleteFromFile(int id) throws IOException {
        verses.removeIf(v -> v.getId() == id);
        saveToFile(); 
    }

    private int nextId() {
        int max = 0;
        for (QuranVerse v : verses) max = Math.max(max, v.getId());
        return max + 1;
    }

    public void addVerse(String surah, int number, String text, String reflection) throws IOException {
        verses.add(new QuranVerse(nextId(), surah, number, text, reflection));
        saveToFile();
    }

    public ArrayList<QuranVerse> getAllVerses() {
        return verses;
    }

    public QuranVerse findById(int id) {
        for (QuranVerse v : verses) if (v.getId() == id) return v;
        return null;
    }

    public boolean updateReflection(int id, String reflection) throws IOException {
        QuranVerse v = findById(id);
        if (v == null) return false;
        v.setReflection(reflection);
        saveToFile();
        return true;
    }

    
    public ArrayList<QuranVerse> search(String keyword) {
        ArrayList<QuranVerse> result = new ArrayList<>();
        String k = keyword.toLowerCase();
        for (QuranVerse v : verses) {
            if (v.getSurahName().toLowerCase().contains(k) || v.getVerseText().toLowerCase().contains(k)) {
                result.add(v);
            }
        }
        return result;
    }
}

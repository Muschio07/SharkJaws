package com.mycompany.sharkjaws;

import java.io.*;
import java.util.*;

public class ScoreManager {
    private static final String SCORE_FILE = "scores.txt";

    public static void saveScore(String name, int score) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SCORE_FILE, true))) {
            writer.write(name + "," + score);
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<String> getTopScores(int topN) {
        List<String[]> scores = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(SCORE_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) scores.add(parts);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        scores.sort((a, b) -> Integer.compare(Integer.parseInt(b[1]), Integer.parseInt(a[1])));

        List<String> topScores = new ArrayList<>();
        for (int i = 0; i < Math.min(topN, scores.size()); i++) {
            topScores.add(scores.get(i)[0] + " - " + scores.get(i)[1]);
        }

        return topScores;
    }
}

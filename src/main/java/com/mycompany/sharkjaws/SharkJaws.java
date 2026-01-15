package com.mycompany.sharkjaws;

import javax.swing.SwingUtilities;

public class SharkJaws {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameWindow());
    }
}

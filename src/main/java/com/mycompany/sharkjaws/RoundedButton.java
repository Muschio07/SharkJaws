package com.mycompany.sharkjaws;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class RoundedButton extends JButton {

    private static final int RADIUS = 20;

    public RoundedButton(String label) {
        super(label);
        setContentAreaFilled(false);
        setOpaque(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setRolloverEnabled(true);
        setForeground(Color.WHITE);
        setBackground(new Color(70, 130, 180)); // Steel blue di default
        setFont(new Font("Arial", Font.BOLD, 16));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public RoundedButton(String label, Color backgroundColor, Color foregroundColor) {
        this(label);
        setBackground(backgroundColor);
        setForeground(foregroundColor);
    }

    @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fillColor;
            if (getModel().isPressed()) {
                fillColor = getBackground().darker();
            } else if (getModel().isRollover()) {
                fillColor = getBackground().brighter();
            } else {
                fillColor = getBackground();
            }

            // Disegno dello sfondo arrotondato **prima** del testo
            g2.setColor(fillColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS, RADIUS);

            g2.dispose();

            // Ora disegno il testo (e tutto il resto) sopra lo sfondo colorato
            super.paintComponent(g);
        }


    @Override
    public void paintBorder(Graphics g) {
        // Nessun bordo
    }

    @Override
    public boolean contains(int x, int y) {
        Shape shape = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), RADIUS, RADIUS);
        return shape.contains(x, y);
    }
}

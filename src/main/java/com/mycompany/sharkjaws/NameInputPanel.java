package com.mycompany.sharkjaws;

import javax.swing.*;
import java.awt.*;

public class NameInputPanel extends JPanel {
    private final GameWindow window;
    private JTextField nameField;

    public NameInputPanel(GameWindow window) {
        this.window = window;

        setLayout(new BorderLayout());
        setOpaque(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        JLabel titleLabel = createTitleLabel();
        JLabel infoLabel = createInfoLabel();
        JLabel nameLabel = createNameLabel();
        nameField = createNameField();

        RoundedButton startButton = createStartButton();

        // Premi Invio nella textField avvia il gioco (equivale click bottone)
        nameField.addActionListener(e -> startButton.doClick());

        startButton.addActionListener(e -> startGameIfNameValid());

        content.add(Box.createVerticalGlue());
        content.add(titleLabel);
        content.add(infoLabel);
        content.add(nameLabel);
        content.add(nameField);
        content.add(Box.createRigidArea(new Dimension(0, 25)));
        content.add(startButton);
        content.add(Box.createVerticalGlue());

        add(content, BorderLayout.CENTER);
    }

    private JLabel createTitleLabel() {
        JLabel titleLabel = new JLabel("Benvenuto");
        titleLabel.setFont(new Font("Segoe UI Black", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        titleLabel.setUI(new javax.swing.plaf.basic.BasicLabelUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0, 0, 0, 160));
                g2.drawString(titleLabel.getText(), 21, 42);
                g2.setColor(titleLabel.getForeground());
                g2.drawString(titleLabel.getText(), 20, 40);
                g2.dispose();
            }
        });
        return titleLabel;
    }

    private JLabel createInfoLabel() {
        JLabel infoLabel = new JLabel("<html><div style='text-align:center'>Sei un subacqueo che deve raccogliere pesci e sopravvivere allo squalo.<br>Evita lo squalo il più possibile e raccogli pesci per aumentare il punteggio!</div></html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        infoLabel.setForeground(new Color(200, 220, 255));
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoLabel.setBorder(BorderFactory.createEmptyBorder(10, 30, 20, 30));
        return infoLabel;
    }

    private JLabel createNameLabel() {
        JLabel nameLabel = new JLabel("Inserisci il tuo nome:");
        nameLabel.setFont(new Font("Segoe UI Semibold", Font.BOLD, 20));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        return nameLabel;
    }

    private JTextField createNameField() {
        JTextField field = new JTextField(20);
        field.setMaximumSize(new Dimension(300, 35));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        field.setBackground(new Color(30, 40, 60));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 250), 2, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    private RoundedButton createStartButton() {
        RoundedButton button = new RoundedButton("Inizia");
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFont(new Font("Segoe UI Semibold", Font.BOLD, 24));
        button.setBackground(new Color(40, 120, 220));
        button.setForeground(Color.WHITE);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setOpaque(true);
        // Rollover e pressione gestiti dentro RoundedButton (paintComponent)
        return button;
    }

    private void startGameIfNameValid() {
        String name = nameField.getText().trim();
        if (!name.isEmpty()) {
            window.setPlayerName(name);
            window.startGame();
        } else {
            JOptionPane.showMessageDialog(this, "Inserisci un nome valido.", "Errore", JOptionPane.ERROR_MESSAGE);
            nameField.requestFocusInWindow();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        int w = getWidth(), h = getHeight();
        GradientPaint gp = new GradientPaint(0, 0, new Color(5, 10, 30), 0, h, new Color(50, 100, 180));
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, w, h);
        g2d.dispose();
    }

    public void reset() {
        nameField.setText("");
        nameField.requestFocusInWindow();
    }
}

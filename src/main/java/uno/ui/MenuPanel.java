package uno.ui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public final class MenuPanel extends JPanel {

    private static final int BUTTON_WIDTH = 240;
    private static final int BUTTON_HEIGHT = 38;

    public MenuPanel(Runnable onStart, Runnable onRules, Runnable onQuit) {
        setLayout(new GridBagLayout());

        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("UNO");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 64f));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Configurable Rules Variant");
        subtitle.setFont(subtitle.getFont().deriveFont(Font.PLAIN, 20f));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel footer = new JLabel("EE3206 Object-Oriented Programming Group Project");
        footer.setFont(footer.getFont().deriveFont(Font.PLAIN, 12f));
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        column.add(title);
        column.add(Box.createVerticalStrut(6));
        column.add(subtitle);
        column.add(Box.createVerticalStrut(36));
        column.add(button("Start Game", onStart));
        column.add(Box.createVerticalStrut(12));
        column.add(button("Rules", onRules));
        column.add(Box.createVerticalStrut(12));
        column.add(button("Quit", onQuit));
        column.add(Box.createVerticalStrut(36));
        column.add(footer);

        add(column);
    }

    private JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT));
        button.setPreferredSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT));
        button.setFont(button.getFont().deriveFont(Font.BOLD, 15f));
        button.addActionListener(e -> action.run());
        return button;
    }
}
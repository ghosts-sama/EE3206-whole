package uno.ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import uno.config.RuleSet;

public final class RulesPanel extends JPanel {

    private final RuleSet ruleSet;
    private final JSpinner handSize;
    private final JSpinner targetScore;
    private final JCheckBox stacking;
    private final JCheckBox fourOnTwo;
    private final JCheckBox forcePlay;

    public RulesPanel(RuleSet ruleSet, Runnable onBack) {
        this.ruleSet = ruleSet;
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(32, 48, 32, 48));

        JLabel title = new JLabel("Rule Settings");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        add(title, BorderLayout.NORTH);

        handSize = new JSpinner(new SpinnerNumberModel(ruleSet.getInitialHandSize(), 1, 20, 1));
        targetScore = new JSpinner(new SpinnerNumberModel(ruleSet.getTargetScore(), 1, 100000, 10));
        stacking = new JCheckBox("Allow stacking of +2 and +4 cards", ruleSet.isAllowStacking());
        fourOnTwo = new JCheckBox("Allow +4 to be stacked on a +2", ruleSet.isAllowDrawFourOnDrawTwo());
        forcePlay = new JCheckBox("Force play when a legal card is available", ruleSet.isForcePlay());

        JPanel form = new JPanel(new GridLayout(0, 2, 16, 14));
        form.add(new JLabel("Initial hand size (1-20)"));
        form.add(handSize);
        form.add(new JLabel("Target score"));
        form.add(targetScore);
        form.add(new JLabel("Stacking"));
        form.add(stacking);
        form.add(new JLabel("+4 on +2"));
        form.add(fourOnTwo);
        form.add(new JLabel("Force play"));
        form.add(forcePlay);

        JPanel centre = new JPanel(new BorderLayout());
        centre.add(form, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);

        JButton back = new JButton("Save and Back");
        back.addActionListener(e -> {
            apply();
            onBack.run();
        });
        JPanel actions = new JPanel();
        actions.add(back);
        add(actions, BorderLayout.SOUTH);
    }

    private void apply() {
        ruleSet.setInitialHandSize((Integer) handSize.getValue());
        ruleSet.setTargetScore((Integer) targetScore.getValue());
        ruleSet.setAllowStacking(stacking.isSelected());
        ruleSet.setAllowDrawFourOnDrawTwo(fourOnTwo.isSelected());
        ruleSet.setForcePlay(forcePlay.isSelected());
    }
}
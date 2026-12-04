package uno.config;

import uno.exception.InvalidConfigurationException;

public class RuleSet {

    private int initialHandSize = 7;

    private int targetScore = 500;

    private boolean allowStacking = true;

    private boolean allowDrawFourOnDrawTwo = false;

    private boolean forcePlay = false;

    public RuleSet() {
        validate();
    }

    public RuleSet(int initialHandSize, int targetScore,
                   boolean allowStacking, boolean allowDrawFourOnDrawTwo, boolean forcePlay) {
        this.initialHandSize = validateInitialHandSize(initialHandSize);
        this.targetScore = validateTargetScore(targetScore);
        this.allowStacking = allowStacking;
        this.allowDrawFourOnDrawTwo = allowDrawFourOnDrawTwo;
        this.forcePlay = forcePlay;
        validate();
    }

    public int getInitialHandSize() {
        return initialHandSize;
    }

    public void setInitialHandSize(int initialHandSize) {
        this.initialHandSize = validateInitialHandSize(initialHandSize);
    }

    private static int validateInitialHandSize(int value) {
        if (value < 1 || value > 20) {
            throw new InvalidConfigurationException(
                    "Initial hand size must be between 1 and 20, got: " + value);
        }
        return value;
    }

    public int getTargetScore() {
        return targetScore;
    }

    public void setTargetScore(int targetScore) {
        this.targetScore = validateTargetScore(targetScore);
    }

    private static int validateTargetScore(int value) {
        if (value <= 0) {
            throw new InvalidConfigurationException(
                    "Target score must be greater than 0, got: " + value);
        }
        return value;
    }

    public boolean isAllowStacking() {
        return allowStacking;
    }

    public void setAllowStacking(boolean allowStacking) {
        this.allowStacking = allowStacking;
    }

    public boolean isAllowDrawFourOnDrawTwo() {
        return allowDrawFourOnDrawTwo;
    }

    public void setAllowDrawFourOnDrawTwo(boolean allowDrawFourOnDrawTwo) {
        this.allowDrawFourOnDrawTwo = allowDrawFourOnDrawTwo;
    }

    public boolean isForcePlay() {
        return forcePlay;
    }

    public void setForcePlay(boolean forcePlay) {
        this.forcePlay = forcePlay;
    }

    public void validate() {
        validateInitialHandSize(initialHandSize);
        validateTargetScore(targetScore);
        if (!allowStacking && allowDrawFourOnDrawTwo) {
            throw new InvalidConfigurationException(
                    "allowDrawFourOnDrawTwo requires allowStacking to be true");
        }
    }

    public String describe() {
        return "initial hand " + initialHandSize
                + ", target " + targetScore
                + ", stacking " + (allowStacking ? "on" : "off")
                + ", +4 on +2 " + (allowDrawFourOnDrawTwo ? "on" : "off")
                + ", force play " + (forcePlay ? "on" : "off");
    }

    @Override
    public String toString() {
        return "RuleSet{" + describe() + "}";
    }
}

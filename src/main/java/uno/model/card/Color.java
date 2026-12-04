package uno.model.card;

public enum Color {
    RED("Red"),
    YELLOW("Yellow"),
    GREEN("Green"),
    BLUE("Blue"),
    WILD("Wild");

    private final String label;

    Color(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public char getShortName() {
        return switch (this) {
            case RED -> 'R';
            case YELLOW -> 'Y';
            case GREEN -> 'G';
            case BLUE -> 'B';
            case WILD -> 'W';
        };
    }

    @Override
    public String toString() {
        return label;
    }
}

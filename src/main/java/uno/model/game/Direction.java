package uno.model.game;

public enum Direction {
    CLOCKWISE(1, "Clockwise"),
    COUNTER_CLOCKWISE(-1, "Counter-clockwise");

    private final int sign;
    private final String label;

    Direction(int sign, String label) {
        this.sign = sign;
        this.label = label;
    }

    public int getSign() {
        return sign;
    }

    public String getLabel() {
        return label;
    }

    public Direction opposite() {
        return this == CLOCKWISE ? COUNTER_CLOCKWISE : CLOCKWISE;
    }

    @Override
    public String toString() {
        return label;
    }
}

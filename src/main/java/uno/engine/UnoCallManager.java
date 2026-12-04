package uno.engine;

import java.util.HashSet;
import java.util.Set;

import uno.model.player.Player;

/**
 * Tracks UNO declarations and the once-per-round penalty flag.
 *
 * <p>Declaring UNO clears an earlier penalty flag for that player, matching the
 * documented rule that calling UNO or starting a new round clears it. Both sets
 * are cleared by {@link #reset()} at the start of every round.</p>
 */
public final class UnoCallManager {

    public static final int PENALTY_CARDS = 2;

    private final Set<Player> declared = new HashSet<>();
    private final Set<Player> penalized = new HashSet<>();

    public void declareUno(Player player) {
        if (player != null) {
            declared.add(player);
            penalized.remove(player);
        }
    }

    public boolean hasBeenPenalized(Player player) {
        return player != null && penalized.contains(player);
    }

    public void markPenalized(Player player) {
        if (player != null) {
            penalized.add(player);
        }
    }

    public boolean hasDeclared(Player player) {
        return player != null && declared.contains(player);
    }

    public void clearDeclared(Player player) {
        if (player != null) {
            declared.remove(player);
        }
    }

    public void reset() {
        declared.clear();
        penalized.clear();
    }

    public int declaredCount() {
        return declared.size();
    }
}

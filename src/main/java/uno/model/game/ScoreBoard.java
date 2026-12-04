package uno.model.game;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import uno.exception.InvalidConfigurationException;
import uno.model.player.Player;

public class ScoreBoard {

    private final Map<Player, Integer> scores = new LinkedHashMap<>();

    public void register(Player player) {
        if (player == null) {
            throw new InvalidConfigurationException("Cannot register a null player");
        }
        scores.putIfAbsent(player, 0);
    }

    public void addScore(Player player, int points) {
        if (player == null) {
            throw new InvalidConfigurationException("Cannot add score for a null player");
        }
        if (points < 0) {
            throw new InvalidConfigurationException("Score must not be negative: " + points);
        }
        scores.merge(player, points, Integer::sum);
    }

    public int getScore(Player player) {
        return scores.getOrDefault(player, 0);
    }

    public List<Player> getRanking() {
        List<Player> ranking = new ArrayList<>(scores.keySet());
        ranking.sort(Comparator
                .comparingInt((Player p) -> getScore(p)).reversed()
                .thenComparing(Player::getName));
        return ranking;
    }

    public record PlayerScore(Player player, int score) {
    }

    public List<PlayerScore> getRankings() {
        List<PlayerScore> rankings = new ArrayList<>();
        for (Map.Entry<Player, Integer> entry : scores.entrySet()) {
            rankings.add(new PlayerScore(entry.getKey(), entry.getValue()));
        }
        rankings.sort(Comparator.comparingInt(PlayerScore::score).reversed()
                .thenComparing(entry -> entry.player().getName()));
        return rankings;
    }

    public Player getLeader() {
        List<Player> ranking = getRanking();
        return ranking.isEmpty() ? null : ranking.get(0);
    }

    public boolean isEmpty() {
        return scores.isEmpty();
    }

    public Map<Player, Integer> snapshot() {
        return new LinkedHashMap<>(scores);
    }

    public void reset() {
        scores.clear();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Player player : getRanking()) {
            sb.append(player.getName()).append('=').append(getScore(player)).append("  ");
        }
        return sb.toString().trim();
    }
}

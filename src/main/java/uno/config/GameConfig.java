package uno.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import uno.exception.InvalidConfigurationException;

public class GameConfig {

    private final RuleSet ruleSet;
    private final List<String> playerNames;
    private final List<String> aiStrategyNames;

    public GameConfig(RuleSet ruleSet, List<String> playerNames, List<String> aiStrategyNames) {
        if (ruleSet == null) {
            throw new InvalidConfigurationException("RuleSet must not be null");
        }
        ruleSet.validate();
        if (playerNames == null || playerNames.size() != 4) {
            throw new InvalidConfigurationException(
                    "UNO requires exactly 4 players (1 human + 3 AI)");
        }
        this.ruleSet = ruleSet;
        this.playerNames = Collections.unmodifiableList(new ArrayList<>(playerNames));
        this.aiStrategyNames = (aiStrategyNames == null)
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(aiStrategyNames));
    }

    public RuleSet getRuleSet() {
        return ruleSet;
    }

    public List<String> getPlayerNames() {
        return playerNames;
    }

    public List<String> getAiStrategyNames() {
        return aiStrategyNames;
    }
}
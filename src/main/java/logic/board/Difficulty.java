/*
 * Puzzle difficulty presets controlling target clue counts and mistake limits.
 */
package logic.board;

/**
 * Defines supported puzzle difficulty presets.
 */
public enum Difficulty {

    /**
     * Introductory difficulty with generous starting clues.
     */
    EASY("Easy", 42, 3),

    /**
     * Balanced difficulty requiring single and basic pair logic.
     */
    MEDIUM("Medium", 34, 3),

    /**
     * Challenging difficulty requiring deeper candidate elimination.
     */
    HARD("Hard", 28, 3),

    /**
     * Expert difficulty with minimal clues.
     */
    EVIL("Evil", 24, 3);

    private final String displayName;
    private final int targetClues;
    private final int defaultMistakeLimit;

    Difficulty(String displayName, int targetClues, int defaultMistakeLimit) {
        this.displayName = displayName;
        this.targetClues = targetClues;
        this.defaultMistakeLimit = defaultMistakeLimit;
    }

    /**
     * Returns the user-facing difficulty label.
     *
     * @return difficulty name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the target minimum starting clue count for generated 9x9 puzzles.
     *
     * @return target starting clue count
     */
    public int getTargetClues() {
        return targetClues;
    }

    /**
     * Returns the default maximum mistakes allowed before game over.
     *
     * @return default mistake limit
     */
    public int getDefaultMistakeLimit() {
        return defaultMistakeLimit;
    }
}

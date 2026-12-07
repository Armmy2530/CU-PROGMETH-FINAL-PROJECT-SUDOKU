/*
 * Action category for a generated Sudoku hint step.
 */
package logic.solver;

/**
 * Categorizes whether a {@link HintStep} directly places a digit or eliminates candidates.
 */
public enum HintActionType {

    /**
     * Places a deduced digit into a target cell.
     */
    SET_VALUE("Place Digit"),

    /**
     * Eliminates impossible candidate digits from one or more empty cells.
     */
    ELIMINATE_CANDIDATES("Eliminate Candidates");

    private final String displayName;

    HintActionType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the display label for this hint action type.
     *
     * @return action type label
     */
    public String getDisplayName() {
        return displayName;
    }
}

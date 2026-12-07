/*
 * Immutable step-by-step Sudoku hint descriptor with explanation and visual highlight metadata.
 */
package logic.solver;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import logic.board.BoardPosition;
import logic.board.Cell;

/**
 * Immutable representation of one logical deduction step returned by a {@link HintStrategy}.
 */
public final class HintStep {

    private final String strategyName;
    private final HintActionType actionType;
    private final BoardPosition targetPosition;
    private final int suggestedValue;
    private final Set<BoardPosition> relatedPositions;
    private final Map<BoardPosition, Set<Integer>> eliminations;
    private final String explanation;

    private HintStep(
        String strategyName,
        HintActionType actionType,
        BoardPosition targetPosition,
        int suggestedValue,
        Set<BoardPosition> relatedPositions,
        Map<BoardPosition, Set<Integer>> eliminations,
        String explanation
    ) {
        this.strategyName = Objects.requireNonNull(strategyName, "strategyName must not be null");
        this.actionType = Objects.requireNonNull(actionType, "actionType must not be null");
        this.targetPosition = targetPosition;
        this.suggestedValue = suggestedValue;
        this.relatedPositions = relatedPositions == null
            ? Set.of()
            : Collections.unmodifiableSet(new LinkedHashSet<>(relatedPositions));
        this.eliminations = freezeEliminations(eliminations);
        this.explanation = Objects.requireNonNull(explanation, "explanation must not be null");
    }

    /**
     * Creates a placement hint instructing the player to place {@code suggestedValue} at
     * {@code targetPosition}.
     *
     * @param strategyName     name of the solving technique
     * @param targetPosition   cell coordinate to fill
     * @param suggestedValue   deduced digit
     * @param relatedPositions supporting cells involved in the deduction
     * @param explanation      human-readable reasoning
     * @return immutable placement {@link HintStep}
     * @throws IllegalArgumentException if target position or value is invalid
     */
    public static HintStep placement(
        String strategyName,
        BoardPosition targetPosition,
        int suggestedValue,
        Set<BoardPosition> relatedPositions,
        String explanation
    ) {
        if (targetPosition == null) {
            throw new IllegalArgumentException("Placement hint requires a non-null targetPosition");
        }
        if (suggestedValue <= Cell.EMPTY_VALUE) {
            throw new IllegalArgumentException("Placement digit must be positive");
        }
        return new HintStep(
            strategyName,
            HintActionType.SET_VALUE,
            targetPosition,
            suggestedValue,
            relatedPositions,
            Map.of(),
            explanation
        );
    }

    /**
     * Creates a candidate-elimination hint removing impossible digits from one or more cells.
     *
     * @param strategyName     name of the solving technique
     * @param eliminations     map from affected cell coordinates to digits to remove
     * @param relatedPositions supporting cells forming the pattern
     * @param explanation      human-readable reasoning
     * @return immutable elimination {@link HintStep}
     * @throws IllegalArgumentException if {@code eliminations} is null or empty
     */
    public static HintStep elimination(
        String strategyName,
        Map<BoardPosition, Set<Integer>> eliminations,
        Set<BoardPosition> relatedPositions,
        String explanation
    ) {
        if ((eliminations == null) || eliminations.isEmpty()) {
            throw new IllegalArgumentException("Elimination hint requires non-empty eliminations");
        }
        return new HintStep(
            strategyName,
            HintActionType.ELIMINATE_CANDIDATES,
            null,
            Cell.EMPTY_VALUE,
            relatedPositions,
            eliminations,
            explanation
        );
    }

    /**
     * Returns the strategy name that produced this hint.
     *
     * @return strategy name
     */
    public String getStrategyName() {
        return strategyName;
    }

    /**
     * Returns whether this hint places a digit or eliminates candidates.
     *
     * @return {@link HintActionType}
     */
    public HintActionType getActionType() {
        return actionType;
    }

    /**
     * Returns the target cell for placement hints, or {@code null} for pure eliminations.
     *
     * @return target {@link BoardPosition}, or {@code null}
     */
    public BoardPosition getTargetPosition() {
        return targetPosition;
    }

    /**
     * Returns the deduced digit for placement hints, or {@link Cell#EMPTY_VALUE} otherwise.
     *
     * @return suggested digit or {@code 0}
     */
    public int getSuggestedValue() {
        return suggestedValue;
    }

    /**
     * Returns supporting cell positions contributing to this deduction.
     *
     * @return unmodifiable set of related positions
     */
    public Set<BoardPosition> getRelatedPositions() {
        return relatedPositions;
    }

    /**
     * Returns candidate digits to eliminate per cell position.
     *
     * @return unmodifiable map of position to eliminated digits
     */
    public Map<BoardPosition, Set<Integer>> getEliminations() {
        return eliminations;
    }

    /**
     * Returns the human-readable deduction explanation.
     *
     * @return explanation text
     */
    public String getExplanation() {
        return explanation;
    }

    /**
     * Formats this hint into a multi-line terminal-friendly report.
     *
     * @return detailed hint description
     */
    public String toDetailedString() {
        StringBuilder builder = new StringBuilder();
        builder.append("Strategy : ").append(strategyName).append(System.lineSeparator());
        builder.append("Action   : ").append(actionType.getDisplayName()).append(System.lineSeparator());
        if (actionType == HintActionType.SET_VALUE) {
            builder.append("Move     : ")
                .append(targetPosition.toDisplayLabel())
                .append(" = ")
                .append(suggestedValue)
                .append(System.lineSeparator());
        } else {
            builder.append("Eliminate: ").append(formatEliminations()).append(System.lineSeparator());
        }
        builder.append("Related  : ").append(relatedPositions).append(System.lineSeparator());
        builder.append("Reason   : ").append(explanation);
        return builder.toString();
    }

    private String formatEliminations() {
        StringBuilder out = new StringBuilder();
        boolean first = true;
        for (Map.Entry<BoardPosition, Set<Integer>> entry : eliminations.entrySet()) {
            if (!first) {
                out.append("; ");
            }
            out.append(entry.getKey().toDisplayLabel()).append(" remove ").append(entry.getValue());
            first = false;
        }
        return out.toString();
    }

    private static Map<BoardPosition, Set<Integer>> freezeEliminations(
        Map<BoardPosition, Set<Integer>> source
    ) {
        if ((source == null) || source.isEmpty()) {
            return Map.of();
        }
        Map<BoardPosition, Set<Integer>> frozen = new TreeMap<>();
        for (Map.Entry<BoardPosition, Set<Integer>> entry : source.entrySet()) {
            if ((entry.getValue() != null) && !entry.getValue().isEmpty()) {
                frozen.put(
                    entry.getKey(),
                    Collections.unmodifiableSet(new TreeSet<>(entry.getValue()))
                );
            }
        }
        return Collections.unmodifiableMap(frozen);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof HintStep other)) {
            return false;
        }
        return Objects.equals(strategyName, other.strategyName)
            && (actionType == other.actionType)
            && Objects.equals(targetPosition, other.targetPosition)
            && (suggestedValue == other.suggestedValue)
            && Objects.equals(relatedPositions, other.relatedPositions)
            && Objects.equals(eliminations, other.eliminations)
            && Objects.equals(explanation, other.explanation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            strategyName,
            actionType,
            targetPosition,
            suggestedValue,
            relatedPositions,
            eliminations,
            explanation
        );
    }

    @Override
    public String toString() {
        if (actionType == HintActionType.SET_VALUE) {
            return "[" + strategyName + "] " + targetPosition + " = " + suggestedValue;
        }
        return "[" + strategyName + "] " + formatEliminations();
    }
}

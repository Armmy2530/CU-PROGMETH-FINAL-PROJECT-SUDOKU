/*
 * Pointing Pair / Triple hint strategy eliminating box-locked candidates along intersecting lines.
 */
package logic.solver;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.ConstraintGroup;
import logic.board.ConstraintGroupType;

/**
 * Detects a <em>Pointing Pair / Triple</em> where all candidates for a digit inside a
 * box align along a single intersecting row, column, or diagonal, eliminating that digit
 * elsewhere on the intersecting group.
 */
public class PointingPairStrategy extends AbstractHintStrategy {

    private static final int RANK = 4;
    private static final int MIN_POINTING_CELLS = 2;

    /**
     * Creates a new {@code PointingPairStrategy}.
     */
    public PointingPairStrategy() {
        super("Pointing Pair", RANK);
    }

    @Override
    public Optional<HintStep> findHint(
        AbstractSudokuBoard board,
        Map<BoardPosition, Set<Integer>> candidates
    ) {
        int size = board.getSize();
        int maxPointingSpan = Math.max(board.getBoxRows(), board.getBoxCols());
        for (ConstraintGroup box : board.getConstraintGroups()) {
            if (box.getType() != ConstraintGroupType.BOX) {
                continue;
            }
            for (int digit = 1; digit <= size; digit++) {
                List<BoardPosition> boxPositions = collectDigitPositions(box, candidates, digit);
                if ((boxPositions.size() < MIN_POINTING_CELLS)
                    || (boxPositions.size() > maxPointingSpan)) {
                    continue;
                }
                Optional<HintStep> hint = checkIntersectingLines(
                    board,
                    box,
                    boxPositions,
                    digit,
                    candidates
                );
                if (hint.isPresent()) {
                    return hint;
                }
            }
        }
        return Optional.empty();
    }

    private List<BoardPosition> collectDigitPositions(
        ConstraintGroup group,
        Map<BoardPosition, Set<Integer>> candidates,
        int digit
    ) {
        List<BoardPosition> result = new ArrayList<>();
        for (BoardPosition pos : getEmptyPositionsInGroup(group, candidates)) {
            Set<Integer> cellCandidates = candidates.get(pos);
            if ((cellCandidates != null) && cellCandidates.contains(digit)) {
                result.add(pos);
            }
        }
        return result;
    }

    private Optional<HintStep> checkIntersectingLines(
        AbstractSudokuBoard board,
        ConstraintGroup box,
        List<BoardPosition> boxPositions,
        int digit,
        Map<BoardPosition, Set<Integer>> candidates
    ) {
        BoardPosition anchor = boxPositions.get(0);
        for (ConstraintGroup group : board.getGroupsContaining(anchor)) {
            if (group.getType() == ConstraintGroupType.BOX) {
                continue;
            }
            if (!allContainedInGroup(boxPositions, group)) {
                continue;
            }
            Map<BoardPosition, Set<Integer>> eliminations = findExternalEliminations(
                box,
                group,
                digit,
                candidates
            );
            if (!eliminations.isEmpty()) {
                Set<BoardPosition> related = new LinkedHashSet<>(boxPositions);
                String reason = "In " + box.getName() + ", digit " + digit
                    + " only appears along " + group.getName()
                    + ", eliminating " + digit + " from other cells in " + group.getName() + ".";
                return Optional.of(
                    HintStep.elimination(getStrategyName(), eliminations, related, reason)
                );
            }
        }
        return Optional.empty();
    }

    private boolean allContainedInGroup(List<BoardPosition> positions, ConstraintGroup group) {
        for (BoardPosition pos : positions) {
            if (!group.contains(pos)) {
                return false;
            }
        }
        return true;
    }

    private Map<BoardPosition, Set<Integer>> findExternalEliminations(
        ConstraintGroup box,
        ConstraintGroup lineGroup,
        int digit,
        Map<BoardPosition, Set<Integer>> candidates
    ) {
        Map<BoardPosition, Set<Integer>> eliminations = new TreeMap<>();
        for (BoardPosition pos : getEmptyPositionsInGroup(lineGroup, candidates)) {
            if (box.contains(pos)) {
                continue;
            }
            Set<Integer> cellCandidates = candidates.get(pos);
            if ((cellCandidates != null) && cellCandidates.contains(digit)) {
                eliminations.put(pos, Set.of(digit));
            }
        }
        return eliminations;
    }
}

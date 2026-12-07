/*
 * Hidden Single hint strategy across every constraint group (including diagonals).
 */
package logic.solver;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.ConstraintGroup;

/**
 * Detects a <em>Hidden Single</em> where a digit can legally occupy only one cell
 * within a {@link ConstraintGroup} (row, column, box, or variant diagonal).
 */
public class HiddenSingleStrategy extends AbstractHintStrategy {

    private static final int RANK = 2;

    /**
     * Creates a new {@code HiddenSingleStrategy}.
     */
    public HiddenSingleStrategy() {
        super("Hidden Single", RANK);
    }

    @Override
    public Optional<HintStep> findHint(
        AbstractSudokuBoard board,
        Map<BoardPosition, Set<Integer>> candidates
    ) {
        int size = board.getSize();
        for (ConstraintGroup group : board.getConstraintGroups()) {
            List<BoardPosition> emptyPositions = getEmptyPositionsInGroup(group, candidates);
            if (emptyPositions.isEmpty()) {
                continue;
            }
            for (int digit = 1; digit <= size; digit++) {
                List<BoardPosition> matching = findPositionsAcceptingDigit(
                    emptyPositions,
                    candidates,
                    digit
                );
                if (matching.size() == 1) {
                    BoardPosition target = matching.get(0);
                    Set<BoardPosition> related = collectGroupRelatedPositions(
                        group,
                        List.of(target)
                    );
                    String reason = "In " + group.getName() + ", digit " + digit
                        + " can only be placed at " + target.toDisplayLabel() + ".";
                    return Optional.of(
                        HintStep.placement(getStrategyName(), target, digit, related, reason)
                    );
                }
            }
        }
        return Optional.empty();
    }

    private List<BoardPosition> findPositionsAcceptingDigit(
        List<BoardPosition> emptyPositions,
        Map<BoardPosition, Set<Integer>> candidates,
        int digit
    ) {
        List<BoardPosition> matching = new ArrayList<>();
        for (BoardPosition pos : emptyPositions) {
            Set<Integer> cellCandidates = candidates.get(pos);
            if ((cellCandidates != null) && cellCandidates.contains(digit)) {
                matching.add(pos);
            }
        }
        return matching;
    }
}

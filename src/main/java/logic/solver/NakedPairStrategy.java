/*
 * Naked Pair hint strategy eliminating pair digits from peer cells in the same group.
 */
package logic.solver;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.ConstraintGroup;

/**
 * Detects a <em>Naked Pair</em> where two cells in the same {@link ConstraintGroup}
 * share the exact same two candidates, eliminating those digits from other group members.
 */
public class NakedPairStrategy extends AbstractHintStrategy {

    private static final int RANK = 3;
    private static final int PAIR_SIZE = 2;

    /**
     * Creates a new {@code NakedPairStrategy}.
     */
    public NakedPairStrategy() {
        super("Naked Pair", RANK);
    }

    @Override
    public Optional<HintStep> findHint(
        AbstractSudokuBoard board,
        Map<BoardPosition, Set<Integer>> candidates
    ) {
        for (ConstraintGroup group : board.getConstraintGroups()) {
            List<BoardPosition> pairCandidates = collectTwoCandidateCells(group, candidates);
            Optional<HintStep> hint = searchPairsInGroup(group, pairCandidates, candidates);
            if (hint.isPresent()) {
                return hint;
            }
        }
        return Optional.empty();
    }

    private List<BoardPosition> collectTwoCandidateCells(
        ConstraintGroup group,
        Map<BoardPosition, Set<Integer>> candidates
    ) {
        List<BoardPosition> result = new ArrayList<>();
        for (BoardPosition pos : getEmptyPositionsInGroup(group, candidates)) {
            Set<Integer> cellCandidates = candidates.get(pos);
            if ((cellCandidates != null) && (cellCandidates.size() == PAIR_SIZE)) {
                result.add(pos);
            }
        }
        return result;
    }

    private Optional<HintStep> searchPairsInGroup(
        ConstraintGroup group,
        List<BoardPosition> pairCandidates,
        Map<BoardPosition, Set<Integer>> candidates
    ) {
        for (int firstIdx = 0; firstIdx < pairCandidates.size(); firstIdx++) {
            BoardPosition first = pairCandidates.get(firstIdx);
            Set<Integer> pairDigits = candidates.get(first);
            for (int secondIdx = firstIdx + 1; secondIdx < pairCandidates.size(); secondIdx++) {
                BoardPosition second = pairCandidates.get(secondIdx);
                if (!pairDigits.equals(candidates.get(second))) {
                    continue;
                }
                Map<BoardPosition, Set<Integer>> eliminations = collectEliminations(
                    group,
                    first,
                    second,
                    pairDigits,
                    candidates
                );
                if (!eliminations.isEmpty()) {
                    Set<BoardPosition> related = new LinkedHashSet<>(List.of(first, second));
                    String reason = "Cells " + first.toDisplayLabel() + " and "
                        + second.toDisplayLabel() + " form a Naked Pair " + pairDigits
                        + " in " + group.getName()
                        + ", eliminating those digits from other cells in that group.";
                    return Optional.of(
                        HintStep.elimination(getStrategyName(), eliminations, related, reason)
                    );
                }
            }
        }
        return Optional.empty();
    }

    private Map<BoardPosition, Set<Integer>> collectEliminations(
        ConstraintGroup group,
        BoardPosition first,
        BoardPosition second,
        Set<Integer> pairDigits,
        Map<BoardPosition, Set<Integer>> candidates
    ) {
        Map<BoardPosition, Set<Integer>> eliminations = new TreeMap<>();
        for (BoardPosition pos : getEmptyPositionsInGroup(group, candidates)) {
            if (pos.equals(first) || pos.equals(second)) {
                continue;
            }
            Set<Integer> removable = new TreeSet<>(candidates.get(pos));
            removable.retainAll(pairDigits);
            if (!removable.isEmpty()) {
                eliminations.put(pos, removable);
            }
        }
        return eliminations;
    }
}

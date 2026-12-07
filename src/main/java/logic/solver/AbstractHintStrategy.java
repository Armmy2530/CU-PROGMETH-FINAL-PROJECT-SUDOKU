/*
 * Shared base class providing candidate-map computation and constraint-group utilities
 * for concrete hint strategies.
 */
package logic.solver;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.ConstraintGroup;

/**
 * Abstract base class for {@link HintStrategy} implementations, eliminating duplicated
 * candidate-map construction and group-scanning helpers across concrete techniques.
 */
public abstract class AbstractHintStrategy implements HintStrategy {

    private final String strategyName;
    private final int difficultyRank;

    /**
     * Constructs a hint strategy with a human-readable name and complexity rank.
     *
     * @param strategyName   display name of the technique
     * @param difficultyRank relative ordering rank (lower means simpler)
     * @throws IllegalArgumentException if name is blank or rank is non-positive
     */
    protected AbstractHintStrategy(String strategyName, int difficultyRank) {
        if ((strategyName == null) || strategyName.isBlank()) {
            throw new IllegalArgumentException("Strategy name must not be blank");
        }
        if (difficultyRank <= 0) {
            throw new IllegalArgumentException("Difficulty rank must be positive");
        }
        this.strategyName = strategyName;
        this.difficultyRank = difficultyRank;
    }

    @Override
    public String getStrategyName() {
        return strategyName;
    }

    @Override
    public int getDifficultyRank() {
        return difficultyRank;
    }

    @Override
    public Optional<HintStep> findHint(AbstractSudokuBoard board) {
        if (board == null) {
            throw new IllegalArgumentException("Board must not be null");
        }
        if (board.hasAnyConflict() || board.isSolved()) {
            return Optional.empty();
        }
        return findHint(board, computeCandidateMap(board));
    }

    /**
     * Computes a mutable candidate map for every empty cell on {@code board}.
     *
     * @param board puzzle board
     * @return ordered map from empty {@link BoardPosition} to sorted candidate digits
     */
    protected Map<BoardPosition, Set<Integer>> computeCandidateMap(AbstractSudokuBoard board) {
        int size = board.getSize();
        Map<BoardPosition, Set<Integer>> map = new LinkedHashMap<>();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (board.getCell(row, col).isEmpty()) {
                    BoardPosition pos = new BoardPosition(row, col);
                    map.put(pos, new TreeSet<>(board.getCandidates(row, col)));
                }
            }
        }
        return map;
    }

    /**
     * Collects all empty positions inside {@code group} that exist in {@code candidates}.
     *
     * @param group      constraint group to inspect
     * @param candidates active candidate map
     * @return list of empty positions inside {@code group}
     */
    protected List<BoardPosition> getEmptyPositionsInGroup(
        ConstraintGroup group,
        Map<BoardPosition, Set<Integer>> candidates
    ) {
        List<BoardPosition> emptyPositions = new ArrayList<>();
        for (BoardPosition pos : group.getPositions()) {
            if (candidates.containsKey(pos)) {
                emptyPositions.add(pos);
            }
        }
        return emptyPositions;
    }

    /**
     * Collects all positions in {@code group} except those listed in {@code excluded}.
     *
     * @param group    constraint group
     * @param excluded positions to omit
     * @return ordered set of supporting group positions
     */
    protected Set<BoardPosition> collectGroupRelatedPositions(
        ConstraintGroup group,
        Collection<BoardPosition> excluded
    ) {
        Set<BoardPosition> related = new LinkedHashSet<>(group.getPositions());
        if (excluded != null) {
            related.removeAll(excluded);
        }
        return related;
    }
}

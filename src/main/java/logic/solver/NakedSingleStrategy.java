/*
 * Naked Single hint strategy: an empty cell with exactly one legal candidate digit.
 */
package logic.solver;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;

/**
 * Detects a <em>Naked Single</em> where an empty cell has only one legal candidate remaining.
 */
public class NakedSingleStrategy extends AbstractHintStrategy {

    private static final int RANK = 1;

    /**
     * Creates a new {@code NakedSingleStrategy}.
     */
    public NakedSingleStrategy() {
        super("Naked Single", RANK);
    }

    @Override
    public Optional<HintStep> findHint(
        AbstractSudokuBoard board,
        Map<BoardPosition, Set<Integer>> candidates
    ) {
        int size = board.getSize();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                BoardPosition pos = new BoardPosition(row, col);
                Set<Integer> cellCandidates = candidates.get(pos);
                if ((cellCandidates != null) && (cellCandidates.size() == 1)) {
                    int digit = cellCandidates.iterator().next();
                    Set<BoardPosition> related = collectBlockingPeers(board, pos);
                    String reason = "Cell " + pos.toDisplayLabel()
                        + " has only one legal candidate (" + digit
                        + ") because all other digits are eliminated by its peers.";
                    return Optional.of(
                        HintStep.placement(getStrategyName(), pos, digit, related, reason)
                    );
                }
            }
        }
        return Optional.empty();
    }

    private Set<BoardPosition> collectBlockingPeers(
        AbstractSudokuBoard board,
        BoardPosition target
    ) {
        Set<BoardPosition> blocking = new LinkedHashSet<>();
        for (BoardPosition peer : board.getPeerPositions(target)) {
            if (!board.getCell(peer).isEmpty()) {
                blocking.add(peer);
            }
        }
        return blocking;
    }
}

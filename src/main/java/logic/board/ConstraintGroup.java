/*
 * Immutable Sudoku uniqueness unit (row, column, box, diagonal, or custom region).
 */
package logic.board;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a named set of {@link BoardPosition}s whose digits must be unique.
 */
public final class ConstraintGroup {

    private final String name;
    private final ConstraintGroupType type;
    private final List<BoardPosition> positions;
    private final Set<BoardPosition> positionSet;

    /**
     * Creates an immutable constraint group.
     *
     * @param name      human-readable region name (e.g., {@code "Row 1"}, {@code "Main Diagonal"})
     * @param type      classification of this constraint group
     * @param positions ordered list of positions belonging to the group
     * @throws IllegalArgumentException if {@code name} is blank or {@code positions} is null/empty
     */
    public ConstraintGroup(String name, ConstraintGroupType type, List<BoardPosition> positions) {
        if ((name == null) || name.isBlank()) {
            throw new IllegalArgumentException("ConstraintGroup name must not be blank");
        }
        if (type == null) {
            throw new IllegalArgumentException("ConstraintGroupType must not be null");
        }
        if ((positions == null) || positions.isEmpty()) {
            throw new IllegalArgumentException("ConstraintGroup positions must not be empty");
        }
        this.name = name;
        this.type = type;
        this.positions = List.copyOf(positions);
        this.positionSet = Collections.unmodifiableSet(new LinkedHashSet<>(this.positions));
    }

    /**
     * Returns the human-readable name of this group.
     *
     * @return group name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the category of this constraint group.
     *
     * @return group type
     */
    public ConstraintGroupType getType() {
        return type;
    }

    /**
     * Returns the unmodifiable ordered list of positions in this group.
     *
     * @return immutable list of positions
     */
    public List<BoardPosition> getPositions() {
        return positions;
    }

    /**
     * Checks in constant time whether the given position belongs to this group.
     *
     * @param position board position to test
     * @return {@code true} if present in this group
     */
    public boolean contains(BoardPosition position) {
        return (position != null) && positionSet.contains(position);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ConstraintGroup other)) {
            return false;
        }
        return Objects.equals(name, other.name)
            && (type == other.type)
            && Objects.equals(positions, other.positions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, type, positions);
    }

    @Override
    public String toString() {
        return name + " (" + type.getDisplayName() + ")";
    }
}

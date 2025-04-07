package ece651.FactorySimulator.Board;

import java.util.Objects;

/**
 * Represents a coordinate on the board.
 * The coordinate is represented by a row and column index.
 */
public class Coordinate {
    private final int row;
    private final int column;

    public Coordinate(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public static Coordinate fromString(String key) {
        String[] parts = key.replace("(", "").replace(")", "").split(", ");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid coordinate format: " + key);
        }
        int row = Integer.parseInt(parts[0]);
        int column = Integer.parseInt(parts[1]);
        return new Coordinate(row, column);
    }

    /**
     * Get the row index of the coordinate.
     * @return the row index
     */
    public int getRow() {
        return row;
    }

    /**
     * Get the column index of the coordinate.
     * @return the column index
     */
    public int getColumn() {
        return column;
    }

    /**
     * Adds the given row and column to the current coordinate and
     * returns a new coordinate.
     * @param row row to be added
     * @param column column to be added
     * @return a new coordinate with the added row and column
     */
    public Coordinate add(int row, int column) {
        return new Coordinate(this.row + row, this.column + column);
    }

    /**
     * Adds the given coordinate to the current coordinate and
     * returns a new coordinate.
     * @param other the coordinate to be added
     * @return a new coordinate with the added row and column
     */
    public Coordinate add(Coordinate other) {
        return new Coordinate(row + other.row, column + other.column);
    }

    /**
     * Subtracts the given row and column from the current coordinate and
     * returns a new coordinate.
     * @param row row to be subtracted
     * @param column column to be subtracted
     * @return a new coordinate with the subtracted row and column
     */
    public Coordinate subtract(int row, int column) {
        return new Coordinate(this.row - row, this.column - column);
    }

    /**
     * Subtracts the given coordinate from the current coordinate and
     * returns a new coordinate.
     * @param other the coordinate to be subtracted
     * @return a new coordinate with the subtracted row and column
     */
    public Coordinate subtract(Coordinate other) {
        return new Coordinate(row - other.row, column - other.column);
    }

    public boolean isValid() {
        return this.row >= 0 && this.column >= 0;
    }

    @Override
    public String toString() {
        return "(" + row +
                ", " + column +
                ')';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Coordinate that = (Coordinate) o;
        return row == that.row && column == that.column;
    }

    @Override
    public int hashCode() {
        return Objects.hash(toString());
    }
}

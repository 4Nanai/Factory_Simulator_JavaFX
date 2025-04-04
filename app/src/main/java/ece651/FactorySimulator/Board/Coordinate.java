package ece651.FactorySimulator.Board;

import java.util.Objects;

public class Coordinate {
    private final int row;
    private final int column;

    public Coordinate(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public Coordinate add(int row, int column) {
        return new Coordinate(this.row + row, this.column + column);
    }

    public Coordinate add(Coordinate other) {
        return new Coordinate(row + other.row, column + other.column);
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

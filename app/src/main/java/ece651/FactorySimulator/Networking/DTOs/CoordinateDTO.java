package ece651.FactorySimulator.Networking.DTOs;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;

public class CoordinateDTO {
    @JsonProperty("row")
    private Integer row;

    @JsonProperty("column")
    private Integer column;

    public CoordinateDTO() {
    }

    public CoordinateDTO(Integer row, Integer column) {
        this.row = row;
        this.column = column;
    }

    public CoordinateDTO(Coordinate coordinate) {
        this.row = coordinate.getRow();
        this.column = coordinate.getColumn();
    }

    public Integer getRow() {
        return row;
    }

    public void setRow(Integer row) {
        this.row = row;
    }

    public Integer getColumn() {
        return column;
    }

    public void setColumn(Integer column) {
        this.column = column;
    }

    public Coordinate toLogicCoordinate() {
        return new Coordinate(this.row, this.column);
    }
}

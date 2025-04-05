package ece651.FactorySimulator.Board;

import ece651.FactorySimulator.Board.Visitors.IPlaceableVisitor;

public interface IPlaceable {
//    @JsonIgnore
//    default boolean isStackable() {
//        return false;
//    }
    void addToBoard(SimulationBoard board);
    void accept(IPlaceableVisitor visitor);
}

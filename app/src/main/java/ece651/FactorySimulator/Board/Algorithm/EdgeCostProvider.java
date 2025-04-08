package ece651.FactorySimulator.Board.Algorithm;

import ece651.FactorySimulator.Board.Coordinate;

// TODO: get the board or something implement it
// provides the weight associated with a edge between grid nodes
// in our particular case: 1 for edge between normal neighboring nodes
//                         0 for edge stepping into existing route from a proper direction
//                          infinity for stepping into existing route from a improper direction/stepping into building (normally)
//                          for the final step version, stepping into building gives no penalty
//                          throw Illegal argument for
//
public interface EdgeCostProvider {
    int getCost(Coordinate from, Coordinate to);
    int getCostFinalStep(Coordinate from, Coordinate to);
}

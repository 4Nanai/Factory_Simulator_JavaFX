package ece651.FactorySimulator.Board.Path;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Buildings.Building;

import java.util.ArrayList;
import java.util.List;

public class PathDeconstructor {
    public static boolean deleteConnection(SimulationBoard board, Building src, Building dest) {
        if (src == null || dest == null || board == null) {
            return false;
        }
        Coordinate srcCoordinate = src.getCoordinate();
        Coordinate destCoordinate = dest.getCoordinate();
        if (srcCoordinate == null || destCoordinate == null) {
            return false;
        }
        if (srcCoordinate.equals(destCoordinate)) {
            return false;
        }
        List<Path> toDelete = new ArrayList<>();
        for (Path path : board.getPaths()) {
            if (path.getStartPoint().equals(srcCoordinate)
            && path.getEndPoint().equals(destCoordinate)) {
                toDelete.add(path);
            }
        }
        for(Path path : toDelete) {
            deleteConnectionInBoard(board, path);
            board.getPaths().remove(path);
        }
        board.updateConnection();
        dest.removeSource(src);
        return true;
    }

    private static void deleteConnectionInBoard(SimulationBoard board, Path path) {
        for (Coordinate coordinate : path.path) {
            board.removePassable(coordinate);
        }
    }
}

package ece651.FactorySimulator.Board.Path;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Buildings.Building;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class PathDisconnector {
    public static List<Path> deleteConnection(SimulationBoard board, Building src, Building dest) {
        if (src == null || dest == null || board == null) {
            return List.of();
        }
        Coordinate srcCoordinate = src.getCoordinate();
        Coordinate destCoordinate = dest.getCoordinate();
        if (srcCoordinate == null || destCoordinate == null) {
            return List.of();
        }
        if (srcCoordinate.equals(destCoordinate)) {
            return List.of();
        }
        List<Path> allPaths = board.getPaths();
        List<Path> deletePaths = new ArrayList<>();
        Iterator<Path> iterator = allPaths.iterator();
        while (iterator.hasNext()) {
            Path path = iterator.next();
            if (path.getStartPoint().equals(srcCoordinate)
                    && path.getEndPoint().equals(destCoordinate)) {
                deleteConnectionInBoard(board, path);
                deletePaths.add(path);
                iterator.remove();
            }
        }
        board.updateConnection();
        dest.removeSource(src);
        return deletePaths;
    }

    private static void deleteConnectionInBoard(SimulationBoard board, Path path) {
        for (Coordinate coordinate : path.path) {
            board.removePassable(coordinate);
        }
    }
}

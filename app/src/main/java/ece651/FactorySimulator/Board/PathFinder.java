package ece651.FactorySimulator.Board;

import ece651.FactorySimulator.Board.Path.Path;
import ece651.FactorySimulator.Board.Path.Routes.IPassable;
import ece651.FactorySimulator.Board.Path.Routes.RouteFlow;

import java.util.*;

public class PathFinder {
    public static Path findShortestPath(SimulationBoard board, Coordinate start, Coordinate end) {
        Map<Coordinate, IPlaceable> placeableMap = board.getPlaceableMap();
        Queue<Coordinate> queue = new LinkedList<>();
        Map<Coordinate, Coordinate> cameFrom = new HashMap<>();
        Set<Coordinate> visited = new HashSet<>();

        initialize(start, queue, visited, cameFrom);

        // BFS 搜索
        while (!queue.isEmpty()) {
            Coordinate current = queue.poll();

            // 检查当前格子的上下左右是否有一个是endPoint
            for (int[] dir : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                Coordinate neighbor = current.add(dir[0], dir[1]);
                if (neighbor.equals(end)) {
                    cameFrom.put(end, current); // 记录endPoint的前驱
                    return reconstructPath(cameFrom, start, end);
                }
            }

            IPlaceable placeable = placeableMap.get(current);
            if (placeable instanceof IPassable passable) {
                RouteFlow routeFlow = passable.getRouteDirection();

                for (Coordinate neighbor : getNeighbors(current, routeFlow)) {
                    if (!visited.contains(neighbor) && placeableMap.containsKey(neighbor) && placeableMap.get(neighbor) instanceof IPassable) {
                        queue.add(neighbor);
                        visited.add(neighbor);
                        cameFrom.put(neighbor, current);
                    }
                }
            }
        }

        throw new IllegalArgumentException("No path found from " + start + " to " + end);
    }

    private static void initialize(Coordinate start, Queue<Coordinate> queue, Set<Coordinate> visited, Map<Coordinate, Coordinate> cameFrom) {
        int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

        // 从 startPoint 的上下左右四个方向开始
        for (int[] dir : directions) {
            Coordinate neighbor = start.add(dir[0], dir[1]);
            queue.add(neighbor);
            visited.add(neighbor);
            cameFrom.put(neighbor, start);
        }
    }

    private static Path reconstructPath(Map<Coordinate, Coordinate> cameFrom, Coordinate start, Coordinate end) {
        Path path = new Path();
        path.setStartPoint(start);
        for (Coordinate at = cameFrom.get(end); at != start; at = cameFrom.get(at)) {
            path.pushBack(at);
        }
        path.reversePath();
        path.setEndPoint(end); // Assuming setEndPoint is a method in List<Coordinate>
        return path;
    }

    private static List<Coordinate> getNeighbors(Coordinate current, RouteFlow routeFlow) {
        List<Coordinate> neighbors = new ArrayList<>();
        if (routeFlow.isNORTH_OUT()) {
            neighbors.add(current.add(-1, 0));
        }
        if (routeFlow.isSOUTH_OUT()) {
            neighbors.add(current.add(1, 0));
        }
        if (routeFlow.isEAST_OUT()) {
            neighbors.add(current.add(0, 1));
        }
        if (routeFlow.isWEST_OUT()) {
            neighbors.add(current.add(0, -1));
        }
        return neighbors;
    }
}
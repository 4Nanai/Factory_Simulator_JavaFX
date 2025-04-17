package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.GUI.BoardTileContent;
import ece651.FactorySimulator.GUI.ControlPairs;
import ece651.FactorySimulator.GUI.Events.OnBoardClicked;
import ece651.FactorySimulator.GUI.Events.OnTileRightClicked;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;

import java.io.IOException;
import java.util.*;

public class BoardController {

    @FXML
    private ScrollPane boardScrollPane;

    @FXML
    private GridPane boardGrid;

    private final int width;
    private final int height;

    private double scrollLastX, scrollLastY;
    private boolean scrolling = false;

    private final Map<Coordinate, ControlPairs<? extends BaseTileController>> tileMap = new HashMap<>();

    private Set<Coordinate> highlightedCoords = new HashSet<>();

    private ContextMenu activeContextMenu = null;

    private boolean isValidCoord(Coordinate coord) {
        return coord.getColumn() >= 0 && coord.getColumn() < width && coord.getRow() >= 0 && coord.getRow() < height;
    }

    public BoardController(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @FXML
    public void initialize() {
        setupBoard();
        setupDragToScroll();
    }

    private void setupBoard() {
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                putAt(new Coordinate(row, col), null);
            }
        }
    }

    private void setupDragToScroll() {
        boardScrollPane.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                boardGrid.fireEvent(new OnBoardClicked(OnBoardClicked.ON_BORDER_CLICKED, null));
            }
        });

        boardScrollPane.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (event.getButton() == MouseButton.MIDDLE) {
                scrolling = true;
                scrollLastX = event.getScreenX();
                scrollLastY = event.getScreenY();
                event.consume();
            }
        });

        boardScrollPane.addEventFilter(MouseEvent.MOUSE_RELEASED, event -> {
            if (event.getButton() == MouseButton.MIDDLE) {
                scrolling = false;
                event.consume();
            }
        });

        boardScrollPane.addEventFilter(MouseEvent.MOUSE_MOVED, event -> {
            if (scrolling) {
                double deltaX = (scrollLastX - event.getScreenX()) / boardScrollPane.getWidth();
                double deltaY = (scrollLastY - event.getScreenY()) / boardScrollPane.getHeight();

                boardScrollPane.setHvalue(boardScrollPane.getHvalue() + deltaX);
                boardScrollPane.setVvalue(boardScrollPane.getVvalue() + deltaY);

                scrollLastX = event.getScreenX();
                scrollLastY = event.getScreenY();
                event.consume();
            }
        });

        boardScrollPane.addEventFilter(MouseEvent.MOUSE_DRAGGED, event -> {
            if (event.getButton() == MouseButton.MIDDLE) {
                double deltaX = (scrollLastX - event.getScreenX()) / boardScrollPane.getWidth();
                double deltaY = (scrollLastY - event.getScreenY()) / boardScrollPane.getHeight();

                boardScrollPane.setHvalue(boardScrollPane.getHvalue() + deltaX);
                boardScrollPane.setVvalue(boardScrollPane.getVvalue() + deltaY);

                scrollLastX = event.getScreenX();
                scrollLastY = event.getScreenY();
                event.consume();
            }
        });

        boardScrollPane.setPannable(false);
        boardGrid.setPickOnBounds(false);
    }

    /**
     * Resets the board by clearing all tiles and reinitializing the board.
     */
    public void resetBoard() {
        tileMap.clear();
        boardGrid.getChildren().clear();

        setupBoard();
    }

    public <T extends BaseTileController> boolean putAt(Coordinate coord, ControlPairs<T> controlPair) {
        if (!isValidCoord(coord)) {
            return false;
        }

        removeAt(coord);

        Node newNode;
        if (controlPair == null) {
            newNode = new Pane();
            newNode.getStyleClass().add("tile");
            newNode.getStyleClass().add("tile-empty");
        }
        else {
            newNode = controlPair.getNode();
        }

        newNode.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                BoardTileContent<T> content = new BoardTileContent<>(coord, controlPair);
                boardGrid.fireEvent(new OnBoardClicked(OnBoardClicked.ON_TILE_CLICKED, content));
                event.consume();
            } else if (event.getButton() == MouseButton.SECONDARY) {
                BoardTileContent<T> content = new BoardTileContent<>(coord, controlPair);
                boardGrid.fireEvent(new OnTileRightClicked(content, event.getScreenX(), event.getScreenY()));
                event.consume();
            }
        });

        GridPane.setColumnIndex(newNode, coord.getColumn());
        GridPane.setRowIndex(newNode, coord.getRow());
        boardGrid.getChildren().add(newNode);
        tileMap.put(coord, controlPair);
        setHighlight(coord, highlightedCoords.contains(coord));

        return true;
    }

    /**
     * Removes the tile at the specified coordinate from the board.
     * @param coord The coordinate of the tile to remove.
     */
    public void removeAt(Coordinate coord) {
        // Remove the existing tile
        ControlPairs<? extends BaseTileController> existingTile = tileMap.remove(coord);
        if (existingTile != null) {
            boardGrid.getChildren().remove(existingTile.getNode());
            existingTile.getNode().setOnMouseClicked(null);
        }
    }

    @SuppressWarnings("unchecked")
    public <T> ControlPairs<T> getAt(Coordinate coord) {
        if (!isValidCoord(coord)) {
            return null;
        }

        return (ControlPairs<T>) tileMap.get(coord);
    }

    public int getBoardWidth() {
        return width;
    }

    public int getBoardHeight() {
        return height;
    }

    public ScrollPane getBoardScrollPane() {
        return boardScrollPane;
    }

    public GridPane getBoardGrid() {
        return boardGrid;
    }

    public void setHighlight(Coordinate coord, boolean highlighted) {
        if (!isValidCoord(coord)) {
            return;
        }

        ControlPairs<? extends BaseTileController> tile = tileMap.get(coord);
        if (tile != null) {
            tile.getController().setHighlight(highlighted);
        }
        else {
            Node emptyTile = boardGrid.getChildren().stream()
                    .filter(node -> GridPane.getColumnIndex(node) == coord.getColumn()
                            && GridPane.getRowIndex(node) == coord.getRow())
                    .findFirst()
                    .orElse(null);
            if (emptyTile != null) {
                if(highlighted) {
                    emptyTile.getStyleClass().add("highlighted");
                } else {
                    emptyTile.getStyleClass().remove("highlighted");
                }
            }
        }
        if (highlighted) {
            highlightedCoords.add(coord);
        } else {
            highlightedCoords.remove(coord);
        }
    }

    public boolean isHighlighted(Coordinate coord) {
        return highlightedCoords.contains(coord);
    }

    public Set<Coordinate> getHighlightedCoords() {
        return Collections.unmodifiableSet(highlightedCoords);
    }

    public Coordinate getFirstHighlightedCoord() {
        return highlightedCoords.isEmpty() ? null : highlightedCoords.iterator().next();
    }

    public void clearHighlights() {
        for (Coordinate coord : highlightedCoords) {
            setHighlight(coord, false);
        }
        highlightedCoords.clear();
    }

    public void addOnTileClickedHandler(EventHandler<OnBoardClicked> handler) {
        boardGrid.addEventHandler(OnBoardClicked.ON_TILE_CLICKED, handler);
    }

    public void addOnBorderClickedHandler(EventHandler<OnBoardClicked> handler) {
        boardGrid.addEventHandler(OnBoardClicked.ON_BORDER_CLICKED, handler);
    }

    public void removeOnTileClickedHandler(EventHandler<OnBoardClicked> handler) {
        boardGrid.removeEventHandler(OnBoardClicked.ON_TILE_CLICKED, handler);
    }

    public void removeOnBorderClickedHandler(EventHandler<OnBoardClicked> handler) {
        boardGrid.removeEventHandler(OnBoardClicked.ON_BORDER_CLICKED, handler);
    }

    public static ControlPairs<BoardController> createInstance(int width, int height) throws IOException {
        FXMLLoader loader = new FXMLLoader(BoardController.class.getResource("/ui/ucBoard.fxml"));
        loader.setControllerFactory(param -> new BoardController(width, height));
        Node node = loader.load();
        BoardController controller = loader.getController();
        return new ControlPairs<>(node, controller);
    }
}

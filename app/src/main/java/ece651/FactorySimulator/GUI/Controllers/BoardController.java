package ece651.FactorySimulator.GUI.Controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class BoardController {

    @FXML
    private ScrollPane boardScrollPane;

    @FXML
    private GridPane boardGrid;

    private final int width;
    private final int height;

    private double scrollLastX, scrollLastY;
    private boolean scrolling = false;

    private Map<Long, ControlPairs<?>> tileMap = new HashMap<>();

    private boolean isValidCoord(int col, int row) {
        return col >= 0 && col < width && row >= 0 && row < height;
    }

    private long coordToKey(int col, int row) {
        return ((long) col << 32) | row;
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
                putAt(col, row, null);
            }
        }
    }

    private void setupDragToScroll() {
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

    public <T> boolean putAt(int col, int row, ControlPairs<T> controlPair) {
        if (!isValidCoord(col, row)) {
            return false;
        }

        if(controlPair == null) {
            Pane tile = new Pane();
            tile.getStyleClass().add("tile");
            tile.getStyleClass().add("tile-empty");
            boardGrid.add(tile, col, row);

            tileMap.put(coordToKey(col, row), new ControlPairs<>(tile, null));
        }
        else {
            boardGrid.getChildren().removeIf(node ->
                    GridPane.getColumnIndex(node) == col && GridPane.getRowIndex(node) == row
            );

            Node node = controlPair.getNode();
            boardGrid.add(node, col, row);

            tileMap.put(coordToKey(col, row), controlPair);
        }

        return true;
    }

    @SuppressWarnings("unchecked")
    public <T> ControlPairs<T> getAt(int x, int y) {
        if (!isValidCoord(x, y)) {
            return null;
        }

        return (ControlPairs<T>) tileMap.get(coordToKey(x, y));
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

    public static ControlPairs<BoardController> createInstance(int width, int height) throws IOException {
        FXMLLoader loader = new FXMLLoader(RoadTileController.class.getResource("/ui/ucBoard.fxml"));
        loader.setControllerFactory(param -> new BoardController(width, height));
        Node roadBlock = loader.load();
        BoardController controller = loader.getController();
        return new ControlPairs<>(roadBlock, controller);
    }
}

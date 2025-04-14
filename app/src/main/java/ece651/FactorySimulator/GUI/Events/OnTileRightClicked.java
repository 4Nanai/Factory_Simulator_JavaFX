package ece651.FactorySimulator.GUI.Events;

import ece651.FactorySimulator.GUI.BoardTileContent;
import ece651.FactorySimulator.GUI.Controllers.BaseTileController;
import javafx.event.Event;
import javafx.event.EventType;

public class OnTileRightClicked extends Event {
    public static final EventType<OnTileRightClicked> TILE_RIGHT_CLICKED =
            new EventType<>(Event.ANY, "TILE_RIGHT_CLICKED");

    private final BoardTileContent<? extends BaseTileController> content;
    private final double screenX;
    private final double screenY;

    public OnTileRightClicked(BoardTileContent<? extends BaseTileController> content, double screenX, double screenY) {
        super(TILE_RIGHT_CLICKED);
        this.content = content;
        this.screenX = screenX;
        this.screenY = screenY;
    }

    public BoardTileContent<? extends BaseTileController> getContent() {
        return content;
    }

    public double getScreenX() {
        return screenX;
    }

    public double getScreenY() {
        return screenY;
    }
}
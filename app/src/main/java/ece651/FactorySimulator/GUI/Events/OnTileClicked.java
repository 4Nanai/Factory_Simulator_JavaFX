package ece651.FactorySimulator.GUI.Events;

import ece651.FactorySimulator.GUI.BoardTileContent;
import ece651.FactorySimulator.GUI.Controllers.BaseTileController;
import javafx.event.Event;
import javafx.event.EventType;

public class OnTileClicked extends Event {
    public static final EventType<OnTileClicked> ON_TILE_CLICKED =
            new EventType<>(Event.ANY, "ON_TILE_CLICKED");

    private final BoardTileContent<? extends BaseTileController> content;

    public OnTileClicked(BoardTileContent<? extends BaseTileController> content) {
        super(ON_TILE_CLICKED);
        this.content = content;
    }

    public BoardTileContent<? extends BaseTileController> getContent() {
        return content;
    }
}

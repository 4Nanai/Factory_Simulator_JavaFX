package ece651.FactorySimulator.GUI.Events;

import ece651.FactorySimulator.GUI.BoardTileContent;
import ece651.FactorySimulator.GUI.Controllers.BaseTileController;
import javafx.event.Event;
import javafx.event.EventType;

public class OnBoardClicked extends Event {
    public static final EventType<OnBoardClicked> ON_TILE_CLICKED =
            new EventType<>(Event.ANY, "ON_TILE_CLICKED");
    public static final EventType<OnBoardClicked> ON_BORDER_CLICKED =
            new EventType<>(Event.ANY, "ON_BORDER_CLICKED");

    private final BoardTileContent<? extends BaseTileController> content;

    public OnBoardClicked(EventType<OnBoardClicked> subType, BoardTileContent<? extends BaseTileController> content) {
        super(subType);
        this.content = content;
    }

    public BoardTileContent<? extends BaseTileController> getContent() {
        return content;
    }
}

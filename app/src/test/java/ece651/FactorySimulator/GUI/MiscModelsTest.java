package ece651.FactorySimulator.GUI;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.GUI.Controllers.BaseTileController;
import ece651.FactorySimulator.GUI.Events.OnTileClicked;
import javafx.scene.Node;
import javafx.scene.control.Label;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MiscModelsTest {

    @Test
    void test() {
        Node node = new Label();
        BaseTileController controller = new BaseTileController();
        ControlPairs<BaseTileController> controlPairs = new ControlPairs<>(node, controller);
        Coordinate coord = new Coordinate(0, 0);
        assertEquals(node, controlPairs.getNode());
        assertEquals(controller, controlPairs.getController());

        BoardTileContent<BaseTileController> content = new BoardTileContent<>(coord, controlPairs);
        assertEquals(coord, content.getCoord());
        assertEquals(controlPairs, content.getControlPairs());

        OnTileClicked event = new OnTileClicked(content);
        assertEquals(content, event.getContent());
    }
}
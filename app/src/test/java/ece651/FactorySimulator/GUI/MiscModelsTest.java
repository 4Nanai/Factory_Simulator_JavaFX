package ece651.FactorySimulator.GUI;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.GUI.Controllers.BaseTileController;
import ece651.FactorySimulator.GUI.Events.OnBoardClicked;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;

import static org.junit.jupiter.api.Assertions.*;

@Disabled
@ExtendWith(ApplicationExtension.class)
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

        OnBoardClicked event = new OnBoardClicked(OnBoardClicked.ON_TILE_CLICKED, content, MouseButton.PRIMARY);
        assertEquals(content, event.getContent());
    }
}

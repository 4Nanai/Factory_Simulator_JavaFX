package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.GUI.ControlPairs;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static ece651.FactorySimulator.GUI.Controllers.RoadTileController.Direction;

@Disabled
@ExtendWith(ApplicationExtension.class)
public class TileControllersTest {

    private RoadTileController controller;
    private StackPane rootPane;

    @Start
    private void start(Stage stage) throws IOException {
        ControlPairs<RoadTileController> pair = RoadTileController.createInstance();
        rootPane = (StackPane) pair.getNode();
        controller = pair.getController();
        Scene scene = new Scene(rootPane);
        stage.setScene(scene);
        stage.show();
    }

    private Text getIndicatorByName(String fieldName) throws Exception {
        Field field = RoadTileController.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return (Text) field.get(controller);
    }

    private boolean isIndicatorActive(String fieldName) throws Exception {
        Text textIndicator = getIndicatorByName(fieldName);
        return textIndicator.getStyleClass().contains("active");
    }

    @Test
    void testInitialize() throws Exception {
        for(Direction direction : Direction.values()) {
            String name = direction.toString().toLowerCase();
            assertFalse(isIndicatorActive(name));
        }
    }

    @Test
    void testActivateDeactivateDirection() throws Exception {
        for(Direction direction : Direction.values()) {
            String name = direction.toString().toLowerCase();

            controller.activateDirection(direction);
            assertTrue(isIndicatorActive(name));

            controller.deactivateDirection(direction);
            assertFalse(isIndicatorActive(name));
        }
    }

    @Test
    void testDeactivateAllDirections() throws Exception {
        for (Direction direction : Direction.values()) {
            controller.activateDirection(direction);
        }

        controller.deactivateAllDirections();

        for(Direction direction : Direction.values()) {
            String name = direction.toString().toLowerCase();
            assertFalse(isIndicatorActive(name));
        }
    }

    @Test
    void testHighlight() {
        controller.setHighlight(true);
        assertTrue(controller.isHighlighted());
        assertTrue(rootPane.getStyleClass().contains("highlighted"));

        controller.setHighlight(false);
        assertFalse(controller.isHighlighted());
        assertFalse(rootPane.getStyleClass().contains("highlighted"));
    }
}

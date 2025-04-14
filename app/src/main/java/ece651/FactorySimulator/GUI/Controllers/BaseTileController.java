package ece651.FactorySimulator.GUI.Controllers;

import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;

public class BaseTileController {
    @FXML
    private StackPane rootPane;

    private boolean isHighlighted = false;

    public void setHighlight(boolean active) {
        isHighlighted = active;
        if (active) {
            rootPane.getStyleClass().add("highlighted");
        } else {
            rootPane.getStyleClass().remove("highlighted");
        }
    }

    public boolean isHighlighted() {
        return isHighlighted;
    }
}

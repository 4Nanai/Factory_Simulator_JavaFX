package ece651.FactorySimulator.GUI.Controllers;

import javafx.scene.Node;

public class ControlPairs<T> {
    private final Node node;
    private final T controller;

    public ControlPairs(Node node, T controller) {
        this.node = node;
        this.controller = controller;
    }

    public Node getNode() {
        return node;
    }

    public T getController() {
        return controller;
    }
}

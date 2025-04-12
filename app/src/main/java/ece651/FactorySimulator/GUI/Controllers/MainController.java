package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.IPlaceable;
import ece651.FactorySimulator.Board.Routes.IPassable;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.GUI.ControlPairs;
import ece651.FactorySimulator.GUI.Events.OnTileClicked;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

public class MainController {

    @FXML
    private BorderPane mainContent;

    @FXML
    private Label lblCurrentStep;

    @FXML
    private Button btnStep;

    @FXML
    private Button btnStepMultiple;

    @FXML
    private Button btnFinish;

    @FXML
    private Button btnBuilding;

    @FXML
    private Button btnRouting;

    @FXML
    private Button btnLoad;

    @FXML
    private Button btnSave;

    @FXML
    private Button btnSettings;

    @FXML
    private StackPane boardContainer;

    @FXML
    private Label lblHint;

    @FXML
    private StackPane hintContainer;

    @FXML
    private StackPane logPanelContainer;

    @FXML
    private HBox topToolbar;

    @FXML
    private HBox bottomStrip;

    private Stage primaryStage;
    private ControlPairs<BoardController> boardPair;
    private ControlPairs<LogPanelController> logPanelPair;

    private FactorySimulationData data;
    private int currentStep = 0;

    public MainController(Stage primaryStage, FactorySimulationData data) {
        this.primaryStage = primaryStage;
        this.data = data;
    }

    @FXML
    public void initialize() throws IOException {
        setupPercentageBasedSizing();

        boardPair = BoardController.createInstance(data.getBoardWidth(), data.getBoardHeight());
        setBoardNode(boardPair.getNode());
        logPanelPair = LogPanelController.createInstance();
        setLogPanelNode(logPanelPair.getNode());

        initEntireBoard();
        reevaluateStepAvailability();

        btnStep.setOnAction(this::onStepClicked);
        btnStepMultiple.setOnAction(this::onStepMultipleClicked);
        btnFinish.setOnAction(this::onFinishClicked);
        btnBuilding.setOnAction(this::onBuildingClicked);
        btnRouting.setOnAction(this::onRoutingClicked);
        btnLoad.setOnAction(this::onLoadClicked);
        btnSave.setOnAction(this::onSaveClicked);
        btnSettings.setOnAction(this::onSettingsClicked);
        boardPair.getController().addOnTileClickedHandler(this::onBoardTileClicked);
    }

    private void syncModelBoardToUIBoard(Coordinate coord) {
        SimulationBoard simulationBoard = data.getSimulationBoard();
        BoardController boardController = boardPair.getController();
        IPlaceable item = simulationBoard.getPlaceableAt(coord);
        if(item instanceof Building) {
            ControlPairs<BuildingTileController> buildingTile = BuildingTileController.createInstance(((Building) item).getName());
            boardController.putAt(coord, buildingTile);
        }
        else if(item instanceof IPassable) {
            ControlPairs<RoadTileController> roadTile = RoadTileController.createInstance();
            roadTile.getController().setRouteDirection(((IPassable) item).getRouteDirection());
            boardController.putAt(coord, roadTile);
        }
    }

    private void initEntireBoard() {
        for(Coordinate coord:  data.getSimulationBoard().getPlaceableMap().keySet()) {
            syncModelBoardToUIBoard(coord);
        }
    }

    private void setupPercentageBasedSizing() {
        bottomStrip.widthProperty().addListener((obs, oldVal, newVal) -> {
            double width = newVal.doubleValue();
            double effectiveWidth = width - 20;
            double halfWidth = effectiveWidth / 2;

            hintContainer.setPrefWidth(halfWidth);
            hintContainer.setMaxWidth(halfWidth);
            logPanelContainer.setPrefWidth(halfWidth);
            logPanelContainer.setMaxWidth(halfWidth);
        });
    }

    private void updateStep(int step, boolean finished) {
        lblCurrentStep.setText((finished ? "Simulation Finished" : "Current Step") + ": " + step);
    }

    private void updateHint(String hint) {
        lblHint.setText(hint);
    }

    private void setBoardNode(Node boardNode) {
        boardContainer.getChildren().clear();
        boardContainer.getChildren().add(boardNode);
    }

    private void setLogPanelNode(Node logPanelNode) {
        logPanelContainer.getChildren().clear();
        logPanelContainer.getChildren().add(logPanelNode);
    }

    private void log(LogPanelController.LogLevel level, String message) {
        logPanelPair.getController().addMessage(level, message);
    }

    public void setLogPanelOverlayContainer(StackPane overlayContainer) {
        logPanelPair.getController().setOverlayContainer(overlayContainer);
    }

    private void reevaluateStepAvailability() {
        // TODO: Update building ready logic
        for(Building b : data.getBuildings()) {
            if(!b.isReadyToContinue()) {
                btnStep.setDisable(true);
                btnStepMultiple.setDisable(true);
                btnFinish.setDisable(true);
                updateHint("Building " + b.getName() + " should be connected to a source.");
                return;
            }
        }

        btnStep.setDisable(false);
        btnStepMultiple.setDisable(false);
        btnFinish.setDisable(false);
    }

    public static ControlPairs<MainController> createInstance(Stage primaryStage, FactorySimulationData data) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainController.class.getResource("/ui/frmMain.fxml"));
        loader.setControllerFactory(param -> new MainController(primaryStage, data));
        Node node = loader.load();
        MainController controller = loader.getController();
        return new ControlPairs<>(node, controller);
    }


    // ============= Application Logic ==============

    private void onStepClicked(ActionEvent event) {
        log(LogPanelController.LogLevel.INFO, "Step button clicked");
        currentStep++;
        updateStep(currentStep, false);
    }

    private void onStepMultipleClicked(ActionEvent event) {
        StepMultipleController.show(primaryStage, (val) -> {
            currentStep += val;
            updateStep(currentStep, false);
        });
    }

    private void onFinishClicked(ActionEvent event) {
        log(LogPanelController.LogLevel.INFO, "Finish button clicked");
        updateStep(currentStep, true);
    }

    private void onBuildingClicked(ActionEvent event) {
        Coordinate selectedCoord = boardPair.getController().getFirstHighlightedCoord();
        if(selectedCoord != null && data.getSimulationBoard().getPlaceableAt(selectedCoord) == null) {
            AtomicReference<String> buildingName = new AtomicReference<>();
            AtomicReference<String> buildingType = new AtomicReference<>();
            BuildBuildingController.show(primaryStage,
                    data.getBuildingTypes().keySet(),
                    name -> {
                        if(data.getBuildingMap().containsKey(name)) {
                            throw new IllegalArgumentException("Already exists");
                        }
                        buildingName.set(name);
                    },
                    buildingType::set);
            if(buildingName.get() != null && buildingType.get() != null) {
                data.getBuildingFactory().create(buildingName.get(),
                        data.getBuildingTypes().get(buildingType.get()),
                        selectedCoord, data).addToBoard(data.getSimulationBoard());
                syncModelBoardToUIBoard(selectedCoord);
            }
        }
    }

    private void onRoutingClicked(ActionEvent event) {
        log(LogPanelController.LogLevel.INFO, "Routing button clicked");
        updateHint("Select a tile to route.");
    }

    private void onLoadClicked(ActionEvent event) {
        log(LogPanelController.LogLevel.INFO, "Load button clicked");
        updateHint("Loading simulation...");
    }

    private void onSaveClicked(ActionEvent event) {
        log(LogPanelController.LogLevel.INFO, "Save button clicked");
        updateHint("Saving simulation...");
    }

    private void onSettingsClicked(ActionEvent event) {
        SetBuildingPropertyController.show(primaryStage,
                "Example",
                Set.of("Recipe1", "Recipe2"),
                "Recipe1",
                Set.of("Source1", "Source2"),
                SetBuildingPropertyController.DEFAULT_SELECTION_POLICY,
                s -> {
                    if(s.equals("Example2")) {
                        throw new IllegalArgumentException("Already exists");
                    }
                    log(LogPanelController.LogLevel.INFO, "New building name: " + s);
                },
                s -> {
                    log(LogPanelController.LogLevel.INFO, "New recipe policy: " + s);
                },
                s -> {
                    log(LogPanelController.LogLevel.INFO, "New source policy: " + s);
                });
    }

    private void onBoardTileClicked(OnTileClicked event) {
        Coordinate selectedCoord = event.getContent().getCoord();
        boardPair.getController().clearHighlights();
        boardPair.getController().setHighlight(selectedCoord, true);

        // Building enable: has buildable types, and no building at selected coord
        boolean hasBuildableTypes = !data.getBuildingTypes().isEmpty();
        boolean isEmptyCoord = data.getSimulationBoard().getPlaceableAt(selectedCoord) == null;
        btnBuilding.setDisable(!(hasBuildableTypes && isEmptyCoord));

        // Routing enable: selected coord is a building, and has at least one source to connect

    }
}

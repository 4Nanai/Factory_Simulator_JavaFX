package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.IPlaceable;
import ece651.FactorySimulator.Board.Routes.IPassable;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.GUI.ControlPairs;
import ece651.FactorySimulator.GUI.Events.OnTileClicked;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.FIFORecipeSelectionPolicy;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.IRecipeSelectionPolicy;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.ReadyRecipeSelectionPolicy;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.SJFRecipeSelectionPolicy;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.ISourceSelectionPolicy;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.QlenSourceSelectionPolicy;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.RecursivelatSourceSelectionPolicy;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.SimplelatSourceSelectionPolicy;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Set;
import java.util.Map;
import java.util.HashMap;
import java.util.HashSet;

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

    private final Map<Long, ControlPairs<? extends BaseTileController>> tileMap = new HashMap<>();

    private Set<Coordinate> highlightedCoords = new HashSet<>();
    private Coordinate selectedCoordinate = null;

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

    private void initEntireBoard() {
        SimulationBoard simulationBoard = data.getSimulationBoard();
        BoardController boardController = boardPair.getController();
        for(Coordinate coord:  simulationBoard.getPlaceableMap().keySet()) {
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
        log(LogPanelController.LogLevel.INFO, "Building button clicked");
        updateHint("Select a tile to build on.");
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
        if (selectedCoordinate == null) {
            log(LogPanelController.LogLevel.WARNING, "Please select a building first");
            updateHint("Select a building before clicking Settings");
            return;
        }
        
        // Get the building at the selected coordinate
        IPlaceable placeable = data.getSimulationBoard().getPlaceableAt(selectedCoordinate);
        if (!(placeable instanceof Building)) {
            log(LogPanelController.LogLevel.WARNING, "Selected tile does not contain a building");
            updateHint("Please select a building tile");
            return;
        }
        
        Building building = (Building) placeable;
        
        // Get recipe policies
        Set<String> recipePolicies = getRecipePolicyNames();
        String currentRecipePolicy = building.getRecipeSelectionPolicy() != null ? 
                building.getRecipeSelectionPolicy().getClass().getSimpleName() : 
                SetBuildingPropertyController.DEFAULT_SELECTION_POLICY;
        
        // Get source policies
        Set<String> sourcePolicies = getSourcePolicyNames();
        String currentSourcePolicy = building.getSourceSelectionPolicy() != null ? 
                building.getSourceSelectionPolicy().getClass().getSimpleName() : 
                SetBuildingPropertyController.DEFAULT_SELECTION_POLICY;
        
        SetBuildingPropertyController.show(primaryStage,
                building.getName(),
                sourcePolicies,
                currentSourcePolicy,
                recipePolicies,
                currentRecipePolicy,
                newName -> {
                    // Check if the name is already used by other buildings
                    if (!newName.equals(building.getName())) {
                        for (IPlaceable p : data.getSimulationBoard().getPlaceableMap().values()) {
                            if (p instanceof Building && p != building && ((Building) p).getName().equals(newName)) {
                                throw new IllegalArgumentException("Building name already exists");
                            }
                        }
                        
                        try {
                            // Access the protected name field using reflection
                            java.lang.reflect.Field nameField = Building.class.getDeclaredField("name");
                            nameField.setAccessible(true);
                            nameField.set(building, newName);
                            
                            // Update the UI to show the new name
                            ControlPairs<? extends BaseTileController> controlPair = boardPair.getController().getAt(selectedCoordinate);
                            if (controlPair != null && controlPair.getController() instanceof BuildingTileController) {
                                BoardController boardController = boardPair.getController();
                                ControlPairs<BuildingTileController> newBuildingTile = BuildingTileController.createInstance(newName);
                                boardController.putAt(selectedCoordinate, newBuildingTile);
                            }
                            
                            log(LogPanelController.LogLevel.INFO, "Building name changed to: " + newName);
                        } catch (Exception e) {
                            log(LogPanelController.LogLevel.ERROR, "Failed to rename building: " + e.getMessage());
                        }
                    }
                },
                policyName -> {
                    try {
                        if (!policyName.equals(SetBuildingPropertyController.DEFAULT_SELECTION_POLICY)) {
                            building.setRecipeSelectionPolicy(createRecipePolicy(policyName));
                            log(LogPanelController.LogLevel.INFO, "Recipe policy set to: " + policyName);
                        } else {
                            building.setRecipeSelectionPolicy(data.getDefaultRecipeSelectionPolicy());
                            log(LogPanelController.LogLevel.INFO, "Recipe policy set to default");
                        }
                        // debugging logs:
                        String recipePolicy = building.getRecipeSelectionPolicy() != null ?
                                building.getRecipeSelectionPolicy().getPolicyName() : "null";
                        log(LogPanelController.LogLevel.INFO, "Current recipe policy: " + recipePolicy);
                    } catch (Exception e) {
                        log(LogPanelController.LogLevel.ERROR, "Failed to set recipe policy: " + e.getMessage());
                    }
                },
                policyName -> {
                    try {
                        if (!policyName.equals(SetBuildingPropertyController.DEFAULT_SELECTION_POLICY)) {
                            building.setSourceSelectionPolicy(createSourcePolicy(policyName));
                            log(LogPanelController.LogLevel.INFO, "Source policy set to: " + policyName);
                        } else {
                            building.setSourceSelectionPolicy(data.getDefaultSourceSelectionPolicy());
                            log(LogPanelController.LogLevel.INFO, "Source policy set to default");
                        }

                        // debugging logs:
                        String sourcePolicy = building.getSourceSelectionPolicy() != null ?
                                building.getSourceSelectionPolicy().getPolicyName() : "null";
                        log(LogPanelController.LogLevel.INFO, "Current source policy: " + sourcePolicy);
                    } catch (Exception e) {
                        log(LogPanelController.LogLevel.ERROR, "Failed to set source policy: " + e.getMessage());
                    }
                });
    }
    
    private Set<String> getRecipePolicyNames() {
        Set<String> policyNames = new HashSet<>();
        policyNames.add("FIFORecipeSelectionPolicy");
        policyNames.add("ReadyRecipeSelectionPolicy");
        policyNames.add("SJFRecipeSelectionPolicy");
        return policyNames;
    }
    
    private Set<String> getSourcePolicyNames() {
        Set<String> policyNames = new HashSet<>();
        policyNames.add("SimplelatSourceSelectionPolicy");
        policyNames.add("RecursivelatSourceSelectionPolicy");
        policyNames.add("QlenSourceSelectionPolicy");
        return policyNames;
    }
    
    private IRecipeSelectionPolicy createRecipePolicy(String policyName) throws Exception {
        switch (policyName) {
            case "FIFORecipeSelectionPolicy":
                return new FIFORecipeSelectionPolicy();
            case "ReadyRecipeSelectionPolicy":
                return new ReadyRecipeSelectionPolicy();
            case "SJFRecipeSelectionPolicy":
                return new SJFRecipeSelectionPolicy();
            default:
                throw new IllegalArgumentException("Unknown recipe policy: " + policyName);
        }
    }
    
    private ISourceSelectionPolicy createSourcePolicy(String policyName) throws Exception {
        switch (policyName) {
            case "SimplelatSourceSelectionPolicy":
                return new SimplelatSourceSelectionPolicy();
            case "RecursivelatSourceSelectionPolicy":
                return new RecursivelatSourceSelectionPolicy();
            case "QlenSourceSelectionPolicy":
                return new QlenSourceSelectionPolicy();
            default:
                throw new IllegalArgumentException("Unknown source policy: " + policyName);
        }
    }

    private void onBoardTileClicked(OnTileClicked event) {
        String msg = "Clicked on tile at " + event.getContent().getCoord().getColumn()
                + ", " + event.getContent().getCoord().getRow() + " is "
                + (event.getContent().getControlPairs() != null
                ? event.getContent().getControlPairs().getController().getClass().toString() : "null");
        log(LogPanelController.LogLevel.INFO, msg);

        boardPair.getController().clearHighlights();
        boardPair.getController().setHighlight(event.getContent().getCoord(), true);
        selectedCoordinate = event.getContent().getCoord();
    }
}

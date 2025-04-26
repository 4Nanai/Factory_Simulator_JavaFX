package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Board.Algorithm.AStarPathfinder;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.IPlaceable;
import ece651.FactorySimulator.Board.Path.Path;
import ece651.FactorySimulator.Board.Path.PathDisconnector;
import ece651.FactorySimulator.Board.Path.PhantomPath;
import ece651.FactorySimulator.Board.Path.Routes.IPassable;
import ece651.FactorySimulator.Board.Path.Routes.Route;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.Buildings.PhantomBuilding;
import ece651.FactorySimulator.Buildings.TileUIRefreshListener;
import ece651.FactorySimulator.Events.CLIEventVisitor;
import ece651.FactorySimulator.Events.Core.EventBase;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.Events.IVerbosityLimited;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.GUI.ControlPairs;
import ece651.FactorySimulator.GUI.Events.OnBoardClicked;
import ece651.FactorySimulator.GUI.Events.OnTileRightClicked;
import ece651.FactorySimulator.JsonUtility;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Policies.PolicyNameUtils;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.DefaultRecipeSelectionPolicyAdaptor;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.IRecipeSelectionPolicy;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.DefaultSourceSelectionPolicyAdaptor;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.ISourceSelectionPolicy;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.Types.BuildingType;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.*;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

public class MainController implements TileUIRefreshListener {

    private NetworkClient networkClient;

    private long setProgressId;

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
    private Button btnAutoPlay;

    @FXML
    private Circle ledRun;

    @FXML
    private Circle ledAct;

    @FXML
    private Button btnRequest;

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
    private Label lblCurrentHighlighted;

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

    private final EventQueue eventQueue;
    private FactorySimulationData data;

    private final ByteArrayOutputStream eventMemoryStream = new ByteArrayOutputStream();
    private final PrintStream eventPrintStream = new PrintStream(eventMemoryStream);
    private final CLIEventVisitor eventVisitor = new CLIEventVisitor(eventPrintStream);
    private EventHandler<OnBoardClicked> tileClickHandler;
    private final Map<Long, ControlPairs<? extends BaseTileController>> tileMap = new HashMap<>();
    private boolean autoPlay = false;
    private int stepsPerTick = 1;
    private final Timeline autoPlayTimer;
    private final Timeline actLedTimer;

    public MainController(Stage primaryStage, EventQueue eventQueue, FactorySimulationData data) {
        this.eventQueue = eventQueue;
        this.primaryStage = primaryStage;
        this.data = data;
        this.autoPlayTimer = new Timeline(new KeyFrame(Duration.seconds(1), this::onAutoPlayTick));
        this.actLedTimer = new Timeline(
                new KeyFrame(Duration.seconds(0), event -> {
                ledAct.setFill(Color.LIGHTGREEN);
                }),
                new KeyFrame(Duration.seconds(0.25), event -> {
                    ledAct.setFill(Color.BLACK);
                })
        );
    }

    @FXML
    public void initialize() throws IOException {
        logPanelPair = LogPanelController.createInstance();
        setLogPanelNode(logPanelPair.getNode());

        newBoard();

        btnStep.setOnAction(this::onStepClicked);
        btnStepMultiple.setOnAction(this::onStepMultipleClicked);
        btnFinish.setOnAction(this::onFinishClicked);
        btnAutoPlay.setOnAction(this::onAutoPlayClicked);

        btnRequest.setOnAction(this::onRequestClicked);
        btnBuilding.setOnAction(this::onBuildingClicked);
        btnRouting.setOnAction(this::onRoutingClicked);
        btnLoad.setOnAction(this::onLoadClicked);
        btnSave.setOnAction(this::onSaveClicked);
        btnSettings.setOnAction(this::onSettingsClicked);

        autoPlayTimer.setCycleCount(Timeline.INDEFINITE);
        actLedTimer.setCycleCount(0);
    }

    private void newBoard() throws IOException {
        boardPair = BoardController.createInstance(data.getBoardWidth(), data.getBoardHeight());
        setBoardNode(boardPair.getNode());
        setupPercentageBasedSizing();

        initEntireBoard();
        initListeners();

        boardPair.getController().addOnTileClickedHandler(this::onBoardTileClicked);
        boardPair.getController().addOnBorderClickedHandler(this::onBoardBorderClicked);
        boardPair.getController().getBoardGrid().addEventHandler(OnTileRightClicked.TILE_RIGHT_CLICKED, this::onTileRightClicked);

        updateHint("Ready");
        syncStepsReevaluateAvailability();
    }

    @Override
    public void syncModelBoardToUIBoard(Coordinate coord) {
        SimulationBoard simulationBoard = data.getSimulationBoard();
        BoardController boardController = boardPair.getController();
        IPlaceable item = simulationBoard.getPlaceableAt(coord);
        if (item instanceof PhantomBuilding building) {
            ControlPairs<BuildingTileController> buildingTile = BuildingTileController.createInstance("U" + building.getName());
            boardController.putAt(coord, buildingTile);
        }
        else if (item instanceof Building building) {
            ControlPairs<BuildingTileController> buildingTile = BuildingTileController.createInstance(building.getName());
            boardController.putAt(coord, buildingTile);
        } else if (item instanceof Route) {
            ControlPairs<RoadTileController> roadTile = RoadTileController.createInstance();
            roadTile.getController().setRouteDirection(((IPassable) item).getRouteDirection());
            boardController.putAt(coord, roadTile);
        } else if (item == null) {
            boardController.removeAt(coord);
        }
    }

    private void syncPathToUIBoard(Path path) {
        syncModelBoardToUIBoard(path.getStartPoint());
        for (Coordinate coord : path.getPath()) {
            syncModelBoardToUIBoard(coord);
        }
        syncModelBoardToUIBoard(path.getEndPoint());
    }

    private void initEntireBoard() {
        boardPair.getController().resetBoard();
        for (Coordinate coord : data.getSimulationBoard().getPlaceableMap().keySet()) {
            syncModelBoardToUIBoard(coord);
        }
    }

    private void initListeners() {
        for (Path path : data.getSimulationBoard().getPaths()) {
            if (path instanceof PhantomPath phantomPath) {
                phantomPath.setUiRefreshListener(this);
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

    private void updateReadyHint() {
        if(data.hasAnyRequests()) {
            updateHint("Ready");
        } else {
            if(data.getSequenceStepper().getTimestamp() == 0) {
                updateHint("No active requests");
            }
            else {
                updateHint("Simulation finished");
            }
        }
    }

    @Override
    public boolean syncStepsReevaluateAvailability() {
        updateStep(data.getSequenceStepper().getTimestamp(),
                data.getSequenceStepper().getTimestamp() != 0 && !data.hasAnyRequests());

        if (data.hasAnyRequests()) {
            setStepButtons(true);
            updateHint("Processing requests...");
            return true;
        }

        if (!allBuildingsReadyToProcess()) {
            setStepButtons(false);
            updateHint("Newly constructed building should be connected to a source.");
            return false;
        }

        // If no more requests, we are done
        if(!data.hasAnyRequests()) {
            setStepButtons(false);
            updateReadyHint();
            return false;
        }

        if (data.hasPhantomBuilding()) {
            setStepButtons(true);
            updateHint("Under construction");
            return true;
        }

        setStepButtons(true);
        updateReadyHint();
        return true;
    }

    private boolean allBuildingsReadyToProcess() {
        // Prioritize the check of building disconnections
        for(Building b : data.getBuildings()) {
            if (b instanceof PhantomBuilding) continue;
            if(!b.isReadyToContinue()) {
//                btnStep.setDisable(true);
//                btnStepMultiple.setDisable(true);
//                btnFinish.setDisable(true);
                updateHint("Building " + b.getName() + " should be connected to a source.");
                return false;
            }
        }
        return true;
    }

    public static ControlPairs<MainController> createInstance(Stage primaryStage, EventQueue eventProducer, FactorySimulationData data) throws IOException {
        URL resource = MainController.class.getResource("/ui/frmMain.fxml");
        System.out.println(resource);
        FXMLLoader loader = new FXMLLoader(resource);
        loader.setControllerFactory(param -> new MainController(primaryStage, eventProducer, data));
        Node node = loader.load();
        MainController controller = loader.getController();
        return new ControlPairs<>(node, controller);
    }

    @Override
    public void setStepButtons(boolean enabled) {
        if(autoPlay) {
            btnStep.setDisable(true);
            btnStepMultiple.setDisable(true);
            btnFinish.setDisable(true);
        }
        else {
            btnStep.setDisable(!enabled);
            btnStepMultiple.setDisable(!enabled);
            btnFinish.setDisable(!enabled);
        }
        btnAutoPlay.setDisable(!enabled);
    }

    private void setAutoPlay(boolean enabled) {
        if(!enabled) {
            ledRun.setFill(Color.BLACK);
            ledAct.setFill(Color.BLACK);
            autoPlayTimer.stop();
            autoPlay = false;
        }
        else {
            ledRun.setFill(Color.RED);
            autoPlayTimer.playFromStart();
            autoPlay = true;
        }
    }

    // ============= Application Logic ==============

    private void syncNewEvents() {

        while(eventQueue.hasAny()) {
            EventBase event = eventQueue.get();
            if(event.getVerbosity() <= data.getVerbosity()) {
                event.accept(eventVisitor);
            }
        }

        String[] events = eventMemoryStream.toString()
                .split(System.lineSeparator());
        eventMemoryStream.reset();
        for(String event : events) {
            if (event.isEmpty()) {
                continue;
            }
            log(LogPanelController.LogLevel.INFO, event);
        }
    }

    private void onAutoPlayTick(ActionEvent event) {
        actLedTimer.playFromStart();
        if (data.hasAnyRequests()) {
            for(int i = 0; i < stepsPerTick; i++) {
                if(!data.hasAnyRequests()) {
                    break;
                }
                data.getSequenceStepper().step();
                TileInsightController.refreshContent();
            }
            syncNewEvents();
            if(!syncStepsReevaluateAvailability()) {
                setAutoPlay(false);
            }
        } else {
            setAutoPlay(false);
        }
    }

    private void onStepClicked(ActionEvent event) {
        if(syncStepsReevaluateAvailability()) {
            data.getSequenceStepper().step();
            syncNewEvents();
            syncStepsReevaluateAvailability();
        }
    }

    private void onStepMultipleClicked(ActionEvent event) {
        StepMultipleController.show(primaryStage, (val) -> {
            for(int i = 0; i < val; i++) {
                if(!data.hasAnyRequests()) {
                    break;
                }
                data.getSequenceStepper().step();
            }
            syncNewEvents();
            syncStepsReevaluateAvailability();
        });
    }

    private void onFinishClicked(ActionEvent event) {
        if(syncStepsReevaluateAvailability()) {
            while(data.hasAnyRequests()) {
                data.getSequenceStepper().step();
            }
            syncNewEvents();
            syncStepsReevaluateAvailability();
        }
    }

    private void onAutoPlayClicked(ActionEvent event) {
        setAutoPlay(!autoPlay);
        setStepButtons(true);   // Refresh enable state
    }

    private void onRequestClicked(ActionEvent event) {
        if (data.getSimulationBoard().getPlaceableAt(boardPair.getController().getFirstHighlightedCoord()) instanceof Factory selectedBuilding) {
            List<String> recipes = selectedBuilding.getIngredientsProvided();
            RequestController.show(primaryStage, recipes, recipeName -> {
                Recipe recipe = data.getExactRecipe(recipeName);
                UserRequest request = new UserRequest(recipeName, selectedBuilding.getName(), recipe.getLatency(), data);
                data.addUserRequestToPendingList(request);
                log(LogPanelController.LogLevel.INFO, "Request added: " + recipeName + " to " + selectedBuilding.getName());
                syncStepsReevaluateAvailability();
                syncNewEvents();
            });
        }
    }

    private void onBuildingClicked(ActionEvent event) {
        Coordinate selectedCoord = boardPair.getController().getFirstHighlightedCoord();
        buildNewBuilding(selectedCoord);
    }

    /**
     * Build a new building at the selected coordinate.
     * @param selectedCoord The coordinate where the building will be placed.
     */
    private void buildNewBuilding(Coordinate selectedCoord) {
        if (selectedCoord != null && data.getSimulationBoard().getPlaceableAt(selectedCoord) == null) {
            AtomicReference<String> buildingName = new AtomicReference<>();
            AtomicReference<String> buildingType = new AtomicReference<>();
            Set<String> availableBuildingTypes = allBuildingsReadyToProcess()?
                    data.getTypeMap().keySet()
                    : data.getTypes().stream()
                    .filter(type -> type.getType().equals(BuildingType.TYPE_MINE))
                    .map(BuildingType::getName)
                    .collect(Collectors.toSet());
            BuildBuildingController.show(primaryStage,
                    availableBuildingTypes,
                    name -> {
                        if (data.getBuildingMap().containsKey(name)) {
                            throw new IllegalArgumentException("Already exists");
                        }
                        buildingName.set(name);
                    },
                    buildingType::set);
            if (buildingName.get() != null && buildingType.get() != null) {
                Building building = data.getBuildingFactory().create(buildingName.get(),
                        data.getTypeMap().get(buildingType.get()),
                        selectedCoord, data);
                building.addToBoard(data.getSimulationBoard());
                syncModelBoardToUIBoard(selectedCoord);
                if (building instanceof PhantomBuilding phantomBuilding) phantomBuilding.addListener(this);
                syncStepsReevaluateAvailability();
                btnBuilding.setDisable(true);
            }
        }
    }

    private void onLoadClicked(ActionEvent event) {
        FileChooser openFileDialog = new FileChooser();
        openFileDialog.setTitle("Load Simulation");
        openFileDialog.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON files (*.json)", "*.json"));
        File selected = openFileDialog.showOpenDialog(primaryStage);

        if (selected != null) {
            StringBuilder json = new StringBuilder();
            try (FileReader fileReader = new FileReader(selected)) {
                BufferedReader bufferedReader = new BufferedReader(fileReader);
                while (bufferedReader.ready()) {
                    json.append(bufferedReader.readLine());
                }
                data.clearData();
                JsonUtility.deserializeInPlace(json.toString(), data);
                DataBuilder dataBuilder = new DataBuilder(data);
                dataBuilder.setEventProducer(eventQueue);
                dataBuilder.build();
                addListener();
                newBoard();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Failed to load simulation: " + e.getMessage()).showAndWait();
            }
        }
    }

    /**
     * Add this controller as a listener to all phantom buildings.
     */
    private void addListener() {
        List<Building> buildings = data.getBuildings();
        for (Building building : buildings) {
            if (building instanceof PhantomBuilding phantomBuilding) {
                phantomBuilding.addListener(this);
            }
        }
        for (Path path : data.getSimulationBoard().getPaths()) {
            if (path instanceof PhantomPath phantomPath) {
                phantomPath.setUiRefreshListener(this);
            }
        }
    }

    private void onSaveClicked(ActionEvent event) {
        FileChooser saveFileDialog = new FileChooser();
        saveFileDialog.setTitle("Save Simulation");
        saveFileDialog.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON files (*.json)", "*.json"));
        File selected = saveFileDialog.showSaveDialog(primaryStage);

        if (selected != null) {
            try {
                data.saveJsonToFile(selected.getAbsolutePath());
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Failed to save simulation: " + e.getMessage()).showAndWait();
            }
        }
    }

    private void onSettingsClicked(ActionEvent event) {
        SetGlobalPropertyController.show(primaryStage,
                IVerbosityLimited.MAX_VERBOSITY,
                data.getVerbosity(),
                PolicyNameUtils.getSourcePolicyNames(),
                data.getDefaultSourceSelectionPolicy().getPolicyName(),
                PolicyNameUtils.getRecipePolicyNames(),
                data.getDefaultRecipeSelectionPolicy().getPolicyName(),
                this.stepsPerTick,
                verbosity -> data.setVerbosity(verbosity),
                sourcePolicyName -> {
                    ISourceSelectionPolicy policy = PolicyNameUtils.getSourcePolicyFromName(sourcePolicyName);
                    DefaultSourceSelectionPolicyAdaptor defaultPolicy = new DefaultSourceSelectionPolicyAdaptor();
                    defaultPolicy.setActualPolicy(policy);
                    data.setDefaultSourceSelectionPolicy(defaultPolicy);
                },
                recipePolicyName -> {
                    IRecipeSelectionPolicy policy = PolicyNameUtils.getRecipePolicyFromName(recipePolicyName);
                    DefaultRecipeSelectionPolicyAdaptor defaultPolicy = new DefaultRecipeSelectionPolicyAdaptor();
                    defaultPolicy.setActualPolicy(policy);
                    data.setDefaultRecipeSelectionPolicy(defaultPolicy);
                },
                stepsPerTick -> {
                    this.stepsPerTick = stepsPerTick;
                });
    }

    /**
     * Called when the routing button is clicked.
     * @param event The action event.
     */
    private void onRoutingClicked(ActionEvent event) {
        Coordinate selectedCoord = boardPair.getController().getFirstHighlightedCoord();
        connectSource(selectedCoord);
    }

    private void connectSource(Coordinate selectedCoord) {
        AtomicReference<String> sourceBuildingName = new AtomicReference<>();
        if (selectedCoord != null && data.getSimulationBoard().getPlaceableAt(selectedCoord) instanceof Building building) {
            SelectBuildingController.show(primaryStage,
                    building.findUnconnectedSource(),
                    sourceBuildingName::set);
            if (sourceBuildingName.get() != null) {
                Building sourceBuilding = data.getExactBuilding(sourceBuildingName.get());
                // Add source building to the target building
                building.addSourceToFactory(sourceBuildingName.get());
                AStarPathfinder pathfinder = new AStarPathfinder(data.getSimulationBoard());
                Path path = pathfinder.astar(sourceBuilding.getCoordinate(), building.getCoordinate());
                if (path.getPathLength() == 0) {
                    path.addToBoard(data.getSimulationBoard());
                } else {
                    PhantomPath phantomPath = new PhantomPath(path, data);
                    data.getSimulationBoard().addPath(phantomPath);
                    phantomPath.sendConstructionRequest();
                    phantomPath.setUiRefreshListener(this);
                    data.getSequenceStepper().attach(phantomPath);
                    setStepButtons(true);
                }
//                syncPathToUIBoard(path);
                log(LogPanelController.LogLevel.INFO, "Auto-routed " + sourceBuildingName.get() + " to " + building.getName());
                syncRoutingButton(selectedCoord);
//                updateHint("Ready");
//                syncStepsReevaluateAvailability();
            }
        }
    }

    private void onBoardTileClicked(OnBoardClicked event) {
        Coordinate selectedCoord = event.getContent().getCoord();
        boardPair.getController().clearHighlights();
        boardPair.getController().setHighlight(event.getContent().getCoord(), true);
        lblCurrentHighlighted.setText(selectedCoord.toString());
        enableRequestButton(selectedCoord);
        enableBuildingButton(selectedCoord);
        syncRoutingButton(selectedCoord);
    }

    private void enableRequestButton(Coordinate selectedCoord) {
        // Request enable: selected coord is a factory
        boolean isFactory = data.getSimulationBoard().getPlaceableAt(selectedCoord) instanceof Building building
                && building.isFactory();
        btnRequest.setDisable(!isFactory || !allBuildingsReadyToProcess());
    }

    private void enableBuildingButton(Coordinate selectedCoord) {
        // Building enable: has buildable types, and no building at selected coord
        boolean hasBuildableTypes = !data.getTypes().isEmpty();
        boolean isEmptyCoord = data.getSimulationBoard().getPlaceableAt(selectedCoord) == null;
        btnBuilding.setDisable(!(hasBuildableTypes && isEmptyCoord));
    }

    private boolean syncRoutingButton(Coordinate selectedCoord) {
        // Routing enable: selected coord is a building, and has at least one source to connect
        boolean canRoutingToBuilding = !data.getSequenceStepper().hasUncompletedPhantom()
                && data.getSimulationBoard().getPlaceableAt(selectedCoord) instanceof Building building
                && !building.findUnconnectedSource().isEmpty();
        btnRouting.setDisable(!canRoutingToBuilding);
        return !canRoutingToBuilding;
    }

    private void onBoardBorderClicked(OnBoardClicked event) {
        boardPair.getController().clearHighlights();
        btnBuilding.setDisable(true);
        btnRouting.setDisable(true);
        lblCurrentHighlighted.setText("(-, -)");
    }

    /**
     * Show a popup menu at the specified coordinates.
     * @param x Event triggered x coordinate on the screen
     * @param y Event triggered y coordinate on the screen
     * @param coord Coordinate of the tile that was clicked
     */
    private void showPopupMenu(double x, double y, Coordinate coord) {
        boardPair.getController().clearHighlights();
        boardPair.getController().setHighlight(coord, true);
        ContextMenu contextMenu = new ContextMenu();
        IPlaceable placeableAt = data.getSimulationBoard().getPlaceableAt(coord);
        MenuItem infoItem = getBuildingInfoItem(x, y, placeableAt);
        // Action item to change building properties
        MenuItem renameItem = getRenameItem(coord, placeableAt);
        MenuItem propertyItem = getPropertyItem(coord, placeableAt);
        MenuItem insightItem = getInsightItem(x, y, placeableAt);
        MenuItem requestItem = getRequestItem(placeableAt);
        MenuItem connectItem = getConnectRouteItem(placeableAt);
        MenuItem removeRouteItem = getRemoveRouteItem(placeableAt);
        MenuItem constructBuildingItem = getConstructBuildingItem(coord);
        MenuItem removeBuildingItem = getRemoveBuildingItem(placeableAt);

        contextMenu.getItems().addAll(infoItem,
                renameItem,
                propertyItem,
                insightItem,
                requestItem,
                connectItem,
                removeRouteItem,
                constructBuildingItem,
                removeBuildingItem);

        contextMenu.setAutoHide(true);

        EventHandler<MouseEvent> mouseEventHandler = getHidePopupEventHandler(contextMenu);

        boardPair.getController().getBoardGrid().addEventHandler(MouseEvent.MOUSE_PRESSED, mouseEventHandler);
        contextMenu.setOnHidden(event -> {
            boardPair.getController().getBoardGrid().removeEventHandler(MouseEvent.MOUSE_PRESSED, mouseEventHandler);
        });
        // Show the context menu
        contextMenu.show(boardPair.getController().getBoardGrid(), x, y);
    }

    private MenuItem getBuildingInfoItem(double x, double y, IPlaceable placeableAt) {
        MenuItem infoItem = new MenuItem("Building Info");
        infoItem.setOnAction(e -> {
            Building building = (Building) placeableAt;
            if (building != null) {
                InfoWindowController.show(primaryStage, x, y, controller -> {
                    controller.setBuildingInfo(building);
                });
            }
        });
        infoItem.setVisible(placeableAt instanceof Building);
        return infoItem;
    }

    private MenuItem getRenameItem(Coordinate coord, IPlaceable placeableAt) {
        MenuItem renameItem = new MenuItem("Rename");
        renameItem.setOnAction(e -> {
            if (placeableAt instanceof Building building) {
                String oldName = renameBuilding(coord);
                log(LogPanelController.LogLevel.INFO, "Renamed building from " + oldName + " to " + building.getName());
            }
        });
        renameItem.setVisible(placeableAt instanceof Building);
        return renameItem;
    }

    private MenuItem getPropertyItem(Coordinate coord, IPlaceable placeableAt) {
        MenuItem actionItem = new MenuItem("Properties");
        actionItem.setOnAction(e -> {
            setBuildingPolicy(coord);
            log(LogPanelController.LogLevel.INFO, "Change building settings at: " + coord);
        });
        actionItem.setVisible(placeableAt instanceof Building);
        return actionItem;
    }

    private MenuItem getRequestItem(IPlaceable placeableAt) {
        MenuItem requestItem = new MenuItem("Request");
        requestItem.setOnAction(e -> {
            if (placeableAt instanceof Factory building) {
                RequestController.show(primaryStage, building.getIngredientsProvided(), recipeName -> {
                    Recipe recipe = data.getExactRecipe(recipeName);
                    UserRequest request = new UserRequest(recipeName, building.getName(), recipe.getLatency(), data);
                    data.addUserRequestToPendingList(request);
                    log(LogPanelController.LogLevel.INFO, "Request added: " + recipeName + " to " + building.getName());
                    syncStepsReevaluateAvailability();
                    syncNewEvents();
                });
            }
        });
        requestItem.setVisible(placeableAt instanceof Building building
                && building.hasSomethingToRequest()
                && allBuildingsReadyToProcess());
        return requestItem;
    }

    private MenuItem getInsightItem(double x, double y, IPlaceable placeableAt) {
        MenuItem insightItem = new MenuItem("Working Status");
        insightItem.setOnAction(e -> {
            if (placeableAt instanceof Building building) {
                TileInsightController.show(primaryStage, x, y, controller -> {
                    controller.setBuildingInfo(building);
                });
            } else if (placeableAt instanceof IPassable passable) {

            }
        });
        insightItem.setVisible(placeableAt instanceof Building || placeableAt instanceof IPassable);
        return insightItem;
    }

    private MenuItem getConnectRouteItem(IPlaceable placeable) {
        MenuItem connectItem = new MenuItem("Connect Source");
        connectItem.setOnAction(e -> {
            if (placeable instanceof Building building && !building.findUnconnectedSource().isEmpty()) {
                connectSource(placeable.getCoordinate());
            }
        });
        boolean routingStatus = true;
        if (placeable instanceof Building) {
            routingStatus = syncRoutingButton(placeable.getCoordinate());
        }
        connectItem.setDisable(routingStatus);
        connectItem.setVisible(placeable instanceof Building);
        return connectItem;
    }

    private MenuItem getRemoveRouteItem(IPlaceable placeable) {
        MenuItem removeRouteItem = new MenuItem("Remove Connection");
        AtomicReference<String> sourceBuildingName = new AtomicReference<>();
        removeRouteItem.setOnAction(e -> {
            if (placeable instanceof Building dest) {
                SelectBuildingController.show(primaryStage, dest.getSourceConnected(), sourceBuildingName::set);
                if (sourceBuildingName.get() != null) {
                    Building src = data.getExactBuilding(sourceBuildingName.get());
                    List<Path> deletePaths = PathDisconnector.deleteConnection(data.getSimulationBoard(), src, dest);
                    for (Path path : deletePaths) {
                        syncPathToUIBoard(path);
                    }
                    log(LogPanelController.LogLevel.INFO, "Removed " + deletePaths.size() + " connection(s) from " + src.getName() + " to " + dest.getName());
                    syncStepsReevaluateAvailability();
                    syncRoutingButton(dest.getCoordinate());
                }
            }
        });
        removeRouteItem.setVisible(placeable instanceof Building building);
        removeRouteItem.setDisable(!(placeable instanceof Building building && !building.getSourceConnected().isEmpty() && !data.hasAnyRequests()));
        return removeRouteItem;
    }

    private MenuItem getConstructBuildingItem(Coordinate coordinate) {
        MenuItem constructBuildingItem = new MenuItem("Construct Building");
        IPlaceable placeable = data.getSimulationBoard().getPlaceableAt(coordinate);
        constructBuildingItem.setOnAction(e -> {
            buildNewBuilding(coordinate);
        });
        constructBuildingItem.setVisible(placeable == null);
        return constructBuildingItem;
    }

    private MenuItem getRemoveBuildingItem(IPlaceable placeable) {
        MenuItem removeBuildingItem = new MenuItem("Remove Building");
        SimulationBoard board = data.getSimulationBoard();
        removeBuildingItem.setOnAction(e -> {
            if (placeable instanceof Building targetBuilding) {
                for (Building building : data.getBuildings()) {
                    if (building.equals(targetBuilding)) continue;
                    if (building.getSourceConnected().contains(targetBuilding.getName())) {
                        log(LogPanelController.LogLevel.WARNING, "Remove connection from " + targetBuilding.getName() + " to " + building.getName() + " before removing " + targetBuilding.getName());
                        updateHint("Remove connection from " + targetBuilding.getName() + " to " + building.getName() + " before removing " + targetBuilding.getName());
                        return;
                    }
                }
                List<String> sourceConnected = targetBuilding.getSourceConnected();
                for (String source : sourceConnected) {
                    Building sourceBuilding = data.getExactBuilding(source);
                    List<Path> deletePaths = PathDisconnector.deleteConnection(board, sourceBuilding, targetBuilding);
                    for (Path path : deletePaths) {
                        syncPathToUIBoard(path);
                    }
                    sourceBuilding.removeSource(targetBuilding);
                    log(LogPanelController.LogLevel.INFO, "Removed connection from " + sourceBuilding.getName() + " to " + targetBuilding.getName());
                }
                data.removeBuildingFromData(targetBuilding);
                board.removePlaceable(targetBuilding.getCoordinate());
                syncModelBoardToUIBoard(targetBuilding.getCoordinate());
            }
        });
        removeBuildingItem.setVisible(placeable instanceof Building building
                && !data.hasAnyRequests());
        return removeBuildingItem;
    }

    /**
     * Get the event handler to hide the popup menu when the mouse is clicked outside of it.
     * @param contextMenu The context menu to hide.
     * @return The event handler to hide the popup menu.
     */
    public static EventHandler<MouseEvent> getHidePopupEventHandler(PopupWindow contextMenu) {
        return event -> {
            double mouseX = event.getScreenX();
            double mouseY = event.getScreenY();

            if (mouseX < contextMenu.getX() || mouseX > contextMenu.getX() + contextMenu.getWidth()
                    || mouseY < contextMenu.getY() || mouseY > contextMenu.getY() + contextMenu.getHeight()) {
                contextMenu.hide();
            }
        };
    }

    /**
     * Called Popup window when a tile is right-clicked.
     * @param event The event triggered by the right-click.
     */
    private void onTileRightClicked(OnTileRightClicked event) {
        Coordinate coord = event.getContent().getCoord();
        if (coord != null) {
            showPopupMenu(event.getScreenX(), event.getScreenY(), coord);
        }
    }

    /**
     * Set the building policy for the selected building.
     * Input coordinate should be a building's coordinate.
     * @param buildingCoordinate The coordinate of the building to set the policy for.
     */
    private void setBuildingPolicy(Coordinate buildingCoordinate) {
        Building building = (Building) data.getSimulationBoard().getPlaceableAt(buildingCoordinate);

        // Get source policies
        Set<String> sourcePolicies = PolicyNameUtils.getSourcePolicyNames();
        String currentSourcePolicy = building.getSourceSelectionPolicy() instanceof DefaultSourceSelectionPolicyAdaptor ?
                SetBuildingPropertyController.DEFAULT_SELECTION_POLICY :
                building.getSourceSelectionPolicy().getPolicyName();

        // Get recipe policies
        Set<String> recipePolicies = PolicyNameUtils.getRecipePolicyNames();
        String currentRecipePolicy = building.getRecipeSelectionPolicy() instanceof DefaultRecipeSelectionPolicyAdaptor ?
                SetBuildingPropertyController.DEFAULT_SELECTION_POLICY :
                building.getRecipeSelectionPolicy().getPolicyName();

        SetBuildingPropertyController.show(primaryStage,
                sourcePolicies,
                currentSourcePolicy,
                recipePolicies,
                currentRecipePolicy,
                sourcePolicyName -> {
                    if (!sourcePolicyName.equals(SetBuildingPropertyController.DEFAULT_SELECTION_POLICY)) {
                        building.setSourceSelectionPolicy(PolicyNameUtils.getSourcePolicyFromName(sourcePolicyName));
                        log(LogPanelController.LogLevel.INFO, "Building " + building.getName() + "'s source policy set to: " + sourcePolicyName);
                    } else {
                        building.setSourceSelectionPolicy(data.getDefaultSourceSelectionPolicy());
                        log(LogPanelController.LogLevel.INFO, "Building " + building.getName() + "'s source policy set to default");
                    }
                },
                recipePolicyName -> {
                    if (!recipePolicyName.equals(SetBuildingPropertyController.DEFAULT_SELECTION_POLICY)) {
                        building.setRecipeSelectionPolicy(PolicyNameUtils.getRecipePolicyFromName(recipePolicyName));
                        log(LogPanelController.LogLevel.INFO, "Building " + building.getName() + "'s recipe policy set to: " + recipePolicyName);
                    } else {
                        building.setRecipeSelectionPolicy(data.getDefaultRecipeSelectionPolicy());
                        log(LogPanelController.LogLevel.INFO, "Building " + building.getName() + "'s recipe policy set to default");
                    }
                });
    }

    private String renameBuilding(Coordinate buildingCoordinate) {
        Building building = (Building) data.getSimulationBoard().getPlaceableAt(buildingCoordinate);
        String oldName = building.getName();
        RenameBuildingController.show(primaryStage, oldName, newName -> {
            if (data.getBuildingMap().containsKey(newName)) {
                throw new IllegalArgumentException("Building name already exists");
            }
            building.updateBuildingName(newName);
            syncModelBoardToUIBoard(buildingCoordinate);
        });
        return oldName;
    }

    /* ----------------- NetWork ----------------- */
    public void setNetworkClient(NetworkClient networkClient) {
        this.networkClient = networkClient;
    }

    public void setProgressId(long setProgressId) {
        this.setProgressId = setProgressId;
    }
}

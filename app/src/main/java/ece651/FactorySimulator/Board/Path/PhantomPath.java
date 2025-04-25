package ece651.FactorySimulator.Board.Path;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path.Routes.IPassable;
import ece651.FactorySimulator.Board.Path.Routes.Route;
import ece651.FactorySimulator.Board.Path.Routes.RouteConstructionRequestCompletedListener;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.TileUIRefreshListener;
import ece651.FactorySimulator.Events.Core.IngredientAssignmentEvent;
import ece651.FactorySimulator.Events.Core.SourceSelectionHeaderEvent;
import ece651.FactorySimulator.Events.Core.SourceSelectionResultEvent;
import ece651.FactorySimulator.Events.IEventProducer;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Interfaces.IPhantom;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.QlenSourceSelectionPolicy;
import ece651.FactorySimulator.Requests.RouteConstructionRequest;
import ece651.FactorySimulator.TimeStamp.ISteppable;

import java.util.*;

public class PhantomPath extends Path implements IPhantom, ISteppable, RouteConstructionRequestCompletedListener {
    @JsonProperty("construction_spot")
    protected int constructionIndex;
    @JsonProperty("previous_spot")
    protected int previousIndex;
    @JsonProperty("remain_length")
    protected int remainLength;
    @JsonProperty("current_time")
    protected int currentTime;
    @JsonProperty("under_construction")
    protected boolean underConstruction;
    @JsonProperty("request_list")
    protected List<Integer> requestList = new ArrayList<>();
    @JsonProperty("upstream")
    protected Set<String> upstream = new HashSet<>();
    @JsonProperty
    protected Map<String, Integer> resource = new HashMap<>();
    @JsonIgnore
    protected IEventProducer eventQueue;
    @JsonIgnore
    protected TileUIRefreshListener uiRefreshListener;
    @JsonIgnore
    FactorySimulationData data;

    public PhantomPath() {
        super();
    }

    public PhantomPath(Path path, FactorySimulationData data) {
        super();
        this.startPoint = path.startPoint;
        this.endPoint = path.endPoint;
        this.path = path.path;
        this.pathLength = this.path.size();
        this.constructionIndex = 0;
        this.previousIndex = -1;
        this.underConstruction = true;
        this.eventQueue = data.getEventQueue();
        this.data = data;
        this.remainLength = calculateRemainLength();
    }

    protected int calculateRemainLength() {
        // 获取SimulationBoard
        SimulationBoard board = data.getSimulationBoard();
        // 统计path路径上已经有IPlaceable的坐标的个数
        long occupiedCount = path.stream()
                .filter(coordinate -> board.getPlaceableAt(coordinate) != null)
                .count();
        // 返回path的总长度减去已占用的坐标数
        return path.size() - (int) occupiedCount - constructionIndex;
    }

    /**
     * This method is called when the route construction request is completed.
     *
     * @param request the completed route construction request
     */
    @Override
    public void onRouteConstructionRequestCompleted(RouteConstructionRequest request) {
        resource.put(request.getRecipeName(), resource.getOrDefault(request.getRecipeName(), 0) + 1);
        requestList.remove(((Integer)request.getUid()));
        Map<String, Integer> roadCost = data.getRoadCost();
        for (Map.Entry<String, Integer> entry : roadCost.entrySet()) {
            String resourceName = entry.getKey();
            int requiredAmount = entry.getValue();
            int availableAmount = resource.getOrDefault(resourceName, 0);

            if (availableAmount < requiredAmount) { // Not enough resources
                return;
            }
        }

        // Deduct the resources
        for (Map.Entry<String, Integer> entry : roadCost.entrySet()) {
            String resourceName = entry.getKey();
            int requiredAmount = entry.getValue();
            resource.put(resourceName, resource.get(resourceName) - requiredAmount);
        }


        // Update the path with the new construction spot
        pushConstructionSpot();
    }

    protected void pushConstructionSpot() {
        if (constructionIndex >= path.size()) {
            return; // 如果constructionIndex超出path范围，直接返回
        }

        SimulationBoard board = data.getSimulationBoard();
        boolean hasCreatedRoute = false; // 标记是否已经创建了一个新Route
        int i = constructionIndex;

        while (i < pathLength) {
            Coordinate currentCoordinate = path.get(i);
            IPassable currentRoute = null;

            // 检查当前位置是否已有IPassable
            if (board.getPlaceableAt(currentCoordinate) instanceof IPassable existingPassable) {
                currentRoute = existingPassable;
            }

            // 如果当前位置为null，需要创建新Route
            if (currentRoute == null) {
                // 如果已经创建过一个Route，此时遇到第二个null位置，停止遍历
                if (hasCreatedRoute) {
                    constructionIndex = i; // 更新constructionIndex为当前位置，下次从这里开始
                    return;
                }

                // 创建新Route
                Route newRoute = new Route(currentCoordinate, board);
                newRoute.addToBoard(board);

                // 如果有前一个位置，连接前一个Route
                if (previousIndex != -1) {
                    IPassable previousRoute = board.getPassableAt(path.get(previousIndex));
                    newRoute.connectPrevious(previousRoute);
                    notifyUIRefreshListener(path.get(previousIndex)); // 刷新前一个位置的UI
                }

                notifyUIRefreshListener(currentCoordinate); // 刷新当前位置的UI
                previousIndex = i;
                hasCreatedRoute = true; // 标记已创建一个新Route
                currentRoute = newRoute; // 更新currentRoute为新创建的Route
            }

            // 如果当前不是第一个位置，连接到前一个Route
            else if (previousIndex != -1 && previousIndex != i) { // 避免自己连接自己
                IPassable previousRoute = board.getPassableAt(path.get(previousIndex));
                currentRoute.connectPrevious(previousRoute);
                notifyUIRefreshListener(path.get(previousIndex)); // 刷新前一个位置的UI
                notifyUIRefreshListener(currentCoordinate); // 刷新当前位置的UI
            }

            previousIndex = i; // 更新previousIndex为当前索引
            i++; // 继续遍历下一个位置
        }

        // 如果遍历完成，更新constructionIndex到path末尾
        constructionIndex = pathLength;
        uiRefreshListener.setStepButtons(false);
        stopObserving();
    }


    /**
     * This method is called when the path is constructed.
     */
    @Override
    public void sendConstructionRequest() {
        eventQueue.post(new SourceSelectionHeaderEvent(this.getName(), QlenSourceSelectionPolicy.NAME, "Routing Costs", data.getSequenceStepper().getTimestamp()));
        int eventSequence = 0;
        for (int i = 0; i < remainLength; i++) {
            for (Map.Entry<String, Integer> ingredientNumEntry : data.getRoadCost().entrySet()) {
                String ingredient = ingredientNumEntry.getKey();
                int latency = data.getRecipeMap().get(ingredient).getLatency();
                List<Building> sources = data.getBuildingProducing(ingredient);
                for (int num = 0; num < ingredientNumEntry.getValue(); num++) {
                    SourceSelectionResultEvent event = new SourceSelectionResultEvent(this.getName(), "Routing Costs", eventSequence++, ingredient);
                    Building target = new QlenSourceSelectionPolicy().applySourcePolicy(null, sources, event);
                    upstream.add(target.getName());
                    event.setSelectedFactoryName(target.getName());

                    RouteConstructionRequest request = new RouteConstructionRequest(ingredient, this.getName(), target.getName(), latency, data);
                    requestList.add(request.getUid());
                    request.setRouteRequestListener(this);
                    data.addRequestToPendingList(request);
                    eventQueue.post(new IngredientAssignmentEvent(ingredient, target.getName(), "Road Under Construction"));
                    target.handlePendingRequest();
                }
            }
        }
    }

    /**
     * Build the path in the simulation board.
     *
     * @param simulationBoard the simulation board to build the path in
     */
    @Override
    public void build(SimulationBoard simulationBoard) {
        if (path == null || path.isEmpty() || constructionIndex <= 0) {
            return;
        }

        IPassable previousRoute = null;

        // 只构建到 constructionIndex 之前的路径
        for (int i = 0; i < Math.min(constructionIndex, path.size()); i++) {
            Coordinate coordinate = path.get(i);

            IPassable currentRoute = simulationBoard.getPlaceableAt(coordinate) instanceof IPassable originalPassable
                    ? originalPassable
                    : new Route(coordinate, simulationBoard);

            if (previousRoute != null) {
                currentRoute.connectPrevious(previousRoute);
                previousRoute.addToBoard(simulationBoard);
            }

            previousRoute = currentRoute;
        }

        // 添加最后一个路段（如果有的话）
        previousRoute.addToBoard(simulationBoard);
    }


    @Override
    public void workWork(int GLOBAL_TIME) {
        if (currentTime == GLOBAL_TIME) {
            return;
        }
        for (String buildingName : upstream) {
            data.getExactBuilding(buildingName).workWork(GLOBAL_TIME);
        }
        currentTime = GLOBAL_TIME;
    }

    @Override
    public void deliverResource(int GLOBAL_TIME) {
        if (upstream.isEmpty()) {
            return;
        }
        // Recursively call deliverResource until one step is done
        for (String name : upstream) {
            Building building = data.getExactBuilding(name);
            // Check if the building hasDelivered
            if (!building.isDeliverable()) {
                continue;
            }
            building.deliverResource(GLOBAL_TIME);
        }
    }

    @Override
    public void resetDeliverable() {
        for (String name : upstream) {
            Building building = data.getExactBuilding(name);
            if (building.isDeliverable()) {
                continue;
            }
            building.resetDeliverable();
        }
    }

    @Override
    @JsonIgnore
    public String getName() {
        return "Path Under Construction";
    }

    @Override
    public void stopObserving() {
        if (this.constructionIndex == pathLength) {
            data.getSequenceStepper().detach(this);
            this.underConstruction = false;
        }
    }

    public void setData(FactorySimulationData data) {
        this.data = data;
    }

    public void setEventQueue(IEventProducer eventQueue) {
        this.eventQueue = eventQueue;
    }

    public List<Integer> getRequestList() {
        return requestList;
    }

    @JsonIgnore
    public void setUiRefreshListener(TileUIRefreshListener uiRefreshListener) {
        this.uiRefreshListener = uiRefreshListener;
    }

    public void notifyUIRefreshListener(Coordinate coordinate) {
        if (uiRefreshListener != null) {
            uiRefreshListener.syncModelBoardToUIBoard(coordinate);
            uiRefreshListener.syncStepsReevaluateAvailability();
        }
    }
}

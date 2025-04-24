package ece651.FactorySimulator.Board.Path;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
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
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RouteConstructionRequest;
import ece651.FactorySimulator.TimeStamp.ISteppable;

import java.util.*;

public class PhantomPath extends Path implements IPhantom, ISteppable, RouteConstructionRequestCompletedListener {
    @JsonProperty("construction_spot")
    protected int constructionIndex;
    @JsonProperty("remain_length")
    protected int remainLength;
    @JsonIgnore
    protected IEventProducer eventQueue;
    @JsonIgnore
    protected Set<String> upstream;
    @JsonIgnore
    protected TileUIRefreshListener uiRefreshListener;
    @JsonIgnore
    protected Map<String, Integer> resource;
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
        this.constructionIndex = 0;
        this.eventQueue = data.getEventQueue();
        this.upstream = new HashSet<>();
        this.resource = new HashMap<>();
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
        // Notify the UI to refresh
        notifyUIRefreshListener(this.path.get(constructionIndex));
    }

    protected void pushConstructionSpot() {
        // TODO: 根据map上的信息重新build已有的route，然后向前推进到下一个construction spot，记得更新construction spot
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

                    Request request = new RouteConstructionRequest(ingredient, this.getName(), target.getName(), latency, data);
                    data.addRequestToPendingList(request);
                    eventQueue.post(new IngredientAssignmentEvent(ingredient, target.getName(), "Road Under Construction"));
                    target.handlePendingRequest();
                }
            }
        }
    }

    @Override
    @JsonIgnore
    public String getName() {
        return "Path Under Construction";
    }

    @Override
    public void stopObserving() {

    }

    public void setData(FactorySimulationData data) {
        this.data = data;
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

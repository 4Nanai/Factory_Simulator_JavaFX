package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.IPlaceable;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Board.Visitors.IPlaceableVisitor;
import ece651.FactorySimulator.Events.Core.*;
import ece651.FactorySimulator.Events.IEventProducer;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.IRecipeSelectionPolicy;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.ISourceSelectionPolicy;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Requests.*;
import ece651.FactorySimulator.Resources.ResourcePipe;
import ece651.FactorySimulator.TimeStamp.ISteppable;

import java.util.*;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.DEDUCTION,
        defaultImpl = Building.class
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Factory.class),
        @JsonSubTypes.Type(value = Mine.class),
        @JsonSubTypes.Type(value = Storage.class),
        @JsonSubTypes.Type(value = PhantomBuilding.class),
})
public class Building implements ISteppable, IPlaceable {
    @JsonProperty("name")
    // The name of the building
    protected String name;

    @JsonProperty("row")
    protected int row = -1;

    @JsonProperty("column")
    protected int column = -1;

    @JsonProperty("sources")
    // The name of the sources
    protected List<String> sourcesName = new ArrayList<>();

    @JsonProperty("pending_request")
    // The list of pending requests
    protected List<Integer> pendingRequest = new ArrayList<>();

    @JsonProperty("waiting_request")
    // The list of waiting requests
    protected List<Integer> waitingRequest = new ArrayList<>();

    @JsonProperty("working_request")
    // The list of working requests
    protected List<Integer> workingRequest = new ArrayList<>(1);

    @JsonProperty("resources")
    // The map of resources
    protected Map<String, Integer> resources = new HashMap<>();

    @JsonProperty("is_busy")
    // The status of the building
    protected boolean isBusy = false;

    @JsonProperty("current_time")
    // The current time of the building
    protected int currentTime = 0;

    @JsonProperty("upstream_factories")
    // List of upstream building names chosen by current policy
    protected Set<String> upstream = new LinkedHashSet<>();

    @JsonProperty("request_selection_policy")
    // The request selection policy
    protected IRecipeSelectionPolicy recipeSelectionPolicy = null;

    @JsonProperty("source_selection_policy")
    // The source selection policy
    protected ISourceSelectionPolicy sourceSelectionPolicy = null;

    @JsonIgnore
    protected Boolean isDeliverable = true;

    @JsonIgnore
    // The factory simulation data
    protected FactorySimulationData data = null;

    @JsonIgnore
    // The event producer
    protected IEventProducer eventQueue = null;

    // ********** Constructors ********* //
    /**
     * Default constructor.
     */
    public Building() {
    }

    // ********** Getters and Setters ********* //

    /**
     * Gets the name of the building.
     *
     * @return the name of the building
     */
    public String getName() {
        return this.name;
    }

    public Integer getRow() {
        return row;
    }

    public Integer getColumn() {
        return column;
    }

    @JsonIgnore
    public Coordinate getCoordinate() {
        if (this.row == -1 && this.column == -1) {
            return null;
        }
        return new Coordinate(this.row, this.column);
    }

    public void setName(String name) {
        this.name = name;
    }

    @JsonIgnore
    public void updateBuildingName(String name) {
        // Update the name of the building in the data
        data.getBuildingMap().remove(this.name);
        this.setName(name);
        data.getBuildingMap().put(this.name, this);
    }

    @JsonIgnore
    public void setCoordinate(Coordinate coordinate) {
        this.row = coordinate.getRow();
        this.column = coordinate.getColumn();
    }

    /**
     * Get the list of recipes that the building can provide.
     * @return a list of recipe names
     */
    @JsonIgnore
    public List<String> getRecipesName() {
        return List.of();
    }

    /**
     * Check if the building can provide the recipe.
     * @param recipeName the name of the recipe
     * @return true if the building can provide the recipe, false otherwise
     */
    @JsonIgnore
    public boolean canProvideIngredient(String recipeName) {
        // Building cannot provide any recipe
        return false;
    }

    /**
     * Add a source building to the factory.
     * @param sourceName the name of the source building
     */
    public void addSourceToFactory(String sourceName) {
        // Building cannot add any source
    }

    /**
     * Find all buildings that can provide ingredients for this building but not yet in the sourcesName list.
     * @return a list of building names that can provide ingredients
     */
    public List<String> findUndocumentedBuildingsProvidingRecipes() {
        // Building does not have any additional recipes
        return List.of();
    }

    /**
     * Find all possible sources that are not connected to the current building yet.
     * @return a list of source names that are not connected to the current building
     */
    public List<String> findUnconnectedSource() {
        List<String> sources = new ArrayList<>(getSourcesName());
        sources.addAll(findUndocumentedBuildingsProvidingRecipes());
        return sources.stream().filter(s->!isSourceConnected(s)).toList();
    }

    /**
     * Get the list of source building connected to current building
     * @return list of source building
     */
    @JsonIgnore
    public List<String> getSourceConnected() {
        return getSourcesName().stream().filter(this::isSourceConnected).toList();
    }

    /**
     * Check if the building has already connected to at least one source
     * that can provide the recipe.
     *
     * @param ingredient the name of the recipe (ingredient)
     * @return empty list if there is at least one source that can provide the recipe,
     * otherwise return the list of sources that can provide the recipe
     */
    public boolean checkSourceAvailableForIngredient(String ingredient) {
        return getSourceProvidingIngredient(ingredient).stream().anyMatch(building -> isSourceConnected(building.getName()));
    }

    /**
     * Get source buildings for ingredient that have been connected to this building
     * @param ingredient the name of the ingredient
     * @return a list of source buildings that can provide the ingredient and connected
     */
    public List<Building> getSourceConnectedForIngredient(String ingredient) {
        return getSourceProvidingIngredient(ingredient).stream()
                .filter(this::isSourceConnected)
                .toList();
    }

    /**
     * Get the list of buildings that can provide the recipe.
     * @param ingredient the name of the recipe (ingredient)
     * @return a list of buildings that can provide the recipe
     */
    @JsonIgnore
    public List<Building> getSourceProvidingIngredient(String ingredient) {
        // find buildings providing required ingredients
        return data.getBuildings().stream()
                .filter(building -> building.canProvideIngredient(ingredient))
                .toList();
    }

    /**
     * Check if the source building is connected to the current building.
     * @param sourceName the name of the source building
     * @return true if the source is connected to building, false otherwise
     */
    @JsonIgnore
    public boolean isSourceConnected(String sourceName) {
        if (data == null) {
            return this.sourcesName.contains(sourceName);
        }
        // 重构，直接遍历path
        boolean anyMatch = data.getSimulationBoard()
                .getPaths()
                .stream()
                .anyMatch(path ->
                        path.getStartPoint().equals(data.getExactBuilding(sourceName).getCoordinate())
                        && path.getEndPoint().equals(this.getCoordinate()));
        return anyMatch && this.sourcesName.contains(sourceName);
    }

    /**
     * Check if the source building is connected to the current building.
     * @param sourceBuilding the source building
     * @return true if the source is connected to building, false otherwise
     */
    @JsonIgnore
    public boolean isSourceConnected(Building sourceBuilding) {
        return isSourceConnected(sourceBuilding.getName());
    }

    /**
     * Remove a source building from the sourcesName list.
     * @param source the source building to remove
     */
    @JsonIgnore
    public void removeSource(Building source) {
        for (String sourceName : sourcesName) {
            if (sourceName.equals(source.getName())) {
                sourcesName.remove(sourceName);
                break;
            }
        }
    }

    /**
     * Check that every ingredient needed in the current building has
     * at least one source that can provide the ingredient.
     * @return true if the building is ready to continue, false otherwise
     */
    @JsonIgnore
    public boolean isReadyToContinue() {
        return true;
    }

    /**
     * Gets the mine instance according to mine's name.
     * @param name the name of the mine
     * @return the mine instance
     */
    public Recipe getMine(String name) {
        if (data != null) {
            return data.getExactRecipe(name);
        } else {
            throw new UnsupportedOperationException(
                    "Cannot call getMine() on a Building that has not been rebuilt"
            );
        }
    }

    public List<String> getSourcesName() {
        return this.sourcesName;
    }

    /**
     * Add a request uid to the pending request list.
     * @param uid the uid of the request to add
     */
    @JsonIgnore
    public void addPendingRequest(int uid) {
        this.pendingRequest.add(uid);
    }

    @JsonIgnore
    public List<Integer> getPendingRequest() {
        return List.copyOf(pendingRequest);
    }

    @JsonIgnore
    public List<Integer> getWaitingRequest() {
        return List.copyOf(waitingRequest);
    }

    @JsonIgnore
    public List<Integer> getWorkingRequest() {
        return List.copyOf(workingRequest);
    }

    @JsonIgnore
    public boolean isRequestListEmpty() {
        return pendingRequest.isEmpty() && waitingRequest.isEmpty() && workingRequest.isEmpty();
    }

    /**
     * Get the exact request from the data.
     * @param uid the uid of the request to get
     * @return the request
     */
    @JsonIgnore
    public Request getRequest(int uid) {
        if (data != null) {
            return data.getExactRequest(uid);
        } else {
            throw new UnsupportedOperationException(
                    "Cannot call getRequest() on a Building that has not been rebuilt"
            );
        }
    }

    /**
     * Get the exact recipe from the data.
     * @param recipeName the name of the recipe to get
     * @return the recipe
     */
    @JsonIgnore
    public Recipe getRecipe(String recipeName) {
        if (data != null) {
            return data.getExactRecipe(recipeName);
        } else {
            throw new UnsupportedOperationException(
                    "Cannot call getRecipe() on a Building that has not been rebuilt"
            );
        }
    }

    /**
     * Get the resources stored in the building.
     *
     * @return resources map
     */
    @JsonIgnore
    public Map<String, Integer> getResources() {
        return resources;
    }

    /**
     * Adds a resource to the building's resources map.
     *
     * @param resourceName the name of the resource to add
     */
    public void addResource(String resourceName) {
        addResource(resourceName, 1);
    }
    public void addResource(String resourceName, int amount) {
        resources.put(resourceName, this.resources.getOrDefault(resourceName, 0) + amount);
    }

    /**
     * Adds a resource to the building's resources map with a specified amount.
     * Method is only used in test.
     *
     * @param resourceName the name of the resource to add
     * @param amount       the amount of the resource to add
     */
    public void addTargetResource(String resourceName, int amount) {
        resources.put(resourceName, resources.getOrDefault(resourceName, 0) + amount);
    }

    /**
     * Gets the length of the waiting queue.
     *
     * @return the length of the waiting queue
     */
    @JsonIgnore
    public int getWaitingQueueSize() {
        return this.waitingRequest.size();
    }

    /**
     * Get the ingredient latency for the given ingredient.
     * @param ingredient the name of the ingredient
     * @return the latency of the ingredient
     */
    public int getIngredientLatency(String ingredient) {
        return data.getExactRecipe(ingredient).getLatency();
    }

    @JsonIgnore
    public String getBuildingType() {
        return this.getClass().getSimpleName();
    }

    /**
     * Checks if the building is a mine.
     *
     * @return true if the building is a mine, false otherwise
     */
    @JsonIgnore
    public boolean isMine() {
        return this instanceof Mine;
    }

    /**
     * Checks if the building is a factory.
     *
     * @return true if the building is a factory, false otherwise
     */
    @JsonIgnore
    public boolean isFactory() {
        return this instanceof Factory;
    }

    /**
     * Checks if the building is busy.
     *
     * @return true if the building is busy, false otherwise
     */
    @JsonIgnore
    public boolean isBusy() {
        return isBusy;
    }

    /**
     * Get if the building has delivered the resource.
     *
     * @return true if the building has delivered the resource, false otherwise
     */
    @JsonIgnore
    public Boolean isDeliverable() {
        return isDeliverable;
    }

    public void setEventQueue(IEventProducer eventQueue) {
        this.eventQueue = eventQueue;
    }

    public void setData(FactorySimulationData data) {
        this.data = data;
    }

    /**
     * Checks if the building is working on the request.
     * @param request the request to check
     * @return true if the building is working on the request, false otherwise
     */
    @JsonIgnore
    public boolean isWorkingOnIngredient(RecipeWrappedRequest request) {
        if (!this.isBusy()) return false;
        return getRequest(this.getCurrentWorkingRequest()).getRecipeName().equals(request.getRecipeName());
    }

    /**
     * Get the current working request.
     * @return the current working request
     */
    @JsonIgnore
    public int getCurrentWorkingRequest() {
        if (workingRequest.isEmpty()) {
            throw new IllegalStateException("No working request found");
        }
        return workingRequest.get(0);
    }

    /**
     * Get the factory request selection policy.
     * @return the request selection policy
     */
    public IRecipeSelectionPolicy getRecipeSelectionPolicy() {
        return recipeSelectionPolicy;
    }

    /**
     * Set the factory request selection policy.
     * @param recipeSelectionPolicy the request selection policy to set
     */
    public void setRecipeSelectionPolicy(IRecipeSelectionPolicy recipeSelectionPolicy) {
        this.recipeSelectionPolicy = recipeSelectionPolicy;
    }

    /**
     * Get the factory source selection policy.
     * @return the source selection policy
     */
    public ISourceSelectionPolicy getSourceSelectionPolicy() {
        return sourceSelectionPolicy;
    }

    /**
     * Set the factory source selection policy.
     * @param sourceSelectionPolicy the source selection policy to set
     */
    public void setSourceSelectionPolicy(ISourceSelectionPolicy sourceSelectionPolicy) {
        this.sourceSelectionPolicy = sourceSelectionPolicy;
    }

    public int calculateTotalLatency() {
        int totalLatency = 0;

        // Calculate the total remaining latency for each request in the queue
        for (int requestUid : this.getWaitingRequest()) {
            Request request = this.getRequest(requestUid);
            int remainingLatency = request.getLatency();
            totalLatency += remainingLatency;
        }

        // Add the remaining latency of the current working request if any
        if (this.isBusy()) {
            Request workingRequest = this.getRequest(this.getCurrentWorkingRequest());
            int remainingLatency = workingRequest.getLatency();
            totalLatency += remainingLatency;
        }

        return totalLatency;
    }

    /**
     * Returns a list of all requests in the working queue followed by the waiting queue.
     *
     * @return a list of all requests in the working and waiting queues
     */
    @JsonIgnore
    public List<Request> getAllRequests() {
        List<Request> allRequests = new ArrayList<>();
        for (int uid : workingRequest) {
            allRequests.add(getRequest(uid));
        }
        for (int uid : waitingRequest) {
            allRequests.add(getRequest(uid));
        }
        return allRequests;
    }

    @JsonIgnore
    public boolean hasSomethingToRequest() {
        return true;
    }

    /**
     * Returns a map of indices and recipe names for requests that have enough resources.
     * The key is the index in the waitingRequest list, and the value is the recipe name.
     */
    @JsonIgnore
    public Map<Integer, String> getReadyRequests() {
        Map<Integer, String> readyRequests = new HashMap<>();
        // Traverse the waitingRequest list
        // Check if the request is ready to be processed
        // If it is, add it to the readyRequests map
        for (int i = 0; i < waitingRequest.size(); i++) {
            Request request = getRequest(waitingRequest.get(i));
            Recipe recipe = data.getExactRecipe(request.getRecipeName());
            boolean canProcess = true;
            for (String ingredient : recipe.getIngredients()) {
                int requiredAmount = recipe.getIngredientAmount(ingredient);
                if (resources.getOrDefault(ingredient, 0) < requiredAmount) {
                    canProcess = false;
                    break;
                }
            }
            if (canProcess) {
                readyRequests.put(i, request.getRecipeName());
            }
        }
        return readyRequests;
    }

    /**
     * Returns a list of RequestRecorder objects for the waiting requests.
     * Each RequestRecorder contains a map of missing ingredients and the request status.
     *
     * @return a list of RequestRecorder objects
     */
    private List<RequestRecorder> getRecordIngredients() {
        List<RequestRecorder> requestRecorders = new ArrayList<>();
        for (int uid : waitingRequest) {
            Request request = getRequest(uid);
            Recipe recipe = data.getExactRecipe(request.getRecipeName());
            Map<String, Integer> missingIngredients = new LinkedHashMap<>();
            RequestStatus status = RequestStatus.READY;
            for (String ingredient : recipe.getIngredients()) {
                int requiredAmount = recipe.getIngredientAmount(ingredient);
                int availableAmount = resources.getOrDefault(ingredient, 0);
                int missingAmount = Math.max(0, requiredAmount - availableAmount);
                if (missingAmount > 0) {
                    missingIngredients.put(ingredient, missingAmount);
                    status = RequestStatus.WAITING;
                }
            }
            requestRecorders.add(new RequestRecorder(missingIngredients, status));
        }
        return requestRecorders;
    }

    // ********** Core logic ********* //

    // ********** Start of Requests Assignment Logic ********* //

    /**
     * Handles pending requests by setting their status and adding them to the waiting request list.
     */
    public void handlePendingRequest() {
        // Handle incoming Requests
        int pendingSize = this.pendingRequest.size();
        for (int i = 0; i < pendingSize; i++) {
            // Remove the first element from pendingRequest and set its status
            Request request = getRequest(this.pendingRequest.remove(0));
            request.setStatus(RequestStatus.WAITING);
            // Distribute new requests to the target building
            ingredientAssignment(request);
            // Add the request to the waitingRequest list
            waitingRequest.add(request.getUid());
        }
    }

    /**
     * Distributes requests to the target building based on the recipe of the request.
     * It finds the source building for each ingredient and creates new requests for them.
     *
     * @param request the request to distribute
     */
    protected void ingredientAssignment(Request request) {
        // Trigger source selection event and send the header
        postSourceSelectionHeaderEvent(request);
        // Get the recipe of the request
        Recipe recipe = data.getExactRecipe(request.getRecipeName());
        // Get the list of ingredients
        List<String> ingredients = recipe.getIngredients();
        // Initialize Event sequence
        int eventSequence = 0;
        for (String ingredient : ingredients) {
            for (int i = 0; i < recipe.getIngredientAmount(ingredient); i++) {
                SourceSelectionResultEvent sourceSelectionResultEvent = initializeSourceSelectionResultEvent(request, ingredient, eventSequence++);
                // Get the target source building for the ingredient
                Building target = findSource(ingredient, sourceSelectionResultEvent);
                // Record the upstream building
                upstream.add(target.getName());
                postSourceSelectionResultEvent(sourceSelectionResultEvent, target);

                Request newRequest = new Request(ingredient, this.name, target.getName(), getIngredientLatency(ingredient), data);
                data.addRequestToPendingList(newRequest);
                // publish ingredient assignment event
                postIngredientAssignmentEvent(ingredient, target.getName());
                // For debugging purposes print the ingredient assignment
//                System.out.println("[ingredient assigned]: " + ingredient + " to " + target.getName() + " from " + this.name);
                // Add the request to the waitingRequest list
                target.handlePendingRequest();
            }
        }
    }

    /**
     * Finds the source building for the given ingredient.
     *
     * @param ingredient the name of the ingredient
     * @return the source building for the ingredient
     */
    Building findSource(String ingredient, SourceSelectionResultEvent sourceSelectionResultEvent) {
        // Get the recipe of the ingredient
        List<Building> sources = getCorrespondingSources(ingredient);

        // Apply the source selection policy to choose a source building
        return this.getSourceSelectionPolicy().applySourcePolicy(this, sources, sourceSelectionResultEvent);
    }

    /**
     * Gets the corresponding sources for the given ingredient.
     * It checks if the ingredient is a processed recipe or a raw recipe and returns the corresponding sources.
     *
     * @param ingredient the name of the ingredient
     * @return a list of source buildings for the ingredient
     */
    public List<Building> getCorrespondingSources(String ingredient) {
        List<Building> sources = new ArrayList<>();

        // Get the list of source buildings
        for (String sourceName : sourcesName) {
            Building source = data.getExactBuilding(sourceName);
            if (source.canProvideIngredient(ingredient)) {
                sources.add(source);
            }
        }
        // If no source is found, throw an exception
        if (sources.isEmpty()) {
            throw new IllegalArgumentException("No source found for ingredient: " + ingredient);
        }
        return sources;
    }


    // ********** End of Requests Assignment ********* //



    // ********** Start of Working Logic ********* //
    /**
     * Processes the requests in the building.
     * If the building is busy, it processes the current request and checks upstream buildings.
     * If the building is not busy, it checks if there are any requests in the waiting list.
     * If there are, it selects a request.
     * If the request is ready, it processes it.
     *
     * @param GLOBAL_TIME Global Stepper time
     */
    @Override
    public void workWork(int GLOBAL_TIME) {
        // Check if the building has already worked in this cycle
        if (currentTime == GLOBAL_TIME) {
            return;
        }

        if (isBusy) {
            // work on the current request
            processRequest(getRequest(workingRequest.get(0)), GLOBAL_TIME);
            callUpstreamToWork(GLOBAL_TIME);
            return;
        }

        // Building is not busy
        // Check if there are any requests in the waiting list
        if (waitingRequest.isEmpty()) {
            currentTime = GLOBAL_TIME;
            return;
        }

        Request request = this.recipeSelectionPolicy.applyRecipeSelectionPolicy(this);

        // Trigger recipe selection event
        triggerRecipeSelectionEvent(request);

        // Check if the request is ready to be processed
        if (checkReadyRequestExist(request)) processRequest(request, GLOBAL_TIME);
        currentTime = GLOBAL_TIME;
        callUpstreamToWork(GLOBAL_TIME);
    }

    private void triggerRecipeSelectionEvent(Request request) {
        if (request == null) {
            // Trigger recipe selection event with no selected recipe
            postRecipeSelectionEvent(this.getRecipeSelectionPolicy().getPolicyName(), -1);
        } else {
            // Trigger recipe selection event with selected recipe
            postRecipeSelectionEvent(this.getRecipeSelectionPolicy().getPolicyName(), waitingRequest.indexOf(request.getUid()));
        }
    }

//    /**
//     * Selects a request from the waiting list based on the Request selection policy.
//     * The selected request is removed from the waiting list and added to the working request list.
//     */
//    protected Request applyRecipeSelectionPolicy() {
//        // Get all ready requests
//        Map<Integer, String> readyRequests = getReadyRequests();
//        // If there are no ready requests, return null
//        if (readyRequests.isEmpty()) {
//            return null;
//        }
//        // Apply the request selection policy
//        int minIndex = Collections.min(readyRequests.keySet());
//        Request request = getRequest(waitingRequest.get(minIndex));
//
//        // Set the request status to READY
//        request.setStatus(RequestStatus.READY);
//        return request;
//    }

    /**
     * Checks if the request is ready to be processed.
     * If it is, it removes the request from the waiting list and adds it to the working list.
     * It also sets the request status to WORKING and consumes the resources.
     *
     * @param request the request to check
     * @return true if the request is ready, false otherwise
     */
    protected boolean checkReadyRequestExist(Request request) {
        if (request == null) {
            return false;
        }
        // Remove request from waiting list
        waitingRequest.remove((Integer) (request.getUid()));
        // Add request to working list
        workingRequest.add(request.getUid());
        // Set the request status to working
        request.setStatus(RequestStatus.WORKING);
        // Consume the resources
        Recipe recipe = data.getExactRecipe(request.getRecipeName());
        for (String ingredient : recipe.getIngredients()) {
            int requiredAmount = recipe.getIngredientAmount(ingredient);
            resources.put(ingredient, resources.get(ingredient) - requiredAmount);
        }
        // Set the building status to busy
        this.isBusy = true;
        return true;
    }
    /**
     * Processes the request for the building.
     * <p>
     * It checks if the factory has already worked in this cycle.
     * If not, it will process the request and set the current time.
     *
     * @param request the request to process
     * @param GLOBAL_TIME the global time of the simulation
     */
    protected void processRequest(Request request, int GLOBAL_TIME) {
        // Check if the factory has already worked in this cycle
        if (currentTime < GLOBAL_TIME) {
            currentTime = GLOBAL_TIME;
            // Checking latency: if 0, remove request and deliver to source factory
            request.processRequest();
        }
    }

    /**
     * Recursively calls workWork on upstream buildings to process requests.
     */
    protected void callUpstreamToWork(int GLOBAL_TIME) {
        // Recursively call workWork until one step is done
        for (String name : upstream) {
            Building building = data.getExactBuilding(name);
            building.workWork(GLOBAL_TIME);
        }
    }

    // ********** End of Working Logic ********* //



    // ********** Start of Resource Delivery Logic ********* //

    /**
     * Delivers resources to the source factory.
     * <p>
     * First calls the upstream to deliver resources.
     * Then checks if request is completed.
     * If it is, remove the request from the workingRequest list and data.
     * Deliver the resource to the source factory.
     * Finally, set the mine status to vacant.
     *
     */
    @Override
    public void deliverResource(int GLOBAL_TIME) {
        // Set the building hasDelivered to true
        this.isDeliverable = false;
        callUpstreamToDeliverResources(GLOBAL_TIME);
        // Check if the workingRequest list is empty
        // If it is empty, return
        if (workingRequest.isEmpty()) {
            return;
        }

        // Get the working request from the workingRequest list
        int requestUid = workingRequest.get(0);
        Request request = getRequest(requestUid);

        if (request.getStatus() == RequestStatus.COMPLETED) {
            // remove Request from both Building and Simulation Data
            workingRequest.remove((Integer) (request.getUid()));
            data.removeRequest(request.getUid());

            // set Mine status to vacant
            this.isBusy = false;

            // Get the recipe name from the request
            String recipeName = request.getRecipeName();


            // check if is UserRequest
            if (request instanceof UserRequest) {
                data.addUserResource(recipeName, 1);
                postUserOrderCompleteEvent(requestUid, recipeName, GLOBAL_TIME);
                return;
            } else if (request instanceof BuildingConstructionRequest) {
                data.getExactBuilding(request.getSourceFactoryName()).addResource(recipeName);
                return;
            } else if (request instanceof RouteConstructionRequest routeRequest) {
                routeRequest.notifyRouteRequestListener();
                return;
            }

            // attach new ResourcePipeline and step forward all pipelines
            Building sourceFactory = data.getExactBuilding(request.getSourceFactoryName());
            data.addResourcePipe(new ResourcePipe(request, this.getCoordinate(), sourceFactory.getCoordinate(), data));

            // publish ingredient delivered event
            postIngredientDeliveredEvent(recipeName, GLOBAL_TIME, sourceFactory);
        }

    }

    /**
     * Recursively calls deliverResource on upstream buildings to deliver resources.
     */
    protected void callUpstreamToDeliverResources(int GLOBAL_TIME) {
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
        this.isDeliverable = true;
        for (String name : upstream) {
            Building building = data.getExactBuilding(name);
            if (building.isDeliverable()) {
                continue;
            }
            building.resetDeliverable();
        }
    }

    // ********** End of Resource Delivery Logic ********* //

    // ********** Start of Self Declaration Logic ********* //

    @Override
    public void stopObserving() {
        // Remove the building from the SequenceStepper
        if (isRequestListEmpty()) {
            data.getSequenceStepper().detach(this);
        }
    }


    // ********** End of Self Declaration Logic ********* //

    // ********** End of core logic ********* //


    // ********** Event handling ********* //

    /**
     * post events to the eventQueue.
     * @param event the event to post
     */
    void postEvent(EventBase event) {
        if (eventQueue == null) {
            throw new UnsupportedOperationException(
                    "Cannot call postEvent() on a Building that has no Event Queue"
            );
        }
        this.eventQueue.post(event);
    }

    protected void postIngredientAssignmentEvent(String ingredient, String sourceName) {
        postEvent(new IngredientAssignmentEvent(ingredient, sourceName, this.name));
    }

    /**
     * Posts an ingredient delivered event to the event queue.
     *
     * @param recipeName the name of the recipe
     * @param globalTime the global time of the simulation
     * @param sourceFactory the source factory that delivered the ingredient
     */
    protected void postIngredientDeliveredEvent(String recipeName, int globalTime, Building sourceFactory) {
        IngredientDeliveredEvent event = new IngredientDeliveredEvent(recipeName, this.name, sourceFactory.getName(), globalTime, sourceFactory.getReadyRequests());
        postEvent(event);
    }

    /**
     * Posts a recipe selection event to the event queue.
     *
     * @param policyName the name of the policy
     * @param selectedRecipe the index of the selected recipe
     */
    private void postRecipeSelectionEvent(String policyName, int selectedRecipe) {
        EventBase recipeSelectionEvent = new RecipeSelectionEvent(this.name, policyName, data.getSequenceStepper().getTimestamp(), getRecordIngredients(), selectedRecipe);
        postEvent(recipeSelectionEvent);
    }

    protected void postUserOrderCompleteEvent(int orderID, String itemName, int timestamp) {
        EventBase userOrderCompletedEvent = new UserOrderCompleteEvent(orderID, itemName, timestamp);
        postEvent(userOrderCompletedEvent);
    }

    /**
     * Posts a source selection event to the event queue.
     *
     * @param request the request that triggered the event
     */
    protected void postSourceSelectionHeaderEvent(Request request) {
        // Trigger source selection event
        EventBase sourceSelectionEvent = new SourceSelectionHeaderEvent(this.name, this.getSourceSelectionPolicy().getPolicyName(), request.getRecipeName(), data.getSequenceStepper().getTimestamp());
        postEvent(sourceSelectionEvent);
    }

    /**
     * Posts a source selection result event to the event queue.
     *
     * @param sourceSelectionResultEvent the source selection result event
     * @param target the target building
     */
    public void postSourceSelectionResultEvent(SourceSelectionResultEvent sourceSelectionResultEvent, Building target) {
        // Set source select event selected factory name
        sourceSelectionResultEvent.setSelectedFactoryName(target.name);
        // Post the source selection event
        postEvent(sourceSelectionResultEvent);
    }

    /**
     * Initializes the source selection event body.
     *
     * @param request the request that triggered the event
     * @param ingredient the name of the ingredient
     * @param eventSequence the sequence number of the event
     * @return the initialized source selection event
     */
    private SourceSelectionResultEvent initializeSourceSelectionResultEvent(Request request, String ingredient, int eventSequence) {
        // Initialize the source selection event body
        SourceSelectionResultEvent sourceSelectionResultEvent = new SourceSelectionResultEvent();
        // Set sourceSelectionResult before finding source
        // Set event building name, recipe name, index, ingredient name
        sourceSelectionResultEvent.setBuildingName(this.name);
        sourceSelectionResultEvent.setRecipeName(request.getRecipeName());
        sourceSelectionResultEvent.setIngredientIndex(eventSequence);
        sourceSelectionResultEvent.setIngredientName(ingredient);
        return sourceSelectionResultEvent;
    }

    @Override
    public void accept(IPlaceableVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public void addToBoard(SimulationBoard board) {
        board.addPlaceable(this.getCoordinate(), this);
    }

    @JsonIgnore
    public void addToData() {
        if (data.getBuildingMap().containsKey(this.name)) {
            throw new IllegalArgumentException("Building with name " + this.name + " already exists");
        }
        data.addBuildingToData(this);
    }

    /**
     * Returns a string representation of the building.
     *
     * @return a string representation of the building
     */
    @Override
    public String toString() {
        if (this.row != -1 && this.column != -1) {
            return "Building \"" + name + "\" at: " + new Coordinate(this.row, this.column);
        } else {
            return "Building \"" + name + "\" at: not placed yet";
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Building building = (Building) o;
        return isBusy == building.isBusy && Objects.equals(name, building.name) && Objects.equals(sourcesName, building.sourcesName) && Objects.equals(pendingRequest, building.pendingRequest) && Objects.equals(waitingRequest, building.waitingRequest) && Objects.equals(workingRequest, building.workingRequest) && Objects.equals(resources, building.resources);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, sourcesName, pendingRequest, waitingRequest, workingRequest, resources, isBusy);
    }
}
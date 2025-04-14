package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Storage;
import ece651.FactorySimulator.Events.Core.SourceSelectionResultEvent;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Requests.RecipeWrappedRequest;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.UidGenerator;

import java.util.*;

/**
 * This class implements the Recursive Latency (Recursivelat) source selection policy.
 * It recursively selects the source building with the shortest latency to be used for processing.
 */
public class RecursivelatSourceSelectionPolicy implements ISourceSelectionPolicy {
    public static final String NAME = "recursivelat";

    @JsonProperty("policy_name")
    private String policyName = NAME;

    public static UidGenerator uidGenerator = new UidGenerator();

    @Override
    public String getPolicyName() {
        return policyName;
    }

    // buildings have buggy hash. I am overloading it using the knowledge that builds hava unique names
    /**
     * @param uid unique operation id
     */
    record PathNode(Building building, int uid) {
        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            PathNode pathNode = (PathNode) o;
            return uid == pathNode.uid && Objects.equals(building.getName(), pathNode.building.getName());
        }

        @Override
        public int hashCode() {
            return Objects.hash(building.getName(), uid);
        }
    }

    /**
     * @param latency latency associated with source building
     */
    record BuildingLatencyPair(Building building, int latency) {
        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            BuildingLatencyPair that = (BuildingLatencyPair) o;
            return latency == that.latency && Objects.equals(building.getName(), that.building.getName());
        }

        @Override
        public int hashCode() {
            return Objects.hash(building.getName(), latency);
        }
    }

    static class IngredientUsageTracker {
        private final Map<PathNode, UsageRecord> usageMap = new HashMap<>();

        // maps keys in usageMap to paths leading to them
        private final Map<PathNode, Set<PathNode>> pathMap = new HashMap<>();

        // buildings have buggy hash. I using the knowledge that builds hava unique names
        private final Map<String, Map<String, Integer>> aggregateUsage = new HashMap<>();

        /**
         * @param ingredientAmounts Map from ingredient name to the amount consumed.
         */
        // records an operation corresponding to one uid
        private record UsageRecord(Map<String, Integer> ingredientAmounts, List<PathNode> path) {
            private UsageRecord(Map<String, Integer> ingredientAmounts, List<PathNode> path) {
                this.ingredientAmounts = new HashMap<>(ingredientAmounts);
                this.path = new ArrayList<>(path);
            }
        }

        /**
         * Records an ingredient usage operation.
         *
         * @param building the Building where the usage occurs.
         * @param uid the unique operation id.
         * @param ingredientAmounts the ingredients used.
         * @param path a list of PathNode representing the path leading to the operation.
         */
        public void recordUsage(Building building, int uid, Map<String, Integer> ingredientAmounts, List<PathNode> path) {
            PathNode key = new PathNode(building, uid);
            UsageRecord record = new UsageRecord(ingredientAmounts, path);
            usageMap.put(key, record);
            pathMap.put(key, new HashSet<>(path));

            // update aggregated for the building
            Map<String, Integer> buildingUsage = aggregateUsage.computeIfAbsent(building.getName(), b -> new HashMap<>());
            for (Map.Entry<String, Integer> entry : ingredientAmounts.entrySet()) {
                String ingredient = entry.getKey();
                int amount = entry.getValue();
                buildingUsage.merge(ingredient, amount, Integer::sum);
            }
        }
        /**
         * Returns the total usage amount for an ingredient in a building.
         *
         * @param building the Building.
         * @param ingredient the ingredient being queried.
         * @return the total amount of that ingredient consumed in the building.
         */
        public int getTotalUsage(Building building, String ingredient) {
            return aggregateUsage.getOrDefault(building.getName(), Collections.emptyMap())
                    .getOrDefault(ingredient, 0);
        }

        /**
         * Undoes all ingredient usage operations whose path contains the specified node.
         *
         * @param building the Building.
         * @param uid the unique id of the PathNode.
         */
        public void undoUsage(Building building, int uid) {
            PathNode node = new PathNode(building, uid);
            List<PathNode> usagesToUndo = new ArrayList<>();

            // find operations whose path contains the node
            for (Map.Entry<PathNode, Set<PathNode>> entry : pathMap.entrySet()) {
                if (entry.getValue().contains(node)) {
                    usagesToUndo.add(entry.getKey());
                }
            }

            // Undo each operation found.
            for (PathNode key : usagesToUndo) {
                UsageRecord record = usageMap.get(key);
                if (record != null) {
                    Map<String, Integer> buildingUsage = aggregateUsage.get(key.building().getName());
                    if (buildingUsage != null) {
                        for (Map.Entry<String, Integer> ingredientEntry : record.ingredientAmounts.entrySet()) {
                            String ingredient = ingredientEntry.getKey();
                            int amount = ingredientEntry.getValue();
                            buildingUsage.computeIfPresent(ingredient, (ing, currentAmount) -> {
                                int newAmount = currentAmount - amount;
                                return newAmount > 0 ? newAmount : null;
                            });
                        }
                        if (buildingUsage.isEmpty()) {
                            aggregateUsage.remove(key.building().getName());
                        }
                    }
                    // Remove the operation from other maps.
                    usageMap.remove(key);
                    pathMap.remove(key);
                }
            }
        }

        /**
         * Checks if an operation is recorded
         * @param building the Building where the operation would be recorded.
         * @param uid the unique operation id.
         * @return true if the operation is recorded, false otherwise.
         */
        public boolean isOperationRecorded(Building building, int uid) {
            PathNode key = new PathNode(building, uid);
            return usageMap.containsKey(key);
        }
    }

    @Override
    public Building applySourcePolicy(Building thisBuilding, List<Building> sources, SourceSelectionResultEvent event) {
        Map<String, Integer> factoryScores = new HashMap<>();
        Building selectedBuilding = null;
        int minTotalLatency = Integer.MAX_VALUE;
        for (Building source : sources) {
            int score = totalEstimate(source);
            factoryScores.put(source.getName(), score);
            if (score < minTotalLatency) {
                minTotalLatency = score;
                selectedBuilding = source;
            }
        }

        event.setFactoryScores(factoryScores);
        return selectedBuilding;
    }

    private static int totalEstimate(Building thisBuilding) {
        IngredientUsageTracker usageInfo = new IngredientUsageTracker();
        int uniquePathID = uidGenerator.getUid();
        List<PathNode> path = new ArrayList<>();
        path.add(new PathNode(thisBuilding, uniquePathID));
        int total = 0;
        for (Request request : thisBuilding.getAllRequests()) {
            total += estimate(new RecipeWrappedRequest(request), thisBuilding, usageInfo, path);
        }
        return total;
    }


    static int estimate(RecipeWrappedRequest request, Building building, IngredientUsageTracker usage, List<PathNode> path) {
        int current_uid = path.get(path.size() -1).uid();
        
        // Special case for Storage building
        if (building instanceof Storage storage) {
            String itemRequested = request.getRecipeName();
            
            // Check if this is the item the storage stores
            if (itemRequested.equals(storage.getItemTypeStored())) {
                // Check if item is in stock (accounting for reservations)
                int alreadyUsed = usage.getTotalUsage(building, itemRequested);
                int inStock = building.getResources().getOrDefault(itemRequested, 0) - alreadyUsed;
                
                if (inStock > 0) {
                    // Item is in stock, can be delivered immediately
                    Map<String, Integer> storageUsage = new HashMap<>();
                    storageUsage.put(itemRequested, 1); // Use 1 item from storage
                    usage.recordUsage(building, current_uid, storageUsage, path);
                    return 0; // Storage delivers immediately if item is in stock
                } else {
                    // Item not in stock, check sources
                    List<BuildingLatencyPair> sourceLatencies = new ArrayList<>();
                    int newUniqueID = uidGenerator.getUid();
                    
                    for (Building source : building.getCorrespondingSources(itemRequested)) {
                        List<PathNode> newPath = new ArrayList<>(path);
                        newPath.add(new PathNode(source, newUniqueID));
                        int estimatedTime = estimate(
                            new RecipeWrappedRequest(itemRequested, building.getIngredientLatency(itemRequested)), 
                            source, 
                            usage, 
                            newPath
                        );
                        sourceLatencies.add(new BuildingLatencyPair(source, estimatedTime));
                    }
                    
                    if (sourceLatencies.isEmpty()) {
                        return Integer.MAX_VALUE; // No sources available
                    }
                    
                    // Find minimum latency source
                    sourceLatencies.sort(Comparator.comparingInt(BuildingLatencyPair::latency));
                    BuildingLatencyPair bestSource = sourceLatencies.get(0);
                    
                    // Discard reservations for unused sources
                    for (int i = 1; i < sourceLatencies.size(); i++) {
                        Building unusedBuilding = sourceLatencies.get(i).building();
                        usage.undoUsage(unusedBuilding, newUniqueID);
                    }
                    
                    // Return the minimum latency
                    return bestSource.latency();
                }
            }
            // If storage doesn't store the requested item, estimate time as a regular building
        }
        
        // Original implementation for non-Storage buildings
        Recipe recipe = building.getRecipe(request.getRecipeName());
        if (building.isWorkingOnIngredient(request) && !usage.isOperationRecorded(building, current_uid)){
            usage.recordUsage(building, current_uid, recipe.getIngredientsMap(),path);
            return request.getLatency();
        }

        int time = request.getLatency() + building.calculateTotalLatency();

        // tracks amount of each ingredient used from storage
        Map<String, Integer> ingredientFromStorage = new HashMap<>();
        for (String ingredient : recipe.getIngredients()) {
            int alreadyUsed = usage.getTotalUsage(building, ingredient);
            int needed = recipe.getIngredientAmount(ingredient);
            int available = Math.min(building.getResources().getOrDefault(ingredient, 0) - alreadyUsed, needed);
            if (available > 0) {
                ingredientFromStorage.put(ingredient, available);
            }
            int remaining = needed - available;
            while (remaining > 0) {
                int newUniqueID = uidGenerator.getUid();
                List<BuildingLatencyPair> latencies = new ArrayList<>();
                for (Building source : building.getCorrespondingSources(ingredient)) {
                    List<PathNode> newPath = new ArrayList<>(path);
                    newPath.add(new PathNode(source, newUniqueID));
                    int estimatedTime = estimate(new RecipeWrappedRequest(ingredient, building.getIngredientLatency(ingredient)), source, usage, newPath);
                    latencies.add(new BuildingLatencyPair(source, estimatedTime));
                }
                latencies.sort(Comparator.comparingInt(BuildingLatencyPair::latency));
                int used = Math.min(remaining, latencies.size());
                time += latencies.subList(0, used).stream().mapToInt(BuildingLatencyPair::latency).max().orElse(0);
                // Delete all unused paths
                for (int i = used; i < latencies.size(); i++) {
                    Building unusedbuilding = latencies.get(i).building();
                    usage.undoUsage(unusedbuilding, newUniqueID);
                }
                remaining -= used;
            }
        }
        usage.recordUsage(building, current_uid, ingredientFromStorage,path);

        return time;
    }
}

//class Usage {
//    public Map<FactoryIngredient, Integer> usageMap = new HashMap<>();
//    public List<Path> path = new ArrayList<>();
//}
//
//class Path {
//    public List<UniqueBuilding> path = new ArrayList<>();
//
//    public Path(UniqueBuilding factory) {
//        this.path.add(factory);
//    }
//
//    @Override
//    public boolean equals(Object o) {
//        if (o == null || getClass() != o.getClass()) return false;
//        Path path1 = (Path) o;
//        return Objects.equals(path, path1.path);
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hashCode(path);
//    }
//}
//
//class FactoryIngredient {
//    public UniqueBuilding factory;
//    public String ingredient;
//
//    public FactoryIngredient(UniqueBuilding factory, String ingredient) {
//        this.factory = factory;
//        this.ingredient = ingredient;
//    }
//
//    @Override
//    public boolean equals(Object o) {
//        if (o == null || getClass() != o.getClass()) return false;
//        FactoryIngredient that = (FactoryIngredient) o;
//        return Objects.equals(factory, that.factory) && Objects.equals(ingredient, that.ingredient);
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hash(factory, ingredient);
//    }
//}
//
//class FactoryLatency {
//    public UniqueBuilding factory;
//    public int latency;
//
//    public FactoryLatency(UniqueBuilding factory, int latency) {
//        this.factory = factory;
//        this.latency = latency;
//    }
//
//    public int getLatency() {
//        return latency;
//    }
//
//    @Override
//    public boolean equals(Object o) {
//        if (o == null || getClass() != o.getClass()) return false;
//        FactoryLatency that = (FactoryLatency) o;
//        return latency == that.latency && Objects.equals(factory, that.factory);
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hash(factory, latency);
//    }
//}

// David's implementation


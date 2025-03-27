package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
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
    public static UidGenerator uidGenerator = new UidGenerator();

    @JsonProperty("policy_name")
    private String policyName = "recursivelat";

    @Override
    public String getPolicyName() {
        return policyName;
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
        if (selectedBuilding == null) {
            throw new RuntimeException("Logic error: cannot find source for " + event.getIngredientName());
        }
        event.setFactoryScores(factoryScores);
        return selectedBuilding;
    }

    private static int totalEstimate(Building thisBuilding) {
        Usage usageInfo = new Usage();
        int uniquePathID = uidGenerator.getUid();
        UniqueFactory uniqueFactory = new UniqueFactory(uniquePathID, thisBuilding);
        Path path = new Path(uniqueFactory);
        int total = 0;
        for (Request request : thisBuilding.getAllRequests()) {
            total += estimate(new RecipeWrappedRequest(request), uniqueFactory, usageInfo, path);
        }
        return total;
    }


    public static int estimate(RecipeWrappedRequest request, UniqueFactory uniqueFactory, Usage usageInfo, Path path) {
        Map<FactoryIngredient, Integer> usage = usageInfo.usageMap;
        if (uniqueFactory.factory.isWorkingOnIngredient(request) && !usage.containsKey(new FactoryIngredient(uniqueFactory, request.getRecipeName()))) {
            usage.put(new FactoryIngredient(uniqueFactory, request.getRecipeName()), request.getLatency());
            usageInfo.path.add(path);
            return request.getLatency();
        }

        int time = request.getLatency() + uniqueFactory.factory.calculateTotalLatency();
        Recipe recipe = uniqueFactory.factory.getRecipe(request.getRecipeName());

        for (String ingredient : recipe.getIngredients()) {
            FactoryIngredient key = new FactoryIngredient(uniqueFactory, ingredient);
            int alreadyUsed = usage.getOrDefault(key, 0);
            int needed = recipe.getIngredientAmount(ingredient);
            int available = Math.min(uniqueFactory.factory.getResources().getOrDefault(ingredient, 0) - alreadyUsed, needed);
            usage.put(key, usage.getOrDefault(key, 0) + available);

            int remaining = needed - available;
            while (remaining > 0) {
                int uniqueID = uidGenerator.getUid();
                List<FactoryLatency> latencies = new ArrayList<>();
                for (Building source : uniqueFactory.factory.getCorrespondingSources(ingredient)) {
                    UniqueFactory sourceFactory = new UniqueFactory(uniqueID, source);
                    Path newPath = new Path(sourceFactory);
                    int estimatedTime = estimate(new RecipeWrappedRequest(ingredient, uniqueFactory.factory.getIngredientLatency(ingredient)), sourceFactory, usageInfo, newPath);
                    latencies.add(new FactoryLatency(sourceFactory, estimatedTime));
                }
                latencies.sort(Comparator.comparingInt(FactoryLatency::getLatency));
                int used = Math.min(remaining, latencies.size());
                time += latencies.subList(0, used).stream().mapToInt(FactoryLatency::getLatency).max().orElse(0);
                // Delete all unused paths
                for (int i = used; i < latencies.size(); i++) {
                    UniqueFactory unusedFactory = latencies.get(i).factory;
                    FactoryIngredient unusedResource = new FactoryIngredient(unusedFactory, ingredient);
                    usage.remove(unusedResource);
                }
                remaining -= used;
            }
        }
        return time;
    }
}

class Usage {
    public Map<FactoryIngredient, Integer> usageMap = new HashMap<>();
    public List<Path> path = new ArrayList<>();
}

class Path {
    public List<UniqueFactory> path = new ArrayList<>();

    public Path(UniqueFactory factory) {
        this.path.add(factory);
    }
    public Path append(UniqueFactory factory) {
        this.path.add(factory);
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Path path1 = (Path) o;
        return Objects.equals(path, path1.path);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(path);
    }
}

class FactoryIngredient {
    public UniqueFactory factory;
    public String ingredient;

    public FactoryIngredient(UniqueFactory factory, String ingredient) {
        this.factory = factory;
        this.ingredient = ingredient;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        FactoryIngredient that = (FactoryIngredient) o;
        return Objects.equals(factory, that.factory) && Objects.equals(ingredient, that.ingredient);
    }

    @Override
    public int hashCode() {
        return Objects.hash(factory, ingredient);
    }
}

class FactoryLatency {
    public UniqueFactory factory;
    public int latency;

    public FactoryLatency(UniqueFactory factory, int latency) {
        this.factory = factory;
        this.latency = latency;
    }

    public int getLatency() {
        return latency;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        FactoryLatency that = (FactoryLatency) o;
        return latency == that.latency && Objects.equals(factory, that.factory);
    }

    @Override
    public int hashCode() {
        return Objects.hash(factory, latency);
    }
}

class UniqueFactory {
    public int pathID;
    public Building factory;

    public UniqueFactory(int pathID, Building factory) {
        this.pathID = pathID;
        this.factory = factory;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UniqueFactory that = (UniqueFactory) o;
        return pathID == that.pathID && Objects.equals(factory, that.factory);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pathID, factory.getName());
    }
}
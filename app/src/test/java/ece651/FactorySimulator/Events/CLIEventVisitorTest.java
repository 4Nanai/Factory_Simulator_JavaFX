package ece651.FactorySimulator.Events;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Events.Core.*;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestRecorder;
import ece651.FactorySimulator.Requests.RequestStatus;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class CLIEventVisitorTest {
    @Test
    void testCLIOutputEvents() throws IOException {
        EventQueue queue = new EventQueue();

        /* IngredientAssignmentEvent */
        queue.post(new IngredientAssignmentEvent("Recipe", "Source", "Target"));

        /* IngredientDeliveredEvent */
        Map<Integer, String> readyRecipes = new HashMap<>();
        readyRecipes.put(0, "Recipe1");
        readyRecipes.put(1, "Recipe2");
        queue.post(new IngredientDeliveredEvent("Ingredient", "Source", "Target", 114, readyRecipes));

        /* RecipeSelectionEvent */
        FactorySimulationData data = FactorySimulationData.loadJsonToData("src/test/resources/doors2.json");
        DataBuilder db = new DataBuilder(data);
        db.setEventProducer(queue);
        db.build();

        // Not ready recipe
        Request req1 = new Request("door", null, "D", 123, data);
        data.addRequestToPendingList(req1);

        // Ready recipe
        Request req2 = new Request("wood", null, "W", 123, data);
        data.addRequestToPendingList(req2);
        data.getExactBuilding("W").handlePendingRequest();
        data.getExactBuilding("W").workWork(1);

        List<RequestRecorder> recipeStatus = new ArrayList<>();
        Map<String, Integer> ingredients = new LinkedHashMap<>();
        ingredients.put("wood", 1);
        ingredients.put("handle", 1);
        ingredients.put("hinge", 3);
        RequestRecorder recorder = new RequestRecorder(ingredients, RequestStatus.WAITING);
        recipeStatus.add(recorder);
        recipeStatus.add(new RequestRecorder(new LinkedHashMap<>(Map.ofEntries(
            Map.entry("wood", 0)
        )), RequestStatus.READY));
        queue.post(new RecipeSelectionEvent("Factory", "Policy", 1919, recipeStatus, 1));

        /* SourceSelectionHeaderEvent */
        queue.post(new SourceSelectionHeaderEvent("Building", "Policy", "Recipe", 810));

        /* SourceSelectionResultEvent */
        Map<String, Integer> factoryScores = new HashMap<>();
        factoryScores.put("Factory1", 1);
        factoryScores.put("Factory2", 2);
        queue.post(new SourceSelectionResultEvent("Building", "Recipe", 0, "IngredientName", factoryScores, "SelectedFactory"));


        ByteArrayOutputStream os = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(os);
        CLIEventVisitor visitor = new CLIEventVisitor(ps);
        while(queue.hasAny()) {
            queue.get().accept(visitor);
        }
        String expected = """
                          [ingredient assignment]: Recipe assigned to Source to deliver to Target
                          [ingredient delivered]: Ingredient to Target from Source on cycle 114
                            0: Recipe1 is ready
                            1: Recipe2 is ready
                          [recipe selection]: Factory has Policy on cycle 1919
                            0: is not ready, waiting on {wood, handle, 3x hinge}
                            1: is ready
                            Selecting 1
                          [source selection]: Building (Policy) has request for Recipe on 810
                          [Building:Recipe:0] For ingredient IngredientName
                            Factory1:1
                            Factory2:2
                            Selecting SelectedFactory
                          """;
        String actual = os.toString();
        assertEquals(expected, actual);
    }
}

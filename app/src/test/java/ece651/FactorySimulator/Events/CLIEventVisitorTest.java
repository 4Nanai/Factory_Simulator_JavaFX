package ece651.FactorySimulator.Events;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Builders.RecipeBuilder;
import ece651.FactorySimulator.Events.Core.*;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Recipes.Recipe;
import ece651.FactorySimulator.Requests.Request;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Map;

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
        new DataBuilder(data).build();

        // Non ready recipe
        Request req1 = new Request("door", null, "D", 123, data);
        data.addRequestToPendingList(req1);

        // Ready recipe
        Request req2 = new Request("wood", null, "W", 123, data);
        data.addRequestToPendingList(req2);
        data.getExactBuilding("W").handlePendingRequest();
        data.getExactBuilding("W").workWork();

        Map<Integer, Request> recipeStatus = new HashMap<>();
        recipeStatus.put(0, req1);
        recipeStatus.put(1, req2);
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
        while(queue.any()) {
            queue.get().accept(visitor);
        }
        String expected = "[ingredient assignment]: Recipe assigned to Source to deliver to Target\n" +
                "[ingredient delivered]: Ingredient to Target from Source on cycle 114\n" +
                "  0: Recipe1 is ready\n" +
                "  1: Recipe2 is ready\n" +
                "[recipe selection]: Factory has Policy on cycle 1919\n" +
                "  0: is not ready, waiting on {wood, handle, 3x hinge}\n" +
                "  1: is ready\n" +
                "  Selecting 1\n" +
                "[source selection]: Building (Policy) has request for Recipe on 810\n" +
                "[Building:Recipe:0] For ingredient IngredientName\n" +
                "  Factory1:1\n" +
                "  Factory2:2\n" +
                "  Selecting SelectedFactory\n";
        String actual = os.toString();
        assertEquals(expected, actual);
    }
}

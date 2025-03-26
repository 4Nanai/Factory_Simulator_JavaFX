package ece651.FactorySimulator.Events;

import ece651.FactorySimulator.Events.Core.*;
import ece651.FactorySimulator.Requests.RequestRecorder;
import ece651.FactorySimulator.Requests.RequestStatus;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CLIEventVisitor implements IEventVisitor {
    private PrintStream out;

    private String formatAwaitingIngredients(Map<String, Integer> awaitingIngredients) {
        List<String> items = new ArrayList<>();
        for(String ingredient : awaitingIngredients.keySet()) {
            int quantity = awaitingIngredients.get(ingredient);
            if(quantity > 1) {
                items.add(quantity + "x " + ingredient);
            }
            else {
                items.add(ingredient);
            }
        }
        return "{" + String.join(", ", items) + "}";
    }

    @Override
    public void visit(UserOrderCompleteEvent event) {
        out.println("[order complete] Order " + event.getOrderID()
                + " completed (" + event.getItemName()
                + ") at time " + event.getTimestamp());
    }

    @Override
    public void visit(IngredientAssignmentEvent event) {
        out.println("[ingredient assignment]: " + event.getRecipe()
                + " assigned to " + event.getSourceBuilding()
                + " to deliver to " + event.getTargetBuilding());
    }

    @Override
    public void visit(IngredientDeliveredEvent event) {
        out.println("[ingredient delivered]: " + event.getIngredientName()
                + " to " + event.getTargetBuildingName()
                + " from " + event.getSourceBuildingName()
                + " on cycle " + event.getTimestamp());
        Map<Integer, String> readyRecipes = event.getReadyRecipes();
        for(int id : readyRecipes.keySet()) {
            out.println("  " + id + ": " + readyRecipes.get(id) + " is ready");
        }
    }

    @Override
    public void visit(RecipeSelectionEvent event) {
        out.println("[recipe selection]: " + event.getFactoryName() + " has " + event.getPolicyName() + " on cycle " + event.getTimestamp());
        List<RequestRecorder> requestRecorders = event.getRequestRecorders();
        for(int id = 0; id < requestRecorders.size(); id++) {
            Map<String, Integer> awaitingIngredients = requestRecorders.get(id).awaitingIngredients();
            if(requestRecorders.get(id).status() == RequestStatus.READY) {
                out.println("  " + id + ": is ready");
            }
            else {
                out.println("  " + id + ": is not ready, waiting on " + formatAwaitingIngredients(awaitingIngredients));
            }
        }
        // Print the selected recipe if recipe is selected
        if (event.getSelectedRecipe() != -1) out.println("  Selecting " + event.getSelectedRecipe());
    }

    @Override
    public void visit(SourceSelectionHeaderEvent event) {
        out.println("[source selection]: " + event.getBuildingName()
                + " (" + event.getPolicyName() + ") has request for "
                + event.getRecipeName() + " on " + event.getTimestamp());
    }

    @Override
    public void visit(SourceSelectionResultEvent event) {
        out.println("[" + event.getBuildingName() + ":" + event.getRecipeName() + ":" + event.getIngredientIndex() + "] For ingredient " + event.getIngredientName());
        Map<String, Integer> factoryScores = event.getFactoryScores();
        for(String factory : factoryScores.keySet()) {
            out.println("  " + factory + ":" + factoryScores.get(factory));
        }
        out.println("  Selecting " + event.getSelectedFactoryName());
    }

    public CLIEventVisitor(PrintStream out) {
        this.out = out;
    }
}

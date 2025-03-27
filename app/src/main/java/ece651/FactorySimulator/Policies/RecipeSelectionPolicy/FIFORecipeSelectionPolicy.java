package ece651.FactorySimulator.Policies.RecipeSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestStatus;

import java.util.Map;

/**
 * This class implements the FIFO recipe selection policy.
 * It selects the first request in the queue to be processed.
 */
public class FIFORecipeSelectionPolicy implements IRecipeSelectionPolicy{
    @JsonProperty("policy_name")
    private String policyName = "fifo";

    @Override
    public String getPolicyName() {
        return policyName;
    }

    @Override
    public Request applyRecipeSelectionPolicy(Building building) {
        // Get all ready requests
        Map<Integer, String> readyRequests = building.getReadyRequests();
        // If there are no waiting requests, return null
        if (readyRequests.isEmpty()) {
            return null;
        }
        // Find if the first request is ready
        if (readyRequests.containsKey(0)) {
            // Get the first request
            Request firstRequest = building.getRequest(building.getWaitingRequest().get(0));
            // Set the request status to READY
            firstRequest.setStatus(RequestStatus.READY);
            return firstRequest;
        } else {
            // If the first request is not ready, return null
            return null;
        }
    }
}

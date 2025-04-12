package ece651.FactorySimulator.Policies.RecipeSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestStatus;

import java.util.Collections;
import java.util.Map;

/**
 * This class implements the READY recipe selection policy.
 * It selects the oldest ready request in the queue to be processed.
 */
public class ReadyRecipeSelectionPolicy implements IRecipeSelectionPolicy {
    public static final String NAME = "ready";

    @JsonProperty("policy_name")
    private String policyName = NAME;

    @Override
    public String getPolicyName() {
        return policyName;
    }

    @Override
    public Request applyRecipeSelectionPolicy(Building building) {
        // Get all ready requests
        Map<Integer, String> readyRequests = building.getReadyRequests();
        // If there are no ready requests, return null
        if (readyRequests.isEmpty()) {
            return null;
        }
        // Find the oldest ready request
        int oldestRequestIndex = Collections.min(readyRequests.keySet());
        Request oldestRequest = building.getRequest(building.getWaitingRequest().get(oldestRequestIndex));

        // Set the request status to READY
        oldestRequest.setStatus(RequestStatus.READY);
        return oldestRequest;
    }
}

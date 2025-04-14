package ece651.FactorySimulator.Policies.RecipeSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestStatus;

import java.util.Map;

/**
 * This class implements the SJF (Shortest Job First) recipe selection policy.
 * It selects the request with the shortest processing time to be processed first.
 */
public class SJFRecipeSelectionPolicy implements IRecipeSelectionPolicy {
    public static final String NAME = "sjf";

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

        // Find the request with the shortest processing time
        int shortestJobIndex = -1;
        int shortestProcessingTime = Integer.MAX_VALUE;
        for (Map.Entry<Integer, String> entry : readyRequests.entrySet()) {
            Request request = building.getRequest(building.getWaitingRequest().get(entry.getKey()));
            int processingTime = request.getLatency();
            if (processingTime < shortestProcessingTime) {
                shortestProcessingTime = processingTime;
                shortestJobIndex = entry.getKey();
            }
        }

        // Get the request with the shortest processing time
        Request shortestJobRequest = building.getRequest(building.getWaitingRequest().get(shortestJobIndex));

        // Set the request status to READY
        shortestJobRequest.setStatus(RequestStatus.READY);
        return shortestJobRequest;
    }
}
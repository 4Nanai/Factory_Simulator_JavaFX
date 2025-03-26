package ece651.FactorySimulator.Policies.RecipeSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestStatus;

import java.util.Collections;
import java.util.Map;

public class FIFORecipeSelectionPolicy implements IRecipeSelectionPolicy{
    @JsonProperty("policy_name")
    private String policyName = "fifo";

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
        // Apply the request selection policy
        int minIndex = Collections.min(readyRequests.keySet());
        Request request = building.getRequest(building.getWaitingRequest().get(minIndex));

        // Set the request status to READY
        request.setStatus(RequestStatus.READY);
        return request;
    }
}

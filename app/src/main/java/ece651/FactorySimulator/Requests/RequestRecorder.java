package ece651.FactorySimulator.Requests;

import java.util.Map;

public record RequestRecorder(Map<String, Integer> awaitingIngredients, RequestStatus status) {
}

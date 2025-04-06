package ece651.FactorySimulator.Events.Core;

import ece651.FactorySimulator.Events.IEventVisitor;
import ece651.FactorySimulator.Events.IVerbosityLimited;
import ece651.FactorySimulator.Requests.RequestRecorder;

import java.util.List;
import java.util.Objects;

public class RecipeSelectionEvent extends EventBase implements IVerbosityLimited {
    private final String factoryName;
    private final String policyName;
    private final int timestamp;
    private final List<RequestRecorder> requestRecorders;
    private final int selectedRecipe;

    public String getFactoryName() {
        return factoryName;
    }

    public String getPolicyName() {
        return policyName;
    }

    public int getTimestamp() {
        return timestamp;
    }

    public List<RequestRecorder> getRequestRecorders() {
        return requestRecorders;
    }

    public int getSelectedRecipe() {
        return selectedRecipe;
    }

    public RecipeSelectionEvent(String factoryName, String policyName, int timestamp, List<RequestRecorder> requestRecorders, int selectedRecipe) {
        this.factoryName = factoryName;
        this.policyName = policyName;
        this.timestamp = timestamp;
        this.requestRecorders = requestRecorders;
        this.selectedRecipe = selectedRecipe;
    }

    @Override
    public int getVerbosity() {
        return 2;
    }

    @Override
    public void accept (IEventVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RecipeSelectionEvent that = (RecipeSelectionEvent) o;
        return timestamp == that.timestamp && selectedRecipe == that.selectedRecipe && Objects.equals(factoryName, that.factoryName) && Objects.equals(policyName, that.policyName) && Objects.equals(requestRecorders, that.requestRecorders);
    }

    @Override
    public int hashCode() {
        return Objects.hash(factoryName, policyName, timestamp, requestRecorders, selectedRecipe);
    }
}

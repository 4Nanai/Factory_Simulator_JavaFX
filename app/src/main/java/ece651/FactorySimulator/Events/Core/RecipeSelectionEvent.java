package ece651.FactorySimulator.Events.Core;

import ece651.FactorySimulator.Events.IEventVisitor;
import ece651.FactorySimulator.Events.IVerbosityLimited;
import ece651.FactorySimulator.Requests.RequestRecorder;

import java.util.List;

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
}

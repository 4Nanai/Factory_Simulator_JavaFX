package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.DefaultRecipeSelectionPolicyAdaptor;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.*;

import java.util.Map;

public class SourceSelectionPolicyBuilder extends DataBuilder {
    /**
     * Constructor for DataBuilder.
     *
     * @param data the FactorySimulationData contains all data
     */
    public SourceSelectionPolicyBuilder(FactorySimulationData data) {
        super(data);
    }

    /**
     * Build the SourceSelectionPolicy.
     *
     */
    @Override
    public void build() {
        QlenSourceSelectionPolicy qlenSourceSelectionPolicy = new QlenSourceSelectionPolicy();
        SimplelatSourceSelectionPolicy simplelatSourceSelectionPolicy = new SimplelatSourceSelectionPolicy();
        RecursivelatSourceSelectionPolicy recursivelatSourceSelectionPolicy = new RecursivelatSourceSelectionPolicy();

        // Set the source selection policies to the data
        Map<String, ISourceSelectionPolicy> sourceSelectionPolicyMap = data.getSourceSelectionPolicyMap();
        sourceSelectionPolicyMap.put(qlenSourceSelectionPolicy.getPolicyName(), qlenSourceSelectionPolicy);
        sourceSelectionPolicyMap.put(recursivelatSourceSelectionPolicy.getPolicyName(), recursivelatSourceSelectionPolicy);
        sourceSelectionPolicyMap.put(simplelatSourceSelectionPolicy.getPolicyName(), simplelatSourceSelectionPolicy);

        // Set default actual policy to QLen if not initialized
        if(data.getDefaultSourceSelectionPolicy() == null) {
            data.setDefaultSourceSelectionPolicy(new DefaultSourceSelectionPolicyAdaptor());
            data.setDefaultSourceSelectionActualPolicy(qlenSourceSelectionPolicy);
        }

        // Reconnect all the building's default policy to FSD's
        for(Building building : data.getBuildings()) {
            if(building.getSourceSelectionPolicy() instanceof DefaultRecipeSelectionPolicyAdaptor) {
                building.setSourceSelectionPolicy(data.getDefaultSourceSelectionPolicy());
            }
        }
    }
}

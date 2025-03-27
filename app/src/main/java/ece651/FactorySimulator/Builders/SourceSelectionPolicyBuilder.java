package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.FactorySimulationData;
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
        // Initialize the SourceSelectionPolicies
        DefaultSourceSelectionPolicy defaultSourceSelectionPolicy = new DefaultSourceSelectionPolicy();
        // Set the default source selection policy to Qlen
        defaultSourceSelectionPolicy.setActualPolicy(new QlenSourceSelectionPolicy());
        QlenSourceSelectionPolicy qlenSourceSelectionPolicy = new QlenSourceSelectionPolicy();
        SimplelatSourceSelectionPolicy simplelatSourceSelectionPolicy = new SimplelatSourceSelectionPolicy();
        RecursivelatSourceSelectionPolicy recursivelatSourceSelectionPolicy = new RecursivelatSourceSelectionPolicy();
        // Set the default source selection policy to DefaultSourceSelectionPolicy
        data.setDefaultSourceSelectionPolicy(defaultSourceSelectionPolicy);
        // Set the source selection policies to the data
        Map<String, ISourceSelectionPolicy> sourceSelectionPolicyMap = data.getSourceSelectionPolicyMap();
        sourceSelectionPolicyMap.put(qlenSourceSelectionPolicy.getPolicyName(), qlenSourceSelectionPolicy);
        sourceSelectionPolicyMap.put(recursivelatSourceSelectionPolicy.getPolicyName(), recursivelatSourceSelectionPolicy);
        sourceSelectionPolicyMap.put(simplelatSourceSelectionPolicy.getPolicyName(), simplelatSourceSelectionPolicy);
    }
}

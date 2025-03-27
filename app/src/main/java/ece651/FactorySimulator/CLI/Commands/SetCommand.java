package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.IRecipeSelectionPolicy;
import ece651.FactorySimulator.Utils;

import java.util.Set;

public class SetCommand implements ICLICommand {
    private final Set<String> requestPolicyNames;
    private final Set<String> sourcePolicyNames;

    private void executePolicyRequest(String[] args, FactorySimulationData data) {
        if(args.length != 5
                || !Utils.isAt(args, 3, "on")
                || !(args[2].equals("default") || Utils.isStringLiteral(args[2]))
                || !(args[4].equals("default") || args[4].equals("*") || Utils.isStringLiteral(args[4]))
        ) {
            throw new IllegalArgumentException("Syntax error: set policy request <policy> on <target> (policy=" + String.join("|", requestPolicyNames) + ")");
        }

        String policyName = args[2];
        String targetName = args[4];

        IRecipeSelectionPolicy policy;
        if(policyName.equals("default")) {
            policy = data.getDefaultRecipeSelectionPolicy();
        }
        else {
            policy = data.getExactRecipeSelectionPolicy(Utils.removeStringLiteral(policyName));
        }

        if(targetName.equals("default")) {
            data.setDefaultRecipeSelectionActualPolicy(policy);
        }
        else if(targetName.equals("*")) {
            for(Building building : data.getBuildings()) {
                building.setRecipeSelectionPolicy(policy);
            }
        }
        else {
            data.getExactBuilding(Utils.removeStringLiteral(targetName)).setRecipeSelectionPolicy(policy);
        }
    }

    private void executePolicySource(String[] args, FactorySimulationData data) {
        if(args.length != 5
                || !Utils.isAt(args, 3, "on")
                || !(args[2].equals("default") || Utils.isStringLiteral(args[2]))
                || !(args[4].equals("default") || args[4].equals("*") || Utils.isStringLiteral(args[4]))
        ) {
            throw new IllegalArgumentException("Syntax error: set policy request <policy> on <target>");
        }

        String policyName = args[2];
        String targetName = args[4];

        // TODO: Impl
//        SourcePolicy policy;
//        if(policyName.equals("default")) {
//            policy = data.getDefaultSourcePolicy();
//        }
//        else {
//            policy = data.getExactSourcePolicy(Utils.removeStringLiteral(policyName));
//        }
//
//        if(targetName.equals("default")) {
//            data.setDefaultSourcePolicy(policy);
//        }
//        else if(targetName.equals("*")) {
//            for(Building building : data.getBuildings()) {
//                building.setSourcePolicy(policy);
//            }
//        }
//        else {
//            data.getExactBuilding(Utils.removeStringLiteral(targetName)).setSourcePolicy(policy);
//        }
    }

    private void executePolicy(String[] args, FactorySimulationData data) {
        if(Utils.isAt(args, 1, "request")) {
            executePolicyRequest(args, data);
        }
        else if(Utils.isAt(args, 1, "source")) {
            executePolicySource(args, data);
        }
        else {
            throw new IllegalArgumentException("Syntax error: set policy <type> (type=source|request)");
        }
    }

    public SetCommand(Set<String> requestPolicyNames, Set<String> sourcePolicyNames) {
        this.requestPolicyNames = requestPolicyNames;
        this.sourcePolicyNames = sourcePolicyNames;
    }

    @Override
    public String getKeyword() {
        return "set";
    }

    @Override
    public boolean execute(String[] args, FactorySimulationData data) {
        if(Utils.isAt(args, 0, "policy")) {
            executePolicy(args, data);
            return false;
        }
        else {
            throw new IllegalArgumentException("Syntax error: set <type> <type-specific-args> (type=policy)");
        }
    }
}

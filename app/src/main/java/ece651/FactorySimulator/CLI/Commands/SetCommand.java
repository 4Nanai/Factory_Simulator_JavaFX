package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Networking.DTOs.BuildingPolicyDTO;
import ece651.FactorySimulator.Networking.DTOs.GlobalConfigDTO;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SimulationResponseCallback;
import ece651.FactorySimulator.Utils;

public class SetCommand implements ISimulationCLICommand {
    private void executePolicyRecipe(String[] args, NetworkClient client, long progressID, SimulationResponseCallback callback) {
        if(args.length != 5
                || !Utils.isAt(args, 3, "on")
                || !(args[2].equals("default") || Utils.isStringLiteral(args[2]))
                || !(args[4].equals("default") || args[4].equals("*") || Utils.isStringLiteral(args[4]))
        ) {
            throw new IllegalArgumentException("Syntax error: set policy request <policy> on <target>");
        }

        String policyName = args[2];
        String targetName = args[4];

        if (targetName.equals("*")) {
            client.setGlobalConfig(progressID, new GlobalConfigDTO(null, policyName, null), callback);
        }
        else {
            client.setBuildingPolicy(progressID, new BuildingPolicyDTO(targetName, null, policyName), callback);
        }
    }

    private void executePolicySource(String[] args, NetworkClient client, long progressID, SimulationResponseCallback callback) {
        if(args.length != 5
                || !Utils.isAt(args, 3, "on")
                || !(args[2].equals("default") || Utils.isStringLiteral(args[2]))
                || !(args[4].equals("default") || args[4].equals("*") || Utils.isStringLiteral(args[4]))
        ) {
            throw new IllegalArgumentException("Syntax error: set policy request <policy> on <target>");
        }

        String policyName = args[2];
        String targetName = args[4];

        if (targetName.equals("*")) {
            client.setGlobalConfig(progressID, new GlobalConfigDTO(null, null, policyName), callback);
        }
        else {
            client.setBuildingPolicy(progressID, new BuildingPolicyDTO(targetName, policyName, null), callback);
        }
    }

    private void executePolicy(String[] args, NetworkClient client, long progressID, SimulationResponseCallback callback) {
        if(Utils.isAt(args, 1, "request")) {
            executePolicyRecipe(args, client, progressID, callback);
        }
        else if(Utils.isAt(args, 1, "source")) {
            executePolicySource(args, client, progressID, callback);
        }
        else {
            throw new IllegalArgumentException("Syntax error: set policy <type>");
        }
    }

    @Override
    public String getKeyword() {
        return "set";
    }

    @Override
    public void execute(String[] args, NetworkClient client, long progressID, SimulationResponseCallback callback) {
        if(Utils.isAt(args, 0, "policy")) {
            executePolicy(args, client, progressID, callback);
        }
        else {
            throw new IllegalArgumentException("Syntax error: set <type> <type-specific-args>");
        }
    }
}

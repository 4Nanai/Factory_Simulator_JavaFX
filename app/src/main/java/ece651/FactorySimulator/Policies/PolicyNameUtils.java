package ece651.FactorySimulator.Policies;

import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.FIFORecipeSelectionPolicy;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.IRecipeSelectionPolicy;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.ReadyRecipeSelectionPolicy;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.SJFRecipeSelectionPolicy;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.ISourceSelectionPolicy;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.QlenSourceSelectionPolicy;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.RecursivelatSourceSelectionPolicy;
import ece651.FactorySimulator.Policies.SourceSelectionPolicy.SimplelatSourceSelectionPolicy;

import java.util.HashSet;
import java.util.Set;

public class PolicyNameUtils {
    public static Set<String> getRecipePolicyNames() {
        Set<String> policyNames = new HashSet<>();
        policyNames.add(FIFORecipeSelectionPolicy.NAME);
        policyNames.add(ReadyRecipeSelectionPolicy.NAME);
        policyNames.add(SJFRecipeSelectionPolicy.NAME);
        return policyNames;
    }

    public static Set<String> getSourcePolicyNames() {
        Set<String> policyNames = new HashSet<>();
        policyNames.add(QlenSourceSelectionPolicy.NAME);
        policyNames.add(SimplelatSourceSelectionPolicy.NAME);
        policyNames.add(RecursivelatSourceSelectionPolicy.NAME);
        return policyNames;
    }

    public static IRecipeSelectionPolicy getRecipePolicyFromName(String policyName) {
        switch (policyName) {
            case FIFORecipeSelectionPolicy.NAME:
                return new FIFORecipeSelectionPolicy();
            case ReadyRecipeSelectionPolicy.NAME:
                return new ReadyRecipeSelectionPolicy();
            case SJFRecipeSelectionPolicy.NAME:
                return new SJFRecipeSelectionPolicy();
            default:
                return null;
        }
    }

    public static ISourceSelectionPolicy getSourcePolicyFromName(String policyName) {
        switch (policyName) {
            case SimplelatSourceSelectionPolicy.NAME:
                return new SimplelatSourceSelectionPolicy();
            case RecursivelatSourceSelectionPolicy.NAME:
                return new RecursivelatSourceSelectionPolicy();
            case QlenSourceSelectionPolicy.NAME:
                return new QlenSourceSelectionPolicy();
            default:
                return null;
        }
    }
}

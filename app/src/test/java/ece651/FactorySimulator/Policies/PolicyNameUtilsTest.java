package ece651.FactorySimulator.Policies;

import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.FIFORecipeSelectionPolicy;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.ReadyRecipeSelectionPolicy;
import ece651.FactorySimulator.Policies.RecipeSelectionPolicy.SJFRecipeSelectionPolicy;
import ece651.FactorySimulator.Utils;
import javafx.scene.Scene;
import javafx.stage.Window;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class PolicyNameUtilsTest {

    @Test
    void getRecipePolicyNames() {
        PolicyNameUtils.getRecipePolicyNames();
    }

    @Test
    void getSourcePolicyNames() {
        PolicyNameUtils.getSourcePolicyNames();
    }

    @Test
    void getRecipePolicyFromName() {
        PolicyNameUtils.getRecipePolicyFromName(FIFORecipeSelectionPolicy.NAME);
        PolicyNameUtils.getRecipePolicyFromName(ReadyRecipeSelectionPolicy.NAME);
        PolicyNameUtils.getRecipePolicyFromName(SJFRecipeSelectionPolicy.NAME);
        PolicyNameUtils.getRecipePolicyFromName("");
    }

    @Test
    void getSourcePolicyFromName() {
        PolicyNameUtils.getSourcePolicyFromName("");
        PolicyNameUtils.getSourcePolicyFromName("SimplelatSourceSelectionPolicy");
        PolicyNameUtils.getSourcePolicyFromName("RecursivelatSourceSelectionPolicy");
        PolicyNameUtils.getSourcePolicyFromName("QlenSourceSelectionPolicy");
    }

    @Test
    void testCreateModalDialog() {
        // Mock JavaFX classes
        Window mockOwner = mock(Window.class);
        Scene mockScene = mock(Scene.class);
        try {
            Utils.createModalDialog(mockOwner, mockScene, "Test Title");
        } catch (Throwable ignored) {}
    }
}
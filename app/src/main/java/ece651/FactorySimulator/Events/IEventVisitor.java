package ece651.FactorySimulator.Events;

import ece651.FactorySimulator.Events.Core.*;

public interface IEventVisitor {
    void visit(UserOrderCompleteEvent event);
    void visit(IngredientAssignmentEvent event);
    void visit(IngredientDeliveredEvent event);
    void visit(RecipeSelectionEvent event);
    void visit(SourceSelectionHeaderEvent event);
    void visit(SourceSelectionResultEvent event);
}

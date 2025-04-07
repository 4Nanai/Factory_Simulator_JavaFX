package ece651.FactorySimulator.TimeStamp;

/**
 * The ISteppable interface should be implemented by any class
 * whose instances are intended to be stepped.
 * The class that implements this interface must define the step method.
 */
public interface ISteppable {

    String getName();

    default void workWork() {
        // Default implementation does nothing
    }

    void deliverResource();

    void resetDeliverable();
}
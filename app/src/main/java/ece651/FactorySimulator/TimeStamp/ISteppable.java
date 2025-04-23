package ece651.FactorySimulator.TimeStamp;

/**
 * The ISteppable interface should be implemented by any class
 * whose instances are intended to be stepped.
 * The class that implements this interface must define the step method.
 */
public interface ISteppable {

    String getName();

    default void workWork(int GLOBAL_TIME) {
        // Default implementation does nothing
    }

    default void deliverResource(int GLOBAL_TIME) {
        // Default implementation does nothing
    }

    default void resetDeliverable() {
        // Default implementation does nothing
    }

    default void pushPipe(int GLOBAL_TIME) {
        // Default implementation does nothing
    }

    void stopObserving();
}
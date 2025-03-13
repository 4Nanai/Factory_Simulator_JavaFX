package ece651.FactorySimulator.TimeStamp;

/**
 * The IStepable interface should be implemented by any class
 * whose instances are intended to be stepped.
 * The class that implements this interface must define the step method.
 */
public interface IStepable {
    /**
     * Performs a single step operation.
     */
    void step(int targetTimeStamp);
}
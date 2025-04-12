package ece651.FactorySimulator.Events;

public interface IVerbosityLimited {
    public static final int MAX_VERBOSITY = 2;

    int getVerbosity();
}

package ece651.FactorySimulator.Resources;

public enum PipeStatus {
    INITIALIZED, // Pipeline is initialized but not yet started
    IN_PROGRESS, // Pipeline is currently in delivery
    ARRIVED, // Pipeline successfully arrives the destination
}

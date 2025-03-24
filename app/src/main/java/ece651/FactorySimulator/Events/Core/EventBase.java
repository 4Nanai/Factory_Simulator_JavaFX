package ece651.FactorySimulator.Events.Core;

import ece651.FactorySimulator.Events.IEventVisitor;
import ece651.FactorySimulator.Events.IVerbosityLimited;

public abstract class EventBase implements IVerbosityLimited {
    public abstract void accept(IEventVisitor visitor);
}

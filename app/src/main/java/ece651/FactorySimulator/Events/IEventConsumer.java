package ece651.FactorySimulator.Events;

import ece651.FactorySimulator.Events.Core.EventBase;

public interface IEventConsumer {
    boolean hasAny();
    EventBase get();
}

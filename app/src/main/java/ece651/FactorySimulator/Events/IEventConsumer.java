package ece651.FactorySimulator.Events;

import ece651.FactorySimulator.Events.Core.EventBase;

public interface IEventConsumer {
    void consume(EventBase event);
}

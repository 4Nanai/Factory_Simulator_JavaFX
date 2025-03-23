package ece651.FactorySimulator.Events;

import ece651.FactorySimulator.Events.Abstraction.EventBase;

public interface IEventConsumer<T> {
    void consume(EventBase<T> event);
}

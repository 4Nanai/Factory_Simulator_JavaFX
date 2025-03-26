package ece651.FactorySimulator.Events;

import ece651.FactorySimulator.Events.Core.EventBase;

import java.util.LinkedList;
import java.util.Queue;

public class EventQueue implements IEventProducer, IEventConsumer {
    private final Queue<EventBase> queue = new LinkedList<>();

    @Override
    public boolean hasAny() {
        return !queue.isEmpty();
    }

    @Override
    public EventBase get() {
        return queue.poll();
    }

    @Override
    public void post(EventBase event) {
        queue.add(event);
    }
}

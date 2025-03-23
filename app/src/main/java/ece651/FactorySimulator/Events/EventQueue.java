package ece651.FactorySimulator.Events;

import ece651.FactorySimulator.Events.Core.EventBase;

import java.util.LinkedList;
import java.util.Queue;

public class EventQueue implements IEventConsumer {
    private final Queue<EventBase> queue = new LinkedList<>();

    public void enqueue(EventBase event) {
        queue.add(event);
    }

    public void clear() {
        queue.clear();
    }

    public EventBase dequeue() {
        return queue.poll();
    }

    @Override
    public void consume(EventBase event) {
        enqueue(event);
    }
}

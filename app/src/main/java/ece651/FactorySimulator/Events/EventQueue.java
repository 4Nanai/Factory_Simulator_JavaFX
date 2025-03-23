package ece651.FactorySimulator.Events;

import ece651.FactorySimulator.Events.Abstraction.EventBase;

import java.util.LinkedList;
import java.util.Queue;

public class EventQueue<T> implements IEventConsumer<T> {
    private final Queue<EventBase<T>> queue = new LinkedList<>();

    public void enqueue(EventBase<T> event) {
        queue.add(event);
    }

    public void clear() {
        queue.clear();
    }

    public EventBase<T> dequeue() {
        return queue.poll();
    }

    @Override
    public void consume(EventBase<T> event) {
        enqueue(event);
    }
}
